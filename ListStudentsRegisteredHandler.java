/**
 * @(#)ListStudentsRegisteredHandler.java
 *
 * Copyright: Copyright (c) 2003,2004 Carnegie Mellon University
 *
 */

import java.util.ArrayList;
import java.util.StringTokenizer;
import java.rmi.RemoteException;


/**
 * "List students who registered for a course" command event handler.
 */
public class ListStudentsRegisteredHandler extends CommandEventHandler {
    
    /**
     * Lab3/RMI constructor: no EventBus needed.
     */
    public ListStudentsRegisteredHandler(DBInterface objDataBase) {
        super(objDataBase);
    }
    
    /**
     * Construct "List students who registered for a course" command event handler.
     *
     * @param objDataBase reference to the database object
     * @param iCommandEvCode command event code to receive the commands to process
     * @param iOutputEvCode output event code to send the command processing result
     */
    public ListStudentsRegisteredHandler(DBInterface objDataBase, int iCommandEvCode, int iOutputEvCode) {
        super(objDataBase, iCommandEvCode, iOutputEvCode);
    }

    /**
     * Process "List students who registered for a course" command event.
     *
     * @param param a string parameter for command
     * @return a string result of command processing
     */
    public String execute(String param) {
        // Parse the parameters.
        StringTokenizer objTokenizer = new StringTokenizer(param);
        String sCID     = objTokenizer.nextToken();
        String sSection = objTokenizer.nextToken();

        // Lab3: Remote calls must be wrapped with try/catch for RemoteException.
        try {
            // Get the list of students who registered for the given course.
            Course objCourse = this.objDataBase.getCourseRecord(sCID, sSection);
            if (objCourse == null) {
                return "Invalid course ID or course section";
            }
            ArrayList vStudent = objCourse.getRegisteredStudents();

            // Construct a list of student information and return it.
            String sReturn = "";
            for (int i=0; i<vStudent.size(); i++) {
                sReturn += (i == 0 ? "" : "\n") + ((Student) vStudent.get(i)).toString();
            }
            return sReturn;
        } catch (RemoteException e) {
            // Client-side friendly error message (Lab3: printing happens on client side).
            return "Network error: cannot reach database service";
        }
    }
}