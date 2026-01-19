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
 * com.mycompany.distributed_tester.util.CP
 *
 * @@author: Shrikant */

import java.io.*;
import java.util.*;

/** <code>CP</code> copies the source file from source to the
*destination.
*/

public class CP{



	/**
		* This method performs the task of making a carbon copy
		* of a file from source to the destination.
 * @param from This is the source file.		*		  to   This is the destination file being created.
		*
	*/

	public static void copyFile(File from, File to) throws Exception{
		//System.out.println("B4 renaming :" );
		BufferedReader fromReader = new BufferedReader(new FileReader(from));
		BufferedWriter toWriter = new BufferedWriter(new FileWriter(to));
		String line;
		while((line=fromReader.readLine()) != null){
			toWriter.write(line, 0, line.length());
			toWriter.write("\n");
		}
		toWriter.close();
		fromReader.close();
	}
}