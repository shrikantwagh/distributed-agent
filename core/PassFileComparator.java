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
 * com.mycompany.distributed_tester.core.PassFileComparator
 *
 * @@author: Shrikant */

import java.io.*;
import java.util.*;
import com.mycompany.distributed_tester.util.*;
import com.mycompany.distributed_tester.data.*;

public class PassFileComparator{




/** <code>PassFileComparator</code> compare the result file with the golden file.
*/

	/** The default constructor.
		*
 * @param none	*/
	public PassFileComparator(){

	}

	/**
			* This method is a very primitive form of the "diff" command
			* of unix. This method will compare the given files line by line
 * @param result The <code>File</code> representing		    *                        the actual result of test execution.
			*		  goldenFile     The <code>File</code> representing the
			*                        the golden file.
   */

	public String compare(File result, File goldenFile) throws Exception{

		if(! goldenFile.exists()){
			throw new Exception("The golden file " + goldenFile.getName() + " does not exists.");
		}
		BufferedReader resultReader = new BufferedReader(new FileReader(result));
		BufferedReader goldeFileReader = new BufferedReader(new FileReader(goldenFile));

		String resultLine, goldenFileLine, returnString="";
		int i = 0;
		resultLine=resultReader.readLine();
		goldenFileLine=goldeFileReader.readLine();
		while((resultLine!= null) && (goldenFileLine != null)){
			i++;
			if(!resultLine.equalsIgnoreCase(goldenFileLine)){
				returnString = "Line number: " + i + "\n" + "Line from " + result.getName() + " : "+ resultLine + "\n" + "Line from " + goldenFile.getName() + " : " + goldenFileLine;
				return returnString;
			}
		resultLine=resultReader.readLine();
		goldenFileLine=goldeFileReader.readLine();
		}

		if((resultLine == null) && (goldenFileLine != null)){
			returnString = "Line number: " + i + "\n" + "Line from " + result.getName() + " : "+ ""+ "\n" + "Line from " + goldenFile.getName() + " : " + goldenFileLine;
			return returnString;
		}

		if((goldenFileLine == null) && (resultLine != null)){
			returnString = "Line number: " + i + "\n" + "Line from " + result.getName() + " : "+ ""+ "\n" + "Line from " + goldenFile.getName() + " : " + goldenFileLine;
			return returnString;
		}

		return "No Difference";

	}

}
