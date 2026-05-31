package taskmanager.file;

import taskmanager.model.Task;
import taskmanager.util.AppLogger;

import java.io.*;
import java.util.List;

public class FileManager {

    private static final String EXPORT_FILE = "tasks_export.txt";
    private static final String BACKUP_FILE = "tasks_backup.ser";

    public static void exportText(List<Task> tasks) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(EXPORT_FILE))) {
            writer.println("=== Task Manager Export ===");
            writer.println("Total tasks: " + tasks.size());
            writer.println();
            for (Task t : tasks) {
                writer.println("ID       : " + t.getId());
                writer.println("Title    : " + t.getTitle());
                writer.println("Desc     : " + t.getDescription());
                writer.println("Due Date : " + t.getDueDate());
                writer.println("Done     : " + (t.isCompleted() ? "Yes" : "No"));
                writer.println("---");
            }
        }
        AppLogger.log("Exported " + tasks.size() + " tasks to " + EXPORT_FILE);
    }

    public static void backupBinary(List<Task> tasks) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(BACKUP_FILE))) {
            oos.writeObject(tasks);
        }
        AppLogger.log("Binary backup saved to " + BACKUP_FILE);
    }

    @SuppressWarnings("unchecked")
    public static List<Task> restoreBackup() throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(BACKUP_FILE))) {
            return (List<Task>) ois.readObject();
        }
    }
}
