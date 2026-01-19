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
 * com.mycompany.distributed_tester.data.Test
 *
 * @@author: Shrikant */

import java.io.*;
import java.util.*;

public class Test{

	private Configuration config;
	private Command command;
	private String name;
	private File resultFile;



/** <code>Test</code> generates the run test list.
*   This test list will contain only the actual tests and any
*   configurations as applicable.
*/

	/** The default constructor.
		*
 * @param none	*/
	public Test(){

	}

	public void setCommand(Command cmd) throws Exception {
		this.command = cmd;
		//System.out.println("Onside the Test the command is after setting: " + command);
	}

	public Command getCommand() throws Exception {
		//System.out.println("Onside the Test the command is : " + command);
		return this.command;
	}

	public void setConfiguration(Configuration config) throws Exception {
		this.config = config;
	}

	public Configuration getConfig() throws Exception {
		return this.config;
	}

	public void setName(String name) throws Exception {
		this.name = name;
	}

	public String getName() throws Exception {
		return this.name;
	}

	public void setResultFile(File fileName) throws Exception{
		this.resultFile = fileName;
	}

	public File getResultFile() throws Exception {
		return resultFile;
	}
}
