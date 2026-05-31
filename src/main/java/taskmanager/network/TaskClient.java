package taskmanager.network;

import taskmanager.util.AppLogger;

import java.io.*;
import java.net.*;

/**
 * Simple socket client that requests the task count from TaskServer.
 */
public class TaskClient {

    public static String getTaskCount() {
        try (Socket socket = new Socket("localhost", TaskServer.PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            out.println("GET_COUNT");
            String response = in.readLine();
            AppLogger.log("Client received: " + response);
            return response;

        } catch (IOException e) {
            AppLogger.error("TaskClient error", e);
            return "Error: " + e.getMessage();
        }
    }
}
