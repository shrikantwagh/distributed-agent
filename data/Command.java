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

public class Command implements Serializable{

	private String executableCommand;
	private String workDirectory;

/** <code>Command</code> is an entity class which represents
*   an executabl;e command.
*/

	/** The default constructor.
		*
 * @param none	*/
	public Command(){
		//System.out.println("The command constructor is called:");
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

   public void generateCommand(String command, Configuration config) throws Exception {
	   //System.out.println("The generate command is called:");
   		StringTokenizer fullLine = new StringTokenizer(command, " ");
   		String flags;
   		String javaOptions = config.getConfig("JAVA_OPTIONS");
   		String javacOptions = config.getConfig("JAVAC_OPTIONS");
   		String fileSeparator = System.getProperty("file.separator");
   		fullLine.nextToken();
   		String cmd = fullLine.nextToken();
   		setWorkDirectory(cmd);
   		cmd = cmd.substring(cmd.lastIndexOf(fileSeparator)+1, cmd.length());
   		System.out.println("The command is at last: " + cmd);

   		String extn = cmd.substring(cmd.lastIndexOf("."), cmd.length());
   		//System.out.println("Inside the command the extension is : " + extn);
   		if(extn.equalsIgnoreCase(".java")){
			if(javacOptions!=null){
				executableCommand = "javac " + javacOptions + " " + cmd;
			}
			else
				executableCommand = "javac " + cmd;
		}
		if(extn.equalsIgnoreCase(".class")){
			if(javaOptions!=null){
				//System.out.println("The java options are");
				executableCommand = "java " + javaOptions + " " + cmd.substring(0, cmd.lastIndexOf(".class"));
			}
			else{
				//System.out.println("There are no java options");
				executableCommand = "java " + cmd.substring(0, cmd.lastIndexOf(".class"));
			}
		}
		else if((extn.equalsIgnoreCase(".sh")) || (extn.equalsIgnoreCase(".ksh")) || (extn.equalsIgnoreCase(".csh")) || (extn.equalsIgnoreCase(".bat"))){
			executableCommand = cmd;
		}
		//System.out.println("The executable command is : " + executableCommand);
   }

   private void setWorkDirectory(String command){
	   System.out.println("I am in set work dir : " + command);
	   workDirectory = command.substring(0, command.lastIndexOf(System.getProperty("file.separator")));
   }

   public String getWorkDirectory(){
	   return workDirectory;
   }

   public String getCommand() throws Exception{
	   return this.executableCommand;
   }

}
