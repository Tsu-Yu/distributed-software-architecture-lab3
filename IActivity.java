import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Lab3: IActivity defines a remote executable command.
 */
public interface IActivity extends Remote {

    /**
     * Execute a command remotely and return a printable result.
     */
    String execute(String param) throws RemoteException;
}