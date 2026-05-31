package taskmanager.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import taskmanager.db.DBConnection;
import taskmanager.network.TaskServer;
import taskmanager.util.AppLogger;

public class MainApp extends Application {

    private TaskServer taskServer;
    private Thread serverThread;

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Start socket server in background
        taskServer = new TaskServer();
        serverThread = new Thread(taskServer, "TaskServer-Thread");
        serverThread.setDaemon(true);
        serverThread.start();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/taskmanager/main.fxml"));
        Scene scene = new Scene(loader.load(), 900, 600);
        primaryStage.setTitle("Personal Task Manager");
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> shutdown());
        primaryStage.show();
        AppLogger.log("Application started.");
    }

    private void shutdown() {
        if (taskServer != null)
            taskServer.stop();
        try {
            DBConnection.getInstance().close();
        } catch (Exception e) {
            AppLogger.log("Error while closing database: " + e.getMessage());
            e.printStackTrace();
        }
        AppLogger.log("Application shut down.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
