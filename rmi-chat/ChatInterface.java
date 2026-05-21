import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Remote interface defining the methods clients can invoke on the chat server.
 */
public interface ChatInterface extends Remote {

    /**
     * Register a new client with the server.
     *
     * @param username the display name for the client
     * @param callback the client's callback stub so the server can push messages
     * @throws RemoteException if the remote call fails
     */
    void register(String username, ClientCallback callback) throws RemoteException;

    /**
     * Unregister a client from the server (called on disconnect).
     *
     * @param username the display name of the client leaving
     * @throws RemoteException if the remote call fails
     */
    void unregister(String username) throws RemoteException;

    /**
     * Broadcast a message from a client to all other connected clients.
     *
     * @param username the sender's display name
     * @param message  the message text
     * @throws RemoteException if the remote call fails
     */
    void sendMessage(String username, String message) throws RemoteException;

    /**
     * Retrieve the list of currently connected users.
     *
     * @return a newline-separated string of usernames
     * @throws RemoteException if the remote call fails
     */
    String getConnectedUsers() throws RemoteException;
}
