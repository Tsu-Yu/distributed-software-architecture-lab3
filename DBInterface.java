import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * Lab3: DBInterface defines remote methods that clients/servers can call over RMI.
 */
public interface DBInterface extends Remote {

    // Return all student records from the database.
    ArrayList getAllStudentRecords() throws RemoteException;

    // Return all course records from the database.
    ArrayList getAllCourseRecords() throws RemoteException;
    
    // Lookup and return a student name by student ID.
    String getStudentName(String sSID) throws RemoteException;

    // Lookup and return a student record by student ID.
    Student getStudentRecord(String sSID) throws RemoteException;

    // Lookup and return a course name by course ID.
    String getCourseName(String sCID) throws RemoteException;

    // Lookup and return a course record by course ID + section.
    Course getCourseRecord(String sCID, String sSection) throws RemoteException;

    // Make a registration (student registers for a course).
    void makeARegistration(String sSID, String sCID, String sSection) throws RemoteException;
}