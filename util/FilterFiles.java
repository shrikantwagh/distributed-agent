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

package com.mycompany.distributed_tester.util;
/**
 * com.mycompany.distributed_tester.util.FilterFiles
 *
 * @@author: Shrikant */

import java.io.*;
import java.util.*;

/** <code>FilterFiles</code> performs the work of filtering the
* files in a given folder.
*/

public class FilterFiles{

	/**
		* This method will return the files in the given folder
		* after filtering them as per the input.
 * @param location The <code>String</code> representing	    *                        the location from where to list
	    *                        files.
		*		  destination    The <code>String</code> representing the
		*                        the types of files to be returned.
   */

	public static File[] listFiles(String location, String filter) throws Exception{
		File dir = new File(location);
		return dir.listFiles(filter(filter));
	}


	/**
			* This method performs the actual filtering.
 * @param afn The <code>String</code> representing		    *                        the types of files to be returned.
	*/
	public static FilenameFilter filter(final String afn) {
			// Creation of anonymous inner class:
			return new FilenameFilter() {
				String fn = afn;
				public boolean accept(File dir, String n) {
					// Strip path information:
					String f = new File(n).getName();
					return f.indexOf(fn) != -1;
				}
			}; // End of anonymous inner class
	}
}