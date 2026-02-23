import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Lab3: ActivityStub is a remote wrapper that exposes an existing CommandEventHandler
 * as an RMI callable IActivity.
 */
public class ActivityStub extends UnicastRemoteObject implements IActivity {

    private CommandEventHandler handler;

    public ActivityStub(CommandEventHandler handler) throws RemoteException {
        super(); // export this remote object
        this.handler = handler;
    }

    @Override
    public String execute(String param) throws RemoteException {
        // Delegate to the original handler logic.
        return handler.execute(param);
    }
}