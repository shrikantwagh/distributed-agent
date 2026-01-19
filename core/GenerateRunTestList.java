/*
 * Copyright 2001 Mycompany Inc., All Rights Reserved.
 *
 * Contributor(s): Mycompany Inc.
 *
 * Tester(s): Mycompany Inc.
 *
 * Test Platform(s):
 *
 * 	Java 2 SDK, Standard Edition, V 1.3.0 Linux
 * 	   Reference Implementation Release
 *
 * 	Java 2 SDK, Standard Edition, V 1.3.0 Windows 2000
 * 	   Production Release
 *
 * Version alpha
 *
 */

package com.mycompany.distributed_tester.core;
/**
 * com.mycompany.distributed_tester.core.GenerateRunTestList
 *
 * @@author: Shrikant */

import java.io.*;
import java.util.*;
import com.mycompany.distributed_tester.util.*;
import com.mycompany.distributed_tester.data.*;


public class GenerateRunTestList{

/** <code>GenerateRunTestList</code> generates the run test list.
*   This test list will contain only the actual tests and any
*   configurations as applicable.
*/


	public static void main(String[] args){
		try{
			GenerateRunTestList grtl = new GenerateRunTestList();
      //grtl.generateRunTestList(args[0], args[1]);
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	/** The default constructor.
		*
 * @param none	*/
	public GenerateRunTestList(){

	}

	/**
		* This method will read the source test list line by line.
		* If this line is a test, then it is written verbatim in the
		* run test list. If this line in turn is a test list, then
		* that test list is scanned and repeat the same thing. The end
		* result is that the run test list will contain only the tests
		* and configuration informations.
 * @param sourceTestList The <code>String</code> representing	    *                        the actual test list.
		*		  runTesyList    The <code>String</code> representing the
		*                        the final run test list.
   */
	public void generateRunTestList(String sourceTestList, String runTestList, String envFile, String workArea) throws Exception {

		String fileSeperator = System.getProperty("file.separator");


		File source = new File(sourceTestList);
		File run = new File(runTestList);
		File environment = new File(envFile);
		if(!environment.exists()){
			throw new Exception("The environment file specified  " + envFile + " does not exist!");
		}
		if(!run.exists()){

			String dir = runTestList.substring(0, runTestList.lastIndexOf(fileSeperator));
			run = null;
			File runDir = new File(dir);
			runDir.mkdirs();
			String file = runTestList.substring(runTestList.lastIndexOf(fileSeperator)+1,runTestList.length());
			run = new File(runDir, file);
		}
		String sourceLine, detLine;
		boolean test;


		if(!source.exists()){
			throw new Exception("The source test list : " + sourceTestList + " does not exist!");
		}




		BufferedReader envReader = new BufferedReader(new FileReader(environment));
		String line;
		BufferedWriter destWriter = new BufferedWriter(new FileWriter(run));
		destWriter.write("ENV: ");
		while((line=envReader.readLine()) != null){
			destWriter.write(line+" ");
		}
		line=null;
		envReader.close();

		String scratchPad = workArea+fileSeperator+"scratchpad";
		BufferedReader sourceReader = new BufferedReader(new FileReader(source));
		StringTokenizer tokens;
		String token;
		CreateWorkArea workAreaCreator = new CreateWorkArea();
		while((line = sourceReader.readLine()) != null){
			if((line!=null) && (line.length() > 0)){
				tokens = new StringTokenizer(line);
				while(tokens.hasMoreElements()){
					token = tokens.nextToken();
					if (token.equalsIgnoreCase("TestBase")){
						try{
							workAreaCreator.list(new File(tokens.nextToken()), scratchPad);
						}
						catch(NoSuchElementException e){
							throw new Exception("There is no test base being specified in the test list!");
						}
					}
				}
			}


		}

		generate(source, destWriter, scratchPad);
		destWriter.close();
		CommandGenerator commandGenerator = new CommandGenerator();
		commandGenerator.prepareCommand(new File(runTestList));
	}

	// This is an accessory method which will recursively scan the input file and
	//write the tests into the destWriter.
	private void generate(File source, BufferedWriter destWriter, String directory) throws Exception {
		BufferedReader sourceReader = new BufferedReader(new FileReader(source));
		String line;
		String noWhiteSpaces, token;
		StringTokenizer lineTokens;
		boolean test;
		String subSuite="";
		token="";

		while(((line=sourceReader.readLine())!=null)){
			if(line.length() > 0){
				System.out.println("The line is : " + line);
				noWhiteSpaces = removeLeadingWhiteSpaces(line);
				line=null;
				if(noWhiteSpaces.length() > 0){
					if(noWhiteSpaces.charAt(0) != '#'){
						test=check(noWhiteSpaces);
						if(check(noWhiteSpaces)) {//This is a test
							lineTokens = new StringTokenizer(noWhiteSpaces, " ");
							lineTokens.nextToken();
							//subSuite=lineTokens.nextToken();//Skip first two tokens.
							subSuite=directory;
							token="ENV:";
							while(lineTokens.hasMoreElements()){
								token+=" " + lineTokens.nextToken();
							}
							destWriter.write(token);
							destWriter.write("\n");
							checkConfigurations(subSuite, destWriter);
							checkTests(subSuite, destWriter);
						}
						else{
							StringTokenizer tokens = new StringTokenizer(noWhiteSpaces, " ");
							int count = tokens.countTokens();

							tokens.nextToken();
							String fileName = tokens.nextToken();
							generate(new File(fileName), destWriter, directory);
						}
					}
				}
			}
			token=null;
			lineTokens=null;
		}
	}

	//This method will check the type of tests in a given location.

	private void checkTests(String location, BufferedWriter writer) throws Exception{

		File[] javaFiles = FilterFiles.listFiles(location, ".java");
		File[] classFiles = FilterFiles.listFiles(location, ".class");
		File[] shellScripts = FilterFiles.listFiles(location, ".sh");
		File[] batchFiles = FilterFiles.listFiles(location, ".bat");

		if((javaFiles != null) && (javaFiles.length > 0))
		//if(javaFiles != null)
			writeTests(javaFiles, writer);
		if((classFiles != null) && (classFiles.length > 0))
		//if(classFiles != null)
			writeTests(classFiles, writer);
		if((shellScripts != null) && (shellScripts.length > 0))
		//if(shellScripts != null)
			writeTests(shellScripts, writer);
		if((batchFiles != null) && (batchFiles.length > 0))
		//if(batchFiles != null)
			writeTests(batchFiles, writer);
		File suite = new File(location);
		File[] subSuites = suite.listFiles();
		for(int i = 0 ; ((subSuites!=null)&&(i < subSuites.length)); i++){
			if(subSuites[i].isDirectory()){
				checkConfigurations(subSuites[i].getAbsolutePath(), writer);
				checkTests(subSuites[i].getAbsolutePath(), writer);

			}
		}
	}

	//This is the methid which performs actual writing of the
	//tests into the run test list.
	private void writeTests(File[] tests, BufferedWriter writer) throws Exception {

		String line;

		for(int i = 0 ; i < tests.length; i++){
			//System.out.println("The test is : " + tests[i]);
			//BufferedReader reader = new BufferedReader(new FileReader(tests[i]));
			//while((line=reader.readLine())!=null){
			//	writer.write(line);
			//}
			writer.write("Test: " + tests[i].getAbsolutePath() + "\n");
		}
	}

	//This methid will check if there are any suite level/sub-suite level
	//configuration. If present, then that configuration information is
	//written in the run test list.
	private void checkConfigurations(String location, BufferedWriter writer) throws Exception{
		File[] confFile = FilterFiles.listFiles(location, ".cfg");
		char c;
		//if(confFile.length > 0){
		if((confFile!=null) && (confFile.length > 0)){
			if(confFile.length > 1){
				throw new Exception ("There are more than 1 configuration files in : " + location);
			}
			BufferedReader reader = new BufferedReader(new FileReader(confFile[0]));
			String line;
			while((line=reader.readLine())!=null){
				writer.write("env: "+line+"\n");
			}
		}
	}

	//Just an accesssory method to remove the leading white spaces from
	//any given string.

	private String removeLeadingWhiteSpaces(String source) throws Exception {
		StringBuffer buffer = new StringBuffer(source);

		/*for(int i = 0 ; i < buffer.length(); i++){
			System.out.println("The leading char is : " + buffer.charAt(i));
			if(buffer.charAt(i) != ' '){
				return buffer.toString();
			}
			else {
				buffer=buffer.deleteCharAt(i);
			}
		}*/
		int index=0, i=0;
		//System.out.println("The buffer length before removing spacxe is : " + buffer.length());
		while(((index < buffer.length()-1) && (buffer.charAt(index) == ' ' ))){
			buffer=buffer.replace(index, index+1, "");
			index++;
			//System.out.println("Inside the removing loop : " + i++);
			if(buffer.charAt(index) != ' ' )
				index = buffer.length();
		}

		//System.out.println("The returned w/o spaces is : " + buffer.toString() + " " + buffer.length());
		return buffer.toString();
	}

	//Checks the snctity of the given line. Like a parser will
	//check to see if the given String is compliant with the
	//testlist/configuration file template.
	private boolean check(String line) throws Exception {
		StringTokenizer tokens = new StringTokenizer(line);
		int count = tokens.countTokens();
		String token;
		String noWhiteSpaces;

		while(tokens.hasMoreElements()){
			token = tokens.nextToken();
			//noWhiteSpaces = removeLeadingWhiteSpaces(token);
			//System.out.println("The token is : " + noWhiteSpaces);
 if(!((token.equalsIgnoreCase("TestBase")) || (token.charAt(0) == '@' ) || (token.charAt(0) == '#' ))){				throw new Exception("Invalid format of the test list!");
			}

 if(token.charAt(0) == '@'){				return false;
			}
			else return true;
		}
		return true;
	}

}
