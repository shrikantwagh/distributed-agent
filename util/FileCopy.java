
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
  * com.mycompany.distributed_tester.util.FileCopy
  *
 * @@author: Shrikant */
import java.io.*;
import java.util.*;

/** <code>FileCopy</code> is an accessory class for file copy.
*All that this class does is that if the destination in a file
*copy doesnt exist, then it creates that folder and the sub-folder
*whatever is required.
*/

public class FileCopy {//extends Thread{

	private String from;
	private String to;


	/** The default constructor.
			*
 * @param none	*/

	public FileCopy(){

	}

	/** The constructor. Creates an object with source and destination.
			*
 * @param from <code>String</code> is the source.			         to   <code>to</code> is the destination.
	*/
	public FileCopy(String from, String to){
		this.from=from;
		this.to=to;
	}

	/**
		* This method performs the task of creating necessary
		* hierarchical directory structure.
 * @param none		*
	*/

  public void run() {
	  String fileSeparator = System.getProperty("file.separator");
	try{
    	File fromLocation = new File(from);
    	File toLocation = new File(to);

    	if(!toLocation.exists()){
    	  String newDir = to.substring(0, to.lastIndexOf(fileSeparator));
    	  File dest = new File(newDir);
    	  dest.mkdirs();
    	}
    	CP.copyFile(fromLocation, toLocation);
	}
	catch(Exception e){
		e.printStackTrace();
	}


  }
}
