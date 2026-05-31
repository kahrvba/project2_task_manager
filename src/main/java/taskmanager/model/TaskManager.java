package taskmanager.model;

import java.util.ArrayList;
import java.util.List;

public class TaskManager {
    private List<Task> tasks = new ArrayList<>();

    public synchronized void addTask(Task task) {
        tasks.add(task);
    }

    public synchronized boolean deleteTask(int id) {
        return tasks.removeIf(t -> t.getId() == id);
    }

    public synchronized boolean markComplete(int id) {
        for (Task t : tasks) {
            if (t.getId() == id) {
                t.setCompleted(true);
                return true;
            }
        }
        return false;
    }

    public synchronized List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public synchronized void setTasks(List<Task> tasks) {
        this.tasks = new ArrayList<>(tasks);
    }

    public synchronized int getTaskCount() {
        return tasks.size();
    }
}
