import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side implementation of ChatInterface.
 *
 * Responsibilities:
 *  - Maintain a registry of connected clients (username → callback stub)
 *  - Broadcast messages to every connected client
 *  - Notify all clients when someone joins or leaves
 */
public class ChatServer extends UnicastRemoteObject implements ChatInterface {

    private static final long serialVersionUID = 1L;
    private static final int PORT = 1099;
    private static final String SERVICE_NAME = "ChatService";
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    // Thread-safe map: username → client callback stub
    private final Map<String, ClientCallback> clients = new ConcurrentHashMap<>();

    protected ChatServer() throws RemoteException {
        super();
    }

    // -------------------------------------------------------------------------
    // ChatInterface implementation
    // -------------------------------------------------------------------------

    @Override
    public synchronized void register(String username, ClientCallback callback)
            throws RemoteException {

        if (clients.containsKey(username)) {
            // Reject duplicate usernames
            callback.receiveMessage("[SERVER] Username '" + username
                    + "' is already taken. Please reconnect with a different name.");
            return;
        }

        clients.put(username, callback);
        System.out.println("[" + now() + "] " + username + " joined. "
                + "Online: " + clients.size());

        broadcast("[SERVER] " + username + " has joined the chat. ("
                + clients.size() + " user(s) online)", null);
    }

    @Override
    public synchronized void unregister(String username) throws RemoteException {
        if (clients.remove(username) != null) {
            System.out.println("[" + now() + "] " + username + " left. "
                    + "Online: " + clients.size());
            broadcast("[SERVER] " + username + " has left the chat. ("
                    + clients.size() + " user(s) online)", null);
        }
    }

    @Override
    public void sendMessage(String username, String message) throws RemoteException {
        String formatted = "[" + now() + "] " + username + ": " + message;
        System.out.println(formatted);
        broadcast(formatted, null); // broadcast to everyone including sender
    }

    @Override
    public String getConnectedUsers() throws RemoteException {
        if (clients.isEmpty()) {
            return "(no users connected)";
        }
        return String.join("\n", clients.keySet());
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    /**
     * Send a message to all connected clients.
     * Clients that fail to receive (e.g. disconnected abruptly) are removed.
     *
     * @param message the message to deliver
     * @param exclude username to skip (null = send to everyone)
     */
    private void broadcast(String message, String exclude) {
        for (Map.Entry<String, ClientCallback> entry : clients.entrySet()) {
            if (entry.getKey().equals(exclude)) continue;
            try {
                entry.getValue().receiveMessage(message);
            } catch (RemoteException e) {
                // Client is unreachable — remove silently
                System.out.println("[" + now() + "] Removing unreachable client: "
                        + entry.getKey());
                clients.remove(entry.getKey());
            }
        }
    }

    private static String now() {
        return LocalTime.now().format(TIME_FMT);
    }

    // -------------------------------------------------------------------------
    // Entry point
    // -------------------------------------------------------------------------

    public static void main(String[] args) {
        try {
            ChatServer server = new ChatServer();

            // Create (or reuse) the RMI registry on the default port 1099
            Registry registry;
            try {
                registry = LocateRegistry.createRegistry(PORT);
                System.out.println("RMI registry started on port " + PORT);
            } catch (RemoteException e) {
                // Registry already running — just get a reference to it
                registry = LocateRegistry.getRegistry(PORT);
                System.out.println("Using existing RMI registry on port " + PORT);
            }

            registry.rebind(SERVICE_NAME, server);
            System.out.println("ChatServer is ready. Waiting for clients...");
            System.out.println("Service bound as: " + SERVICE_NAME);

        } catch (RemoteException e) {
            System.err.println("Failed to start ChatServer: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
