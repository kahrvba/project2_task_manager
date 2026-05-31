package taskmanager.network;

import taskmanager.db.TaskDAO;
import taskmanager.util.AppLogger;

import java.io.*;
import java.net.*;

/**
 * Simple socket server that responds with the current task count.
 * Runs on port 9090. Start it in a daemon thread from the main application.
 */
public class TaskServer implements Runnable {

    public static final int PORT = 9090;
    private volatile boolean running = true;

    @Override
    public void run() {
        AppLogger.log("TaskServer listening on port " + PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            serverSocket.setSoTimeout(1000); // allow clean shutdown
            while (running) {
                try {
                    Socket client = serverSocket.accept();
                    handleClient(client);
                } catch (SocketTimeoutException ignored) {
                    // loop and check running flag
                }
            }
        } catch (IOException e) {
            AppLogger.error("TaskServer error", e);
        }
        AppLogger.log("TaskServer stopped.");
    }

    private void handleClient(Socket client) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {
            String request = in.readLine();
            AppLogger.log("Server received: " + request);
            if ("GET_COUNT".equalsIgnoreCase(request)) {
                int count = new TaskDAO().countAll();
                out.println("TASK_COUNT:" + count);
            } else {
                out.println("UNKNOWN_COMMAND");
            }
        } catch (Exception e) {
            AppLogger.error("Client handling error", e);
        }
    }

    public void stop() {
        running = false;
    }
}
