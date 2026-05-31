package taskmanager.thread;

import taskmanager.db.TaskDAO;
import taskmanager.file.FileManager;
import taskmanager.model.Task;
import taskmanager.model.TaskManager;
import taskmanager.util.AppLogger;

import java.util.List;

/**
 * Background thread that auto-saves tasks to a backup file every 30 seconds.
 */
public class AutoSaveThread extends Thread {

    private final TaskManager taskManager;
    private volatile boolean running = true;

    public AutoSaveThread(TaskManager taskManager) {
        this.taskManager = taskManager;
        setDaemon(true); // Dies when main application exits
        setName("AutoSave-Thread");
    }

    @Override
    public void run() {
        AppLogger.log("AutoSave thread started.");
        while (running) {
            try {
                Thread.sleep(30_000); // every 30 seconds
                List<Task> tasks = taskManager.getAllTasks();
                FileManager.backupBinary(tasks);
                AppLogger.log("AutoSave: backed up " + tasks.size() + " tasks.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                AppLogger.error("AutoSave failed", e);
            }
        }
        AppLogger.log("AutoSave thread stopped.");
    }

    public void stopThread() {
        running = false;
        interrupt();
    }
}
