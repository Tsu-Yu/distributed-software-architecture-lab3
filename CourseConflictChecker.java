import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;
import java.util.StringTokenizer;

// Lab2: Course conflict checker component (Modification C)
public class CourseConflictChecker implements Observer {

    // Use DBInterface so this component can work with an RMI stub.
    private DBInterface db;

    public CourseConflictChecker(DBInterface db) {
        this.db = db;
        EventBus.subscribeTo(EventBus.EV_REGISTER_STUDENT_APPROVED, this);
    }

    /**
     * Return true if the student has any registered course that conflicts with target course.
     */
    public boolean hasConflict(Student student, Course targetCourse) {
        ArrayList registered = student.getRegisteredCourses();
        for (int i = 0; i < registered.size(); i++) {
            Course c = (Course) registered.get(i);
            if (c.conflicts(targetCourse)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void update(Observable event, Object param) {
        if (!(param instanceof String)) {
            return;
        }

        StringTokenizer objTokenizer = new StringTokenizer((String) param);
        if (objTokenizer.countTokens() != 3) {
            return;
        }

        String sSID = objTokenizer.nextToken();
        String sCID = objTokenizer.nextToken();
        String sSection = objTokenizer.nextToken();

        // Lab3: Remote calls must be wrapped with try/catch for RemoteException.
        try {
            Student objStudent = this.db.getStudentRecord(sSID);
            Course objCourse = this.db.getCourseRecord(sCID, sSection);

            if (objStudent == null) {
                EventBus.announce(EventBus.EV_SHOW, "Invalid student ID");
                return;
            }
            if (objCourse == null) {
                EventBus.announce(EventBus.EV_SHOW, "Invalid course ID or course section");
                return;
            }

            if (this.hasConflict(objStudent, objCourse)) {
                EventBus.announce(EventBus.EV_SHOW, "Registration conflicts");
                return;
            }

            this.db.makeARegistration(sSID, sCID, sSection);
            EventBus.announce(EventBus.EV_SHOW, "Successful!");

        } catch (RemoteException e) {
            // Client-side friendly error message (Lab3: printing happens on client side).
            EventBus.announce(EventBus.EV_SHOW, "Network error: cannot reach database service");
        }
    }
}