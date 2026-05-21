import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

/**
 * Automated test for the RMI Chat System.
 * Users: Atronos, Beka, Eleni, Abu, Muhajir
 */
public class TestChat {

    // Callback that records all received messages
    static class TestCallback extends UnicastRemoteObject implements ClientCallback {
        private static final long serialVersionUID = 1L;
        private final String name;
        private final List<String> inbox = new ArrayList<>();

        TestCallback(String name) throws RemoteException {
            super();
            this.name = name;
        }

        @Override
        public void receiveMessage(String message) throws RemoteException {
            inbox.add(message);
            System.out.println("  [" + name + " received] " + message);
        }

        boolean hasMessage(String... keywords) {
            return inbox.stream().anyMatch(m -> {
                for (String kw : keywords) {
                    if (!m.contains(kw)) return false;
                }
                return true;
            });
        }
    }

    // -------------------------------------------------------------------------
    static int passed = 0;
    static int failed = 0;

    static void check(String testName, boolean condition) {
        if (condition) {
            System.out.println("  PASS — " + testName + "\n");
            passed++;
        } else {
            System.out.println("  FAIL — " + testName + "\n");
            failed++;
        }
    }

    // -------------------------------------------------------------------------

    public static void main(String[] args) throws Exception {

        System.out.println("==============================================");
        System.out.println("   RMI Chat System — Group Test");
        System.out.println("   Users: Atronos, Beka, Eleni, Abu, Muhajir");
        System.out.println("==============================================\n");

        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        ChatInterface server = (ChatInterface) registry.lookup("ChatService");

        // --- Create callbacks for all 5 users ---
        TestCallback atronos = new TestCallback("Atronos");
        TestCallback beka    = new TestCallback("Beka");
        TestCallback eleni   = new TestCallback("Eleni");
        TestCallback abu     = new TestCallback("Abu");
        TestCallback muhajir = new TestCallback("Muhajir");

        // =====================================================================
        // TEST 1 — All 5 users join
        // =====================================================================
        System.out.println("--- TEST 1: All 5 users join the chat ---");
        server.register("Atronos", atronos); Thread.sleep(200);
        server.register("Beka",    beka);    Thread.sleep(200);
        server.register("Eleni",   eleni);   Thread.sleep(200);
        server.register("Abu",     abu);     Thread.sleep(200);
        server.register("Muhajir", muhajir); Thread.sleep(200);

        check("Atronos notified when Beka joined",    atronos.hasMessage("Beka",    "joined"));
        check("Beka notified when Eleni joined",      beka.hasMessage("Eleni",   "joined"));
        check("Eleni notified when Abu joined",       eleni.hasMessage("Abu",    "joined"));
        check("Abu notified when Muhajir joined",     abu.hasMessage("Muhajir", "joined"));

        // =====================================================================
        // TEST 2 — All 5 users appear in the user list
        // =====================================================================
        System.out.println("--- TEST 2: All 5 users appear in /users list ---");
        String userList = server.getConnectedUsers();
        System.out.println("  Connected users:\n    "
                + userList.replace("\n", "\n    ") + "\n");
        check("All 5 users listed",
                userList.contains("Atronos") &&
                userList.contains("Beka")    &&
                userList.contains("Eleni")   &&
                userList.contains("Abu")     &&
                userList.contains("Muhajir"));

        // =====================================================================
        // TEST 3 — Atronos greets the group
        // =====================================================================
        System.out.println("--- TEST 3: Atronos greets the group ---");
        server.sendMessage("Atronos", "Hello everyone! Good to see you all here.");
        Thread.sleep(300);
        check("Beka received Atronos greeting",    beka.hasMessage("Atronos",    "Hello everyone"));
        check("Eleni received Atronos greeting",   eleni.hasMessage("Atronos",   "Hello everyone"));
        check("Abu received Atronos greeting",     abu.hasMessage("Atronos",     "Hello everyone"));
        check("Muhajir received Atronos greeting", muhajir.hasMessage("Atronos", "Hello everyone"));

        // =====================================================================
        // TEST 4 — Beka replies to Atronos
        // =====================================================================
        System.out.println("--- TEST 4: Beka replies to Atronos ---");
        server.sendMessage("Beka", "Hi Atronos! Happy to be here.");
        Thread.sleep(300);
        check("Atronos received Beka reply",  atronos.hasMessage("Beka", "Happy to be here"));
        check("Eleni received Beka reply",    eleni.hasMessage("Beka",   "Happy to be here"));
        check("Muhajir received Beka reply",  muhajir.hasMessage("Beka", "Happy to be here"));

        // =====================================================================
        // TEST 5 — Eleni asks the group a question
        // =====================================================================
        System.out.println("--- TEST 5: Eleni asks the group a question ---");
        server.sendMessage("Eleni", "Abu and Muhajir, are you ready for the presentation?");
        Thread.sleep(300);
        check("Abu received Eleni's question",     abu.hasMessage("Eleni",     "presentation"));
        check("Muhajir received Eleni's question", muhajir.hasMessage("Eleni", "presentation"));
        check("Atronos received Eleni's question", atronos.hasMessage("Eleni", "presentation"));

        // =====================================================================
        // TEST 6 — Abu and Muhajir respond
        // =====================================================================
        System.out.println("--- TEST 6: Abu and Muhajir respond ---");
        server.sendMessage("Abu",     "Yes Eleni, I am ready!");
        Thread.sleep(200);
        server.sendMessage("Muhajir", "Almost ready, just finishing my slides.");
        Thread.sleep(300);
        check("Eleni received Abu's response",      eleni.hasMessage("Abu",     "ready"));
        check("Eleni received Muhajir's response",  eleni.hasMessage("Muhajir", "slides"));
        check("Beka received Abu's response",       beka.hasMessage("Abu",      "ready"));
        check("Atronos received Muhajir's response",atronos.hasMessage("Muhajir","slides"));

        // =====================================================================
        // TEST 7 — Duplicate username rejected
        // =====================================================================
        System.out.println("--- TEST 7: Duplicate username 'Eleni' rejected ---");
        TestCallback fakeEleni = new TestCallback("FakeEleni");
        server.register("Eleni", fakeEleni);
        Thread.sleep(300);
        check("Duplicate 'Eleni' was rejected", fakeEleni.hasMessage("already taken"));
        UnicastRemoteObject.unexportObject(fakeEleni, true);

        // =====================================================================
        // TEST 8 — Beka leaves, everyone notified
        // =====================================================================
        System.out.println("--- TEST 8: Beka leaves the chat ---");
        server.unregister("Beka");
        Thread.sleep(300);
        check("Atronos notified Beka left",  atronos.hasMessage("Beka", "left"));
        check("Eleni notified Beka left",    eleni.hasMessage("Beka",   "left"));
        check("Abu notified Beka left",      abu.hasMessage("Beka",     "left"));
        check("Muhajir notified Beka left",  muhajir.hasMessage("Beka", "left"));

        // =====================================================================
        // TEST 9 — Beka no longer in user list
        // =====================================================================
        System.out.println("--- TEST 9: Beka removed from user list ---");
        String listAfter = server.getConnectedUsers();
        check("Beka gone, others still present",
                !listAfter.contains("Beka") &&
                 listAfter.contains("Atronos") &&
                 listAfter.contains("Eleni")   &&
                 listAfter.contains("Abu")     &&
                 listAfter.contains("Muhajir"));

        // =====================================================================
        // TEST 10 — Remaining 4 users still chat normally
        // =====================================================================
        System.out.println("--- TEST 10: Remaining users continue chatting ---");
        server.sendMessage("Atronos", "Good luck with the presentation everyone!");
        Thread.sleep(300);
        check("Eleni received Atronos good luck message",
                eleni.hasMessage("Atronos", "Good luck"));
        check("Abu received Atronos good luck message",
                abu.hasMessage("Atronos", "Good luck"));
        check("Muhajir received Atronos good luck message",
                muhajir.hasMessage("Atronos", "Good luck"));

        // --- Cleanup ---
        server.unregister("Atronos");
        server.unregister("Eleni");
        server.unregister("Abu");
        server.unregister("Muhajir");

        UnicastRemoteObject.unexportObject(atronos, true);
        UnicastRemoteObject.unexportObject(beka,    true);
        UnicastRemoteObject.unexportObject(eleni,   true);
        UnicastRemoteObject.unexportObject(abu,     true);
        UnicastRemoteObject.unexportObject(muhajir, true);

        // --- Final Summary ---
        System.out.println("==============================================");
        System.out.println("  Results: " + passed + " passed, " + failed + " failed");
        System.out.println("==============================================");

        System.exit(failed > 0 ? 1 : 0);
    }
}
