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
 * com.mycompany.distributed_tester.core.Distributed_tester
 *
 * @@author: Shrikant */

import java.io.*;
import java.util.*;
import com.mycompany.distributed_tester.util.*;
import com.mycompany.distributed_tester.data.*;


public class Distributed_tester{

/** <code>GenerateRunTestList</code> generates the run test list.
*   This test list will contain only the actual tests and any
*   configurations as applicable.
*/


	public static void main(String[] args){
		Distributed_tester distributed_tester = new Distributed_tester();
		String command, testList, testBase;
		try{
			if((args==null) || (args.length<1)){
				distributed_tester.usage();
			}
			if(args[0].equalsIgnoreCase("-gui")){
				//invoke the gui here.
			}
			else if(!args[0].equalsIgnoreCase("-commandLine")){
				distributed_tester.usage();
			}
			else if(args[0].equalsIgnoreCase("-commandLine")){
				if(args.length < 7){
					distributed_tester.usage();
				}
				if(!args[1].equalsIgnoreCase("-mode")){
					distributed_tester.usage();
				}
				if(args[2].equalsIgnoreCase("executeTestList")){
					distributed_tester.execute(args);
				}
				else if(args[2].equalsIgnoreCase("createTestList")){
					distributed_tester.create(args);
				}
				else {
					distributed_tester.usage();
				}
			}
			//new GenerateRunTestList().generateRunTestList(args[0], args[1]);

		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	private void execute(String[] arguments) throws Exception{
		String testListName, envFile;
		String workArea;
		switch(arguments.length){
			case 7 : //This case there is no work area being specified.
					 if(!arguments[3].equalsIgnoreCase("-testListName")){
						 usage();
					 }
					 if(!arguments[5].equalsIgnoreCase("-envFile")){
					 	 usage();
					 }
					 testListName = arguments[4];
					 checkName(testListName, "jtl");
					 envFile = arguments[6];
					 checkName(envFile, "env");
					 run(testListName, envFile, null);
					 break;
			case 9 : if(!arguments[3].equalsIgnoreCase("-testListName")){
						 usage();
					 }
					 if(!arguments[5].equalsIgnoreCase("-envFile")){
					 	 usage();
					 }
					 if(!arguments[7].equalsIgnoreCase("-workArea")){
					  	 usage();
					 }
					 testListName = arguments[4];
					 checkName(testListName, "jtl");
					 envFile = arguments[6];
					 checkName(envFile, "env");
					 workArea = arguments[8];
					 run(testListName, envFile, null);
					 break;
			default : usage();

		}
	}

	private void create(String[] args) throws Exception{
		String testListName, testBase, testType;
		testType = null;
		int repeatCount = 1;
		if(! args[3].equalsIgnoreCase("-testListName")){
			usage();
		}
		testListName = args[4];
		checkName(testListName, "jtl");
		if(! args[5].equalsIgnoreCase("-testBase")){
			usage();
		}
		testBase = args[6];

		switch(args.length){
			case 7 : //This is the case when there is only a test list name and the test base.

					break;

			case 9 : //This is the case when there is an either a test type or the repeat count.
					if((! args[7].equalsIgnoreCase("-testType")) && (! args[7].equalsIgnoreCase("-repeatCount"))){
						usage();
					}
					if(args[7].equalsIgnoreCase("-testType")){
						testType = args[7];
					}
					else{
						repeatCount = checkRepeatCount(args[8]);
					}
					//testBase = args[5];
					break;

			case 11 : //This is the case when there are all the parameters being passed;
					if(! args[7].equalsIgnoreCase("-testType")) {
						usage();
					}
					if(! args[9].equalsIgnoreCase("-repeatCount")) {
						usage();
					}
					//testBase = args[5];
					testType = args[8];
					repeatCount = checkRepeatCount(args[10]);
					break;
			default : usage();
					  break;

		}
		createTestList(testListName, testBase, testType, repeatCount);
	}

	private void checkName(String name, String extn) throws Exception{
		String index;
		String fileSeparator = System.getProperty("file.separator");

		int indexOfFileSeparator = name.lastIndexOf(fileSeparator);
		if(indexOfFileSeparator >= 0){
			validate(name, extn);
		}
		else{
			validate(name.substring(name.lastIndexOf(fileSeparator)+1, name.length()), extn);
		}


	}

	private void validate(String name, String extn) throws Exception {
		String extension;
		try{
			extension = name.substring(name.lastIndexOf(".")+1, name.length());
			if(! extension.equalsIgnoreCase(extn) ){
				throw new Exception();
			}
		}
		catch(Exception e){
			if(extn.equalsIgnoreCase("jtl")){
				throw new Exception("Testlist should be of .jtl format.");
			}
			else{
				throw new Exception("Environment file should be of .env format.");
			}
		}
	}

	private int checkRepeatCount(String count) throws Exception{
		try{
			return Integer.parseInt(count);
		}
		catch(NumberFormatException e){
			throw new Exception("The repeat count has to be a positive number!");
		}
	}

	private void createTestList(String testListName, String testBase, String testType, int repeatCount) throws Exception{
		String fileSeparator = System.getProperty("file.separator");
		String dir = testListName.substring(0, testListName.lastIndexOf(fileSeparator));
		File testListDir = new File(dir);
		if(! testListDir.exists()){
			testListDir.mkdirs();
		}
		File testListFile = new File(testListName);
		BufferedWriter testListWriter = new BufferedWriter(new FileWriter(testListFile));
		testListWriter.write("TestBase " + testBase);
		if(testType != null){
			testListWriter.write(" TestType " + testType);
		}
		testListWriter.write(" Repeat " + repeatCount);
		testListWriter.close();

	}


	private void run(String testListName, String envFile, String workArea) throws Exception{
		File workDir;
		String runTestList;
		String fileSeparator = System.getProperty("file.separator");
		StringTokenizer operatingSystem = new StringTokenizer(System.getProperty("os.name"));
		if(workArea == null){
			if(operatingSystem.nextToken().equalsIgnoreCase("WINDOWS")){
				workArea = "c:\\distributed_tester\\workArea";
			}
			else{
				workArea = "/usr/WORKAREA";
			}
		}
		workDir = new File(workArea);
		if(!workDir.exists()){
			workDir.mkdirs();
		}
		File environment = new File(envFile);
		if(!environment.exists()){
			throw new Exception("The environment file " + envFile + " does not exists!");
		}
		RandomAccessFile envWriter = new RandomAccessFile(environment, "rw");
		envWriter.skipBytes((int)envWriter.length());
		envWriter.writeBytes("\nDISTRIBUTED_TESTER_WORK_AREA " + workArea);
		envWriter.close();
		runTestList = workArea + fileSeparator + testListName.substring(testListName.lastIndexOf(fileSeparator), testListName.lastIndexOf(".")) + ".run";
		new GenerateRunTestList().generateRunTestList(testListName, runTestList, environment.getAbsolutePath(), workArea);
	}

	private void usage(){
		String usageString = "Usage: java Distributed_tester <-mode> <-command> [argumentsAsPerTheCommand]\n"+
							 "mode -gui or -commandLine\n"+
							 "\tIf the mode is gui then ther is no need of any other arguments\n"+
							 "\tIf the mode is commandLine, then there are two possible values for -command\n"+
							 "\t\tCommand can be either createTestList or executeTestList\n"+
							 "\t\t\tIf createTestList then pass:\n"+
							 "\t\t\t\t-testListName <name of the test list to be created>\n"+
							 "\t\t\t\t-testBase <test base location>\n"+
							 "\t\t\t\t-testType <type of the test> This is an optional parameter\n"+
							 "\t\t\t\t\ttestType can be COMPILE_ONLY/COMPILE_ANDEXECUTE/EXECUTE_ONLY/SCRIPT_BASED\n"+
							 "\t\t\t\t-repeatCount <number of times each test to be repeated> This is an optional parameter\n\n"+
							 "\t\t\tIf executeTestList then pass:\n"+
							 "\t\t\t\t-testListName <name of the test list to be executed>\n"+
							 "\t\t\t\t-envFile <environment file>\n"+
							 "\t\t\t\t-workArea <The work area to be used>n";



		System.out.println(usageString);
		System.exit(0);
	}

	/** The default constructor.
		*
 * @param none	*/
	public Distributed_tester(){

	}


}
