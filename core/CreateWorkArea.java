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
 * com.mycompany.distributed_tester.core.CreateWorkArea
 *
 * @@author: Shrikant */
import java.io.*;
import java.util.*;
import com.mycompany.distributed_tester.util.*;
import com.mycompany.distributed_tester.data.*;


/** <code>CreateWorkArea</code> performs the work of copying all the
* jobs from the actual location to a temporary work location.
*/

public class CreateWorkArea{

	/** The default constructor.
	*
	* @param none	*/
	public CreateWorkArea(){
	}


	public static void main(String[] args){
		try{
			CreateWorkArea nf = new CreateWorkArea();
			if(args.length < 2){
				showUsage();
			}
			else{
      			String destination = args[1];
      			String codeBase = args[0];
      			nf.list(new File(codeBase), destination);
			}
		}
		catch(Exception e){
			//showUsage();
			e.printStackTrace();
		}
	}

	private static void showUsage(){
		System.out.println("The usage : "+
							"\n java CreateWorkArea source destination");
	}


  /**
	* This method performs the task of copying all the
	* jobs from the actual location to a temporary work location.
	* @param sourceLocation The <code>File</code> representing    *                        the base location from where to start
    *                        copying.
	*		  destination    The <code>String</code> representing the
	*                        the destination where to copy the jobs to.
   */
  public void list(File sourceLocation, String destination) throws Exception {
    File[] lists = sourceLocation.listFiles();
    File workBase = new File(destination);
    String fileSeparator = System.getProperty("file.separator");
    for(int i = 0 ; i < lists.length; i++){
      if(lists[i].isFile()){
        String name = lists[i].getAbsolutePath();
        FileCopy fc = new FileCopy(lists[i].getAbsolutePath(), workBase+fileSeparator+name.substring(name.indexOf(fileSeparator), name.length()));
        fc.run();
        //fc.copy(lists[i].getAbsolutePath(), workBase+"\\"+name.substring(name.indexOf("\\"), name.length()));
      }
      else if(lists[i].isDirectory()){
        list(lists[i], destination);
      }
    }
  }
}
