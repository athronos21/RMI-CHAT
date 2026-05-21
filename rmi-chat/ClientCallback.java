import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Remote callback interface that the server uses to push messages to a client.
 * Each client exports an object implementing this interface so the server can
 * call it directly (server-to-client push).
 */
public interface ClientCallback extends Remote {

    /**
     * Deliver a message to this client.
     *
     * @param message the formatted message string to display
     * @throws RemoteException if the remote call fails
     */
    void receiveMessage(String message) throws RemoteException;
}
