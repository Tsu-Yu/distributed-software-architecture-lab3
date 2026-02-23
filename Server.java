import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Lab3: Server publishes activity handlers in its own RMI registry.
 */
public class Server {

    public static void main(String[] args) {
        try {
            String host = "localhost";

            // DB registry config (must match Database.java)
            int dbPort = 1099;
            String dbBindName = "Database";

            // Handler registry config (must be different from DB port)
            int handlerPort = 1100;

            // 1) Lookup DB remote reference from DB registry.
            Registry dbRegistry = LocateRegistry.getRegistry(host, dbPort);
            DBInterface db = (DBInterface) dbRegistry.lookup(dbBindName);

            // 2) Create handler registry on a different port.
            Registry handlerRegistry = LocateRegistry.createRegistry(handlerPort);

            // 3) Instantiate handlers using DBInterface reference.
            //    Note: event codes are not needed anymore for RMI calls,
            //    so we pass dummy values (0,0). The handler logic will still work.
            CommandEventHandler listAllStudents = new ListAllStudentsHandler(db);
            CommandEventHandler listAllCourses  = new ListAllCoursesHandler(db);
            CommandEventHandler listCoursesCompleted = new ListCoursesCompletedHandler(db);
            CommandEventHandler listCoursesRegistered = new ListCoursesRegisteredHandler(db);
            CommandEventHandler listStudentsRegistered = new ListStudentsRegisteredHandler(db);
            CommandEventHandler registerStudent = new RegisterStudentHandler(db);

            // 4) Wrap handlers as remote IActivity objects and bind them.
            handlerRegistry.rebind("ListAllStudents", new ActivityStub(listAllStudents));
            handlerRegistry.rebind("ListAllCourses", new ActivityStub(listAllCourses));
            handlerRegistry.rebind("ListCoursesCompleted", new ActivityStub(listCoursesCompleted));
            handlerRegistry.rebind("ListCoursesRegistered", new ActivityStub(listCoursesRegistered));
            handlerRegistry.rebind("ListStudentsRegistered", new ActivityStub(listStudentsRegistered));
            handlerRegistry.rebind("RegisterStudent", new ActivityStub(registerStudent));

            System.out.println("Server (Handler Registry) is running on port " + handlerPort);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}