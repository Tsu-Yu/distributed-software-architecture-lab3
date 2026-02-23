/**
 * @(#)RegisterStudentHandler.java
 *
 * Copyright: Copyright (c) 2003,2004 Carnegie Mellon University
 *
 */
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.StringTokenizer;

/**
 * "Register a student for a course" command event handler.
 */
public class RegisterStudentHandler extends CommandEventHandler {

    /**
     * Lab3/RMI constructor: no EventBus needed.
     */
    public RegisterStudentHandler(DBInterface objDataBase) {
        super(objDataBase);
    }

    /**
     * Lab2 constructor (kept for compatibility).
     */
    public RegisterStudentHandler(DBInterface objDataBase, int iCommandEvCode, int iOutputEvCode) {
        super(objDataBase, iCommandEvCode, iOutputEvCode);
    }

    /**
     * Return true if the student has any registered course that conflicts with target course.
     * (Same logic as your CourseConflictChecker, but synchronous for Lab3 RMI flow.)
     */
    private boolean hasConflict(Student student, Course targetCourse) {
        ArrayList registered = student.getRegisteredCourses();
        for (int i = 0; i < registered.size(); i++) {
            Course c = (Course) registered.get(i);
            if (c.conflicts(targetCourse)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Process "Register a student for a course" command event.
     *
     * @param param expected format: "<SID> <CID> <SECTION>"
     * @return a string result of command processing (printed on client side)
     */
    public String execute(String param) {
        if (param == null) {
            return "Invalid input";
        }

        StringTokenizer st = new StringTokenizer(param);
        if (st.countTokens() != 3) {
            return "Usage: register <SID> <CID> <SECTION>";
        }

        String sSID = st.nextToken();
        String sCID = st.nextToken();
        String sSection = st.nextToken();

        try {
            // Remote calls: validate student/course.
            Student student = this.objDataBase.getStudentRecord(sSID);
            if (student == null) {
                return "Invalid student ID";
            }

            Course course = this.objDataBase.getCourseRecord(sCID, sSection);
            if (course == null) {
                return "Invalid course ID or course section";
            }

            // Conflict check (client-visible result).
            if (hasConflict(student, course)) {
                return "Registration conflicts";
            }

            // Remote call: perform registration in DB.
            this.objDataBase.makeARegistration(sSID, sCID, sSection);

            // Optional: you can also detect overbooking here if you want, but not required now.
            return "Successful!";

        } catch (RemoteException e) {
            return "Network error: cannot reach database service";
        }
    }
}