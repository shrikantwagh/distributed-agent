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
 * com.mycompany.distributed_tester.core.ResultGenerator
 *
 * @@author: Shrikant */

import java.io.*;
import java.util.*;
import java.sql.*;
import com.mycompany.distributed_tester.util.*;
import com.mycompany.distributed_tester.data.*;

public class ResultGenerator{

	private Configuration config;
	private String resultLocation;
	private String testName;
	private Command commandObject;
	private String command;
	private String date;
	private String pass;
	private String expectedFailureList;
	static int failureCount = 0;
	//private BufferedWriter writer;



/** <code>ResultGenerator</code> write the result to the result.
*   log
*/

	/** The default constructor.
		*
 * @param none	*/
	public ResultGenerator(){

	}

	/**
				* This method is a called once at the beginning of the test list
				* to writet the header of the result log.
 * @param fileName The <code>String</code> representing			    *                        the result log file.
   */
	public File generateResultFile(String fileName, Configuration configuration) throws Exception{
		String distributed_testerHome = configuration.getConfig("DISTRIBUTED_TESTER_HOME");
		String results = configuration.getConfig("DISTRIBUTED_TESTER_RESULTS");
		String logs = configuration.getConfig("DISTRIBUTED_TESTER_LOGS");
		String fileSeparator = System.getProperty("file.separator");
		if(fileName == null){
			fileName = distributed_testerHome+fileSeparator+logs+fileSeparator+"summary.report";
		}
		File location = new File(fileName);
		/*if(!location.exists()){
			location.mkdirs();
		}*/

		if(!location.exists()){
			String dir = fileName.substring(0, fileName.lastIndexOf(fileSeparator));
			location = null;
			File runDir = new File(dir);
			runDir.mkdirs();
			String file = fileName.substring(fileName.lastIndexOf(fileSeparator)+1,fileName.length());
			location = new File(runDir, file);
		}

		BufferedWriter writer = new BufferedWriter(new FileWriter(location));
		writer.write("Test Name \t Date \t Result ");
		writer.write("\n");
		return location;
	}

	/**
			* This method is a called after the execution of each test
			* to log the result
 * @param result The <code>String</code> representing		    *                        the result log file.
		    *		  test			 The <code>Test</code> representing the
		    *		  				 test whose result has to be logged.
			*		  passFail		 The <code>String</code> representing the
			*						 actual result of the test exection.
   */

	public void generateResult(String result, Test test, String passFail) throws Exception{
		int maxFailures;
		String failures;
		String line;
		String fileSeparator = System.getProperty("file.separator");

		config = test.getConfig();
		String logLocation = config.getConfig("DISTRIBUTED_TESTER_LOGS");
		resultLocation = config.getConfig("DISTRIBUTED_TESTER_RESULTS");
		expectedFailureList = config.getConfig("EXPECTED_FAILURES");
		failures = config.getConfig("MAX_FAILURES");
		command = test.getCommand().getCommand();
		if(failures == null){
			maxFailures=0;
		}
		else{
			try{
				maxFailures=Integer.parseInt(failures);
			}
			catch(NumberFormatException e){
				maxFailures=0;
			}
		}

		testName = test.getName();
		//commandObject=test.getCommand();
		//commandObject.getCommand();
		pass = passFail;
		if(pass.equalsIgnoreCase("FAIL")){
			if(expectedFailureList != null){
				File expectedListFile = new File(expectedFailureList);
				BufferedReader listReader = new BufferedReader(new FileReader(expectedListFile));
				while((line = listReader.readLine()) != null){
					if(!line.equalsIgnoreCase(test.getName())){
						++failureCount;
						if(failureCount > maxFailures){

							System.exit(1);
						}
					}
					else{
						BugTemplate bug = new BugTemplate();
						bug.generate(test, result);
					}
				}
			}

		}
		date = new java.sql.Date(System.currentTimeMillis()).toString();

		String fileName = resultLocation + "\\" + test.getName() + ".result";
		File resultFile = new File(fileName);

		BufferedWriter logFileWriter = new BufferedWriter(new FileWriter(resultFile));
		//resultFileWriter.skipBytes( (int)resultFileWriter.length() );//you are at the end of file
		logFileWriter.write("Test Name \t Date \t Result \t Command");
		logFileWriter.write("\n");
		logFileWriter.write(testName);
		logFileWriter.write("\t"+date);
		logFileWriter.write("\t"+pass);
		logFileWriter.write("\t"+command);
		logFileWriter.write("\t"+"ENV:");

		Hashtable env = test.getConfig().getConfig();
		Enumeration keys = env.keys();
		String key;
		while(keys.hasMoreElements()){
			key = keys.nextElement().toString();
			logFileWriter.write("\t"+key+"="+env.get(key));
		}
		logFileWriter.write("\n");
		logFileWriter.close();

		RandomAccessFile resultsWriter = new RandomAccessFile(logLocation+fileSeparator+"summary.report", "rw");
		resultsWriter.skipBytes( (int)resultsWriter.length() );//you are at the end of file
		resultsWriter.writeBytes(testName);
		resultsWriter.writeBytes("\t"+date);
		resultsWriter.writeBytes("\t"+pass);
		resultsWriter.writeBytes("\n");
		resultsWriter.close();
	}


}
