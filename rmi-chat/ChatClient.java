import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;

/**
 * Client application for the RMI chat system.
 *
 * Each client:
 *  1. Exports itself as a remote object (ClientCallback) so the server can
 *     push messages back to it.
 *  2. Looks up the ChatService in the RMI registry.
 *  3. Registers with the server using a chosen username.
 *  4. Reads lines from stdin and sends them to the server.
 *  5. Unregisters cleanly on exit (type /quit).
 *
 * Usage:
 *   java ChatClient [serverHost]
 *
 * If serverHost is omitted, "localhost" is used.
 */
public class ChatClient extends UnicastRemoteObject implements ClientCallback {

    private static final long serialVersionUID = 1L;
    private static final int    PORT         = 1099;
    private static final String SERVICE_NAME = "ChatService";

    private final String username;

    protected ChatClient(String username) throws RemoteException {
        super(); // export this object so the server can call receiveMessage()
        this.username = username;
    }

    // -------------------------------------------------------------------------
    // ClientCallback implementation  (called by the server)
    // -------------------------------------------------------------------------

    @Override
    public void receiveMessage(String message) throws RemoteException {
        // Print incoming messages on a new line so they don't collide with
        // whatever the user is currently typing.
        System.out.println("\n" + message);
        System.out.print(username + "> "); // re-print the prompt
    }

    // -------------------------------------------------------------------------
    // Entry point
    // -------------------------------------------------------------------------

    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "localhost";

        Scanner scanner = new Scanner(System.in);

        // --- Choose a username ---
        System.out.print("Enter your username: ");
        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty. Exiting.");
            return;
        }

        ChatClient client = null;
        ChatInterface server = null;

        try {
            // Export the client as a remote object (callback)
            client = new ChatClient(username);

            // Look up the chat service in the RMI registry
            Registry registry = LocateRegistry.getRegistry(host, PORT);
            server = (ChatInterface) registry.lookup(SERVICE_NAME);

            // Register with the server
            server.register(username, client);

            System.out.println("Connected to chat server at " + host + ":" + PORT);
            System.out.println("Commands:");
            System.out.println("  /users  — list connected users");
            System.out.println("  /quit   — disconnect and exit");
            System.out.println("------------------------------------------");

        } catch (Exception e) {
            System.err.println("Could not connect to server: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        // --- Main input loop ---
        final ChatInterface serverRef  = server;
        final ChatClient    clientRef  = client;
        final String        usernameRef = username;

        // Shutdown hook for Ctrl+C / unexpected termination
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                serverRef.unregister(usernameRef);
                UnicastRemoteObject.unexportObject(clientRef, true);
            } catch (Exception ignored) { }
        }));

        System.out.print(username + "> ");

        while (scanner.hasNextLine()) {
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                System.out.print(username + "> ");
                continue;
            }

            try {
                if (input.equalsIgnoreCase("/quit")) {
                    server.unregister(username);
                    UnicastRemoteObject.unexportObject(client, true);
                    System.out.println("Disconnected. Goodbye!");
                    break;

                } else if (input.equalsIgnoreCase("/users")) {
                    System.out.println("--- Connected users ---");
                    System.out.println(server.getConnectedUsers());
                    System.out.println("----------------------");

                } else {
                    server.sendMessage(username, input);
                }

            } catch (RemoteException e) {
                System.err.println("Lost connection to server: " + e.getMessage());
                break;
            }

            System.out.print(username + "> ");
        }

        scanner.close();
    }
}
