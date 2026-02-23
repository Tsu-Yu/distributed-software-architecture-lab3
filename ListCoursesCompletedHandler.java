/**
 * @(#)ListCoursesCompletedHandler.java
 *
 * Copyright: Copyright (c) 2003,2004 Carnegie Mellon University
 *
 */

import java.util.ArrayList;
import java.util.StringTokenizer;
import java.rmi.RemoteException;

/**
 * "List courses a student has completed" command event handler.
 */
public class ListCoursesCompletedHandler extends CommandEventHandler {

    /**
     * Lab3/RMI constructor: no EventBus needed.
     */ 
    public ListCoursesCompletedHandler(DBInterface objDataBase) {
        super(objDataBase);
    }
        
    /**
     * Construct "List courses a student has completed" command event handler.
     *
     * @param objDataBase reference to the database object
     * @param iCommandEvCode command event code to receive the commands to process
     * @param iOutputEvCode output event code to send the command processing result
     */
    public ListCoursesCompletedHandler(DBInterface objDataBase, int iCommandEvCode, int iOutputEvCode) {
        super(objDataBase, iCommandEvCode, iOutputEvCode);
    }

    /**
     * Process "List courses a student has completed" command event.
     *
     * @param param a string parameter for command
     * @return a string result of command processing
     */
    public String execute(String param) {
        // Parse the parameters.
        StringTokenizer objTokenizer = new StringTokenizer(param);
        String sSID = objTokenizer.nextToken();

        // Lab3: Remote calls must be wrapped with try/catch for RemoteException.
        try {
            // Get the list of courses the given student has completed.
            Student objStudent = this.objDataBase.getStudentRecord(sSID);
            if (objStudent == null) {
                return "Invalid student ID";
            }
            ArrayList vCourseID = objStudent.getCompletedCourses();

            // Construct a list of course information and return it.
            String sReturn = "";
            for (int i=0; i<vCourseID.size(); i++) {
                String sCID = (String) vCourseID.get(i);
                String sName = this.objDataBase.getCourseName(sCID);
                sReturn += (i == 0 ? "" : "\n") + sCID + " " + (sName == null ? "Unknown" : sName);
            }
            return sReturn;
        } catch (RemoteException e) {
            // Client-side friendly error message (Lab3: printing happens on client side).
            return "Network error: cannot reach database service";
        }
    }
}