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
 * com.mycompany.distributed_tester.core.CommandRunner
 *
 * @@author: Shrikant */

import java.io.*;
import java.util.*;
import java.lang.reflect.*;
import com.mycompany.distributed_tester.util.*;
import com.mycompany.distributed_tester.data.*;


public class CommandRunner{

	private Configuration config;
	private Command command;
	private Test test = new Test();
	private String mode; //String denoting the same or the different JVM.
	private String result_type; //String denoting passfile comparison or the exit code check.
	private String goldenFile;
	private String exitCode;
	private String logLocation;
	private PassFileComparator passFileComparator = new PassFileComparator();
	private int repeatCount;
	private ResultGenerator resultGenerator = new ResultGenerator();
 	private String pass;
 	private String distributed_testerHome;



/** <code>CommandRunner</code> will read the run test list line by line.
*   It will generate the commands by using the environments specified.
*   This will catch the output and supply the same to the result generator.
*/

	/** The default constructor.
		*
 * @param none	*/
	public CommandRunner(){

	}

	/**
			* This method will read the test object and get the environments
			* and the command specific to this particular test.
			* Then it will run the command and will capture the result.
			* This result is supplied to the result generator for generating the log.
			*
 * @param testToRun The <code>Test</code> to be run
   */

	public void run(Test testToRun) throws Exception {

		File result;
		String resultLog="";
		String value;
		String fileSeparator = System.getProperty("file.separator");
		ResultGenerator resultGenerator = new ResultGenerator();

		this.test = testToRun;
		this.command = test.getCommand();
		this.config = test.getConfig();
		this.mode = config.getConfig("DISTRIBUTED_TESTER_EXECUTION_OPTION");
		this.result_type = config.getConfig("RESULT_TYPE");
		this.logLocation = config.getConfig("DISTRIBUTED_TESTER_LOGS");
		this.distributed_testerHome = config.getConfig("DISTRIBUTED_TESTER_HOME");
		try{
			String strRepeat = config.getConfig("REPEAT_COUNT");
			if(strRepeat == null){
				repeatCount=0;
			}
			else{
				this.repeatCount = Integer.parseInt(strRepeat);
			}
			if(repeatCount<=0){
				repeatCount=1;
			}
		}
		catch(NumberFormatException e){
			throw new Exception("The repeat count has to be a number!");
		}

		DataInputStream in;

		String jvmFlag = config.getConfig("JVMFLAG");
		if(jvmFlag == null){
			jvmFlag="same";
		}

		if(mode==null){
			mode = "SAME";
		}
		String obtainedExitCode="";
		for(int i = 0 ; i < repeatCount; i++){
			if(mode.equalsIgnoreCase("SEPERATE")){
				in = runSeperateJVM();
				result = generateFile(in);
				value = in.readLine();
			}
			else{
				value = runSameJVM();
				result = generateFile(value);
			}

			if(result_type.equalsIgnoreCase("PASS_FILE")){
				goldenFile = config.getConfig("GOLDEN_FILE_LOCATION");
				if(goldenFile == null){
					goldenFile = distributed_testerHome+fileSeparator+config.getConfig("DISTRIBUTED_TESTER_LOGS")+fileSeparator+"goldenFile.txt";
				}

				resultLog = passFileComparator.compare(result, new File(goldenFile));
				if(resultLog.equalsIgnoreCase("No Difference")){
					pass = "PASS";
				}
				else{
					pass = "FAIL";
				}
			}

			if(result_type.equalsIgnoreCase("EXIT_CODE")){
				exitCode = config.getConfig("EXIT_CODE_VALUE");
				//System.out.println("The exit code value is : " + exitCode);
				if(exitCode == null){
					exitCode="0";
					//System.out.println("Inside the if exit code null loop");
					config.setConfig("EXIT_CODE_VALUE", "0");
				}
				//String obtainedExitCode = in.readLine();
				if (value == null){
					//System.out.println("When the return is null");
					pass = "FAIL";
					resultLog = " The test Failed! The exit code obtained was " + "\n" +
								"null. But the expected exit code was \n"+
								exitCode;
				}

				else if(!value.equalsIgnoreCase(exitCode)){
					pass = "FAIL";
					resultLog = " The test Failed! The exit code obtained was " + "\n" +
								  obtainedExitCode + ". But the expected exit code was \n"+
								  exitCode;
				}
				else{
					pass = "PASS";
					resultLog = "The test passed";
				}
			}
			if(pass.equalsIgnoreCase("FAIL")){
				String failedTestListString = config.getConfig("DISTRIBUTED_TESTER_WORK_AREA")+"\\FailedTestList.lst";
				//String failedTestListString = "FailedTestList.lst";
				RandomAccessFile failedTestList = new RandomAccessFile(failedTestListString, "rw");
				failedTestList.skipBytes( (int)failedTestList.length() );

				Hashtable con = config.getConfig();
				Enumeration keys = con.keys();
				String key;
				failedTestList.writeBytes(test.getName());
				failedTestList.writeBytes("\tENV:");
				while(keys.hasMoreElements()){
					key=keys.nextElement().toString();
					failedTestList.writeBytes(" " + key+"=");
					failedTestList.writeBytes(con.get(key).toString());
				}
				failedTestList.writeBytes("\n");
				failedTestList.close();
			}
			//System.out.println("The result log in command runner is : " + resultLog);
			resultGenerator.generateResult(resultLog, test, pass);
		}
	}

	//A utility method which will create a new JVM and run the test.
	private DataInputStream runSeperateJVM() throws Exception{
		String fileSeparator = System.getProperty("file.separator");
		Process proc;
		Runtime runTime = Runtime.getRuntime();
		String command = test.getCommand().getCommand();
		//System.out.println("The command is from runseparate jvm: " + command);
		//String workDir = command.substring(0, command.lastIndexOf(System.getProperty("file.separator")));
		String workDir = test.getCommand().getWorkDirectory();
		System.out.println("The command is from runseparate jvm: " + command + " " + workDir);
		String presentDir = System.getProperty("user.dir");
		System.setProperty("user.dir", workDir);
		System.setProperty("CLASSPATH", config.getConfig("CLASSPATH"));
		System.out.println("The classpath is : " + System.getProperty("CLASSPATH"));
		try{
			proc = runTime.exec(command);
			System.setProperty("user.dir", presentDir);
			return new DataInputStream(proc.getInputStream());
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}

	//Utility method which will run the test in the same jvm.
	private String runSameJVM() throws Exception {
		//return new DataInputStream();
		StringTokenizer executeLine = new StringTokenizer(config.getConfig("EXECUTE_CLASS"));
		String[] args;
		String className, methodName;
		String fullPath = executeLine.nextToken();
		String dir = fullPath.substring(0, fullPath.lastIndexOf(System.getProperty("file.separator")));
		className = fullPath.substring(fullPath.lastIndexOf(System.getProperty("file.separator")), fullPath.length());
		String returnValue;
		System.setProperty("CLASSPATH", config.getConfig("CLASSPATH"));
		//System.out.println("The classpath is : " + System.getProperty("CLASSPATH"));
		//String returnValue="";
		switch(executeLine.countTokens()){
			case 1: //There is only a class name. So run the main method.
					methodName = executeLine.nextToken();
					try{
						returnValue = runMethod(className, methodName, null).toString();
					}
					catch(Exception e){
						returnValue = "The Class executed was : " + className + "\n" +
									  " The method invoked was : " +  methodName + "\n" +
									  " There were no arguments";
					}
					break;
			case 2: //There is a clss name and a method name. But there arent any arguments.
					methodName = executeLine.nextToken();
					try{
						returnValue = runMethod(className, methodName, null).toString();
					}
					catch(Exception e){
						returnValue = "The Class executed was : " + className + "\n" +
									  " The method invoked was : " +  methodName + "\n" +
									  " There were no arguments";
					}
					break;

			default: //There is a class name, a method and a list of parameters.
					int argsCount = executeLine.countTokens();
					argsCount-=2;
					args = new String[argsCount];
					methodName = executeLine.nextToken();
					int i =0;
					while(executeLine.hasMoreElements()){
						args[i] = executeLine.nextToken();
					}
					try{
						returnValue = runMethod(className, methodName, args).toString();
					}
					catch(Exception e){
						returnValue = "The Class executed was : " + className + "\n" +
									  " The method invoked was : " +  methodName + "\n" +
									  " The arguments were : " + args;
					}
					break;
		}
		return returnValue;

	}

	//This method will run a given method in a given class
	private Object runMethod(String className, String methodName, String[] args) throws Exception{
		Object[] argsArray = new Object[1];
		Class executeClass = Class.forName(className);
		Class[] argsClass = new Class[1];
		argsClass[1]=args.getClass();
		argsArray[0]=args;
		if(methodName == null){
			methodName = "main";
		}
		Method method = executeClass.getMethod(methodName, argsClass);
		if(!Modifier.isStatic(method.getModifiers())){
			throw new Exception("The method doesn not exist!");
		}
		return method.invoke(null, argsArray);
	}

	//This method will create the log file and initializes the same.
	private File generateFile(InputStream in) throws Exception {
		File logDir;
		String fileSeparator = System.getProperty("file.separator");

		String testName = test.getName();
		if(logLocation == null){
			logLocation = distributed_testerHome+fileSeparator+distributed_testerHome+fileSeparator+"log";
		}
		logDir = new File(logLocation);
		if(!logDir.exists()){
			logDir.mkdirs();
		}
		String logFileName = testName+".log";
		File logFile = new File(logDir, logFileName);

		BufferedWriter out = new BufferedWriter(new FileWriter(logFile));
		DataInputStream inStream = new DataInputStream(in);

		String line = inStream.readLine();
		while(line!=null){
			out.write(line);
			out.write("\\n");
			line=inStream.readLine();
		}
		out.close();
		return logFile;
	}

	//Same as the earlier but a overriden method which will take the input stream as the parameter.
	private File generateFile(String str) throws Exception {
		File logDir;
		String fileSeparator = System.getProperty("file.separator");
		String testName = test.getName();
		if(logLocation == null){
			logLocation = distributed_testerHome+fileSeparator+distributed_testerHome+fileSeparator+"log";
		}
		logDir = new File(logLocation);
		if(!logDir.exists()){
			logDir.mkdirs();
		}
		String logFileName = testName+".log";
		File logFile = new File(logDir, logFileName);

		BufferedWriter out = new BufferedWriter(new FileWriter(logFile));

		out.write(str);
		out.close();
		return logFile;

	}
}
