/**
 * @(#)ListAllStudentsHandler.java
 *
 * Copyright: Copyright (c) 2003,2004 Carnegie Mellon University
 *
 */

import java.util.ArrayList;
import java.rmi.RemoteException;


/**
 * "List all students" command event handler.
 */
public class ListAllStudentsHandler extends CommandEventHandler {

    /**
     * Lab3/RMI constructor: no EventBus needed.
     */
    public ListAllStudentsHandler(DBInterface objDataBase) {
        super(objDataBase);
    }

    /**
     * Construct "List all students" command event handler.
     *
     * @param objDataBase reference to the database object
     * @param iCommandEvCode command event code to receive the commands to process
     * @param iOutputEvCode output event code to send the command processing result
     */
    public ListAllStudentsHandler(DBInterface objDataBase, int iCommandEvCode, int iOutputEvCode) {
        super(objDataBase, iCommandEvCode, iOutputEvCode);
    }

    /**
     * Process "List all students" command event.
     *
     * @param param a string parameter for command
     * @return a string result of command processing
     */
    public String execute(String param) {
        // Lab3: Remote calls must be wrapped with try/catch for RemoteException.
        try {
            // Get all student records.
            ArrayList vStudent = this.objDataBase.getAllStudentRecords();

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