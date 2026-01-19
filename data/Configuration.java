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

package com.mycompany.distributed_tester.data;
/**
 * com.mycompany.distributed_tester.data.Command
 *
 * @@author: Shrikant */

import java.io.*;
import java.util.*;

public class Configuration{
	Hashtable config = new Hashtable();

/** <code>Configuration</code> is an entity class which represents
*   configurations.
*/

	/** The default constructor.
		*
 * @param none	*/
	public Configuration(){
		setDefaults();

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

   public void setConfiguration(String configLine) throws Exception {
	   //System.out.println("Shrikant da");
	   StringTokenizer tokens = new StringTokenizer(configLine, " ,=");
	   tokens.nextToken();
	   String token;

	   String key = tokens.nextToken();
	   if(key!=null){
		   if(key.equalsIgnoreCase("EXECUTE_CLASS")){
			   if(config.containsKey(key)){
				   config.remove(key);
			   }
			   String value="";
			   while(tokens.hasMoreElements()){
				   token  = tokens.nextToken();
				   if((!token.equalsIgnoreCase("METHOD")) && (!token.equalsIgnoreCase("ARGS"))){
					   value+=" "+token;
				   }
			   }
			   config.put(key, value);
		   }
		   else{
			   //while(key!=null){
				 //System.out.println("The token is null : " +   tokens.hasMoreElements());
				 while(tokens.hasMoreElements()){
				 	if(config.containsKey(key)){
			   	   		config.remove(key);
			   	    }
			   		config.put(key, tokens.nextToken());
			   		if(tokens.hasMoreElements())
			   			key=tokens.nextToken();
				}
			}
		}
	}


	public void setConfig(String key, String value) throws Exception {
		if(config.containsKey(key)){
			config.remove(key);
		}
		config.put(key, value);
	}

	public String getConfig(String key) throws Exception{
		if(config.containsKey(key)){
			return config.get(key).toString();
		}
		else{
			return null;
		}
	}

	public Hashtable getConfig() throws Exception{
		return config;
	}

	private void setDefaults(){
		StringTokenizer operatingSystem = new StringTokenizer(System.getProperty("os.name"));
		String fileSeparator = System.getProperty("file.separator");
		if(operatingSystem.nextToken().equalsIgnoreCase("WINDOWS")){
			config.put("JAVA_HOME", "c:\\jdk1.3");
			config.put("DISTRIBUTED_TESTER_HOME", "c:\\DISTRIBUTED_TESTER");
		}
		else{
			config.put("JAVA_HOME", "/usr/jdk1.3");
			config.put("DISTRIBUTED_TESTER_HOME", "/usr/DISTRIBUTED_TESTER");
		}
		String workArea, results, logs;
		workArea = config.get("DISTRIBUTED_TESTER_HOME").toString()+fileSeparator+"WORKAREA";
		config.put("DISTRIBUTED_TESTER_WORK_AREA", workArea);

		results = config.get("DISTRIBUTED_TESTER_HOME").toString()+fileSeparator+"RESULTS";
		config.put("DISTRIBUTED_TESTER_RESULTS", results);

		logs = config.get("DISTRIBUTED_TESTER_HOME").toString()+fileSeparator+"LOGS";
		config.put("DISTRIBUTED_TESTER_LOGS", logs);

		config.put("DISTRIBUTED_TESTER_EXECUTION_OPTION" , "SEPERATE");
		config.put("DISTRIBUTED_TESTER_TEST_TYPE" , "COMPILE_AND_EXECUTE");

		String javaLib = config.get("JAVA_HOME")+fileSeparator+"lib";
		String classpath = javaLib+fileSeparator+"tools.jar;"+javaLib+fileSeparator+"dt.jar;"+config.get("JAVA_HOME")+fileSeparator+"jre"+fileSeparator+"lib"+fileSeparator+"rt.jar;"+config.get("DISTRIBUTED_TESTER_HOME")+fileSeparator+"lib"+fileSeparator+"distributed_tester.jar;.;";
		config.put("CLASSPATH", classpath);

		config.put("DISTRIBUTED_TESTER_DELETE_OPTION", "DISTRIBUTED_TESTER_NONE");
		config.put("DISTRIBUTED_TESTER_EMAIL_OPTION", "NO");
		config.put("DISTRIBUTED_TESTER_TIME_OUT", "30");
		config.put("REPEAT","1");
		config.put("RESULT_TYPE", "EXIT_CODE");
	}
}
