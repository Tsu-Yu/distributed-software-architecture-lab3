import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Client provides a CLI to call remote activities via RMI.
 * (Lab3：Client looks up handlers and prints/logs on client side)
 */
public class Client {

    // Handler registry settings (must match Server.java)
    private static final String HOST = "localhost";
    private static final int HANDLER_PORT = 1100;

    // Simple command -> remote binding name mapping
    private static Map<String, String> buildCommandMap() {
        Map<String, String> map = new HashMap<>();
        map.put("listAllStudents", "ListAllStudents");
        map.put("listAllCourses", "ListAllCourses");
        map.put("listCoursesCompleted", "ListCoursesCompleted");
        map.put("listCoursesRegistered", "ListCoursesRegistered");
        map.put("listStudentsRegistered", "ListStudentsRegistered");
        map.put("register", "RegisterStudent");
        return map;
    }

    /**
     * Append a log entry to a local log file (client side logging).
     */
    private static void logToFile(String line) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("client.log", true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            // If logging fails, we still allow the client to continue.
            System.out.println("Warning: failed to write log file.");
        }
    }

    public static void main(String[] args) {
        Map<String, String> cmdMap = buildCommandMap();

        try {
            // Connect to handler registry.
            Registry handlerRegistry = LocateRegistry.getRegistry(HOST, HANDLER_PORT);

            System.out.println("Client connected to Handler Registry on port " + HANDLER_PORT);
            System.out.println("Commands:");
            System.out.println("  listAllStudents");
            System.out.println("  listAllCourses");
            System.out.println("  listCoursesCompleted <SID>");
            System.out.println("  listCoursesRegistered <SID>");
            System.out.println("  listStudentsRegistered <CID> <SECTION>");
            System.out.println("  register <SID> <CID> <SECTION>");
            System.out.println("  quit");

            Scanner sc = new Scanner(System.in);

            while (true) {
                System.out.print("> ");
                String line = sc.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (line.equalsIgnoreCase("quit")) {
                    break;
                }

                // Parse command + args
                String[] parts = line.split("\\s+");
                String cmd = parts[0];

                if (!cmdMap.containsKey(cmd)) {
                    System.out.println("Unknown command: " + cmd);
                    continue;
                }

                // Build param string for execute(param)
                // For commands without args, param is empty.
                String param = "";
                if (parts.length > 1) {
                    // Join the remaining tokens back into a single string
                    StringBuilder sb = new StringBuilder();
                    for (int i = 1; i < parts.length; i++) {
                        if (i > 1) sb.append(" ");
                        sb.append(parts[i]);
                    }
                    param = sb.toString();
                }

                String bindName = cmdMap.get(cmd);

                try {
                    // Lookup remote activity and execute it.
                    IActivity activity = (IActivity) handlerRegistry.lookup(bindName);
                    String result = activity.execute(param);

                    // Printing happens on client side (Lab3 requirement).
                    System.out.println(result);

                    // Logging happens on client side (Lab3 requirement).
                    String logLine = LocalDateTime.now() + " | " + line + " | " + result;
                    logToFile(logLine);

                } catch (Exception e) {
                    System.out.println("Error: failed to execute command. " + e);
                    e.printStackTrace(); // optional but helpful during debugging
                    String logLine = LocalDateTime.now() + " | " + line + " | ERROR: " + e.toString();
                    logToFile(logLine);
                }
            }

            sc.close();
            System.out.println("Client exited.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}