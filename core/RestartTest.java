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
 * com.mycompany.distributed_tester.core.RestartTest
 *
 * @@author: Shrikant */

import java.io.*;
import java.util.*;
import com.mycompany.distributed_tester.util.*;
import com.mycompany.distributed_tester.data.*;


public class RestartTest{

/** <code>RestartTest</code> will restart the exection of the tests
*   from the point where it was terminated earlier.
*/


	/** The default constructor.
		*
 * @param none	*/
	public RestartTest(){

	}

	/**
		* This method will compare the run test list and the result
		* log to find where the execution was stopped earlier, Then it
		* will create a new test list of the remaining tests from the run
		* test list if any and will schedule this test list for the execution.
 * @param runTestList The <code>String</code> representing	    *                        the run test list.
		*		  log            The <code>String</code> representing the
		*                        the log file.
   */

	public void restartTest(String runTestList, String log) throws Exception{
		BufferedReader runTestListReader = new BufferedReader(new FileReader(runTestList));
		BufferedReader logReader = new BufferedReader(new FileReader(log));
		String logTest="";
		String tempLogTest, runTestName;
		StringBuffer env = new StringBuffer("ENV: ");
		while((tempLogTest=logReader.readLine())!=null){
			logTest = null;
			logTest = new String(tempLogTest);
		}
		StringTokenizer logTokens = new StringTokenizer(logTest);
		String logTestName = logTokens.nextToken();
		String runTest;
		while((runTest=runTestListReader.readLine()) != null){
			StringTokenizer runTestTokens = new StringTokenizer(runTest);
			if(runTestTokens.nextToken().equalsIgnoreCase("ENV:")){
				env.append(runTest.substring(runTest.indexOf("ENV: "), runTest.length()));
			}
			else{
				runTestName = runTestTokens.nextToken();
				if(runTestName.equalsIgnoreCase(logTestName)){
					File restartTestList = new File("RestartTestList.lst");
					BufferedWriter newTestListWriter = new BufferedWriter(new FileWriter(restartTestList));
					newTestListWriter.write(env+"\\n");
					while((runTest=runTestListReader.readLine()) != null){
						newTestListWriter.write(runTest+"\\n");
					}
					newTestListWriter.close();
					CommandGenerator commandGenerator = new CommandGenerator();
					commandGenerator.prepareCommand(restartTestList);
				}
			}

		}


	}
}
