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
 * com.mycompany.distributed_tester.core.CommandGenerator
 *
 * @@author: Shrikant */

import java.io.*;
import java.util.*;
import com.mycompany.distributed_tester.util.*;
import com.mycompany.distributed_tester.data.*;


public class CommandGenerator{

	private Configuration config = new Configuration();
	private Command command = new Command();
	private Test test = new Test();
	private CommandRunner commandRunner = new CommandRunner();

/** <code>CommandGenerator</code> generates the run test list.
*   This test list will contain only the actual tests and any
*   configurations as applicable.
*/

	/** The default constructor.
		*
 * @param none	*/
	public CommandGenerator(){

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
	public void prepareCommand(File runTestList) throws Exception {
		String distributed_testerHome;
		String fileSeparator = System.getProperty("file.separator");

		BufferedReader runListReader = new BufferedReader(new FileReader(runTestList));
		String line = runListReader.readLine();

		String token;
		StringTokenizer tokens;
		while(line!=null){
			tokens = new StringTokenizer(line, " ");

			while(tokens.hasMoreElements()){
				token = tokens.nextToken();
				//System.out.println("The token is : " + token);
				if(token.equalsIgnoreCase("ENV:")){
					//System.out.println("IOnside the if env loops:");
					if(tokens.countTokens()>=1){
						//System.out.println("The env line is  : " + line);
						config.setConfiguration(line);
					}
				}
				else if(token.equalsIgnoreCase("Test:")){
					test.setConfiguration(config);
					//System.out.println("b4 calling the prepare command");
					command.generateCommand(line, config);
					//System.out.println("In command generator : " + command.getCommand());
					test.setCommand(command);
					test.setName(getFileName(line));

					String resultLocation = config.getConfig("RESULT_LOCATION");
					distributed_testerHome = config.getConfig("DISTRIBUTED_TESTER_HOME");
					if(resultLocation == null){

						resultLocation = distributed_testerHome+fileSeparator+"results"+fileSeparator+"summary.report";
					}
					File result = new ResultGenerator().generateResultFile(resultLocation, config);
					test.setResultFile(result);
					commandRunner.run(test);
				}

				//System.out.println("The read line is : " + line);
				line=runListReader.readLine();
			}
		}
		String repeatFailed = config.getConfig("REPEAT_FAILED_TESTS");
		String workArea = config.getConfig("DISTRIBUTED_TESTER_WORK_AREA");
		String results = config.getConfig("DISTRIBUTED_TESTER_RESULTS");
		if(repeatFailed != null){
			if(repeatFailed.equalsIgnoreCase("YES")){
				File failedTestList = new File(workArea+fileSeparator+results+fileSeparator+"TestList.fail");
				prepareCommand(failedTestList);
			}
		}
	}

	//Just an utility method which will extract the file name from the absolute path.
	private String getFileName(String line) throws Exception {

		int slashIndex = line.lastIndexOf(System.getProperty("file.separator"));
		if (slashIndex == -1){
			slashIndex = 0;
		}
		else{
			slashIndex++;
		}
		int dotIndex = line.lastIndexOf(".");
		if(dotIndex==-1){
			dotIndex = line.length();
		}
		return line.substring(slashIndex, dotIndex);
	}

}

