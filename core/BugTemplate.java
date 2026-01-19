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
 * com.mycompany.distributed_tester.core.BugTemplate
 *
 * @@author: Shrikant */

import java.io.*;
import java.util.*;
import java.sql.*;
import com.mycompany.distributed_tester.util.*;
import com.mycompany.distributed_tester.data.*;


public class BugTemplate{

	private Configuration config;
	private String resultLocation;
	private String testName;
	private String commandObject;
	private String command;
	private String date;
	private String pass;
	private String expectedFailureList;
	static int failureCount = 0;
	//private BufferedWriter writer;



/** <code>BugTemplate</code> write the result to the result.
*   log
*/

	/** The default constructor.
		*
 * @param none	*/
	public BugTemplate(){

	}



   public void initialize(String fileName) throws Exception {
	   BufferedWriter writer = new BufferedWriter(new FileWriter(new File(fileName)));
	   writer.write("Test Name\\t");
	   writer.write("Command\\t");
	   writer.write("Flags\\t");
	   writer.write("Environment\\t");
	   writer.write("Result");
	   writer.close();
   }

   /**
   		* This method will generate the bug details of a newly
   		* failed test.
 * @param Test The <code>Test</code> that has failed.   	    *         result         The <code>String</code> representing the
   	    *						 the result.
   */

	public void generate(Test test, String result) throws Exception {
		RandomAccessFile bugWriter = new RandomAccessFile(result, "rw");
		bugWriter.skipBytes( (int)bugWriter.length());
		bugWriter.writeBytes(test.getName()+"\\t");
		bugWriter.writeBytes(test.getCommand()+"\\t");
		bugWriter.writeBytes(test.getConfig().getConfig("JVMFLAG")+"\\t");
		Hashtable env = test.getConfig().getConfig();
		Enumeration keys = env.keys();
		while(keys.hasMoreElements()){
			bugWriter.writeBytes("\\t"+env.get(keys.nextElement()));
		}
		bugWriter.writeBytes(result);
		bugWriter.close();
	}
}
