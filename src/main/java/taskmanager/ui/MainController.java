package taskmanager.ui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import taskmanager.db.TaskDAO;
import taskmanager.file.FileManager;
import taskmanager.model.Task;
import taskmanager.model.TaskManager;
import taskmanager.network.TaskClient;
import taskmanager.thread.AutoSaveThread;
import taskmanager.util.AppLogger;

import java.sql.SQLException;
import java.util.List;

public class MainController {

    // ── Form fields ──────────────────────────────────────────────────────────
    @FXML private TextField titleField;
    @FXML private TextArea  descField;
    @FXML private TextField dueDateField;

    // ── Table ────────────────────────────────────────────────────────────────
    @FXML private TableView<Task>            taskTable;
    @FXML private TableColumn<Task, Integer> colId;
    @FXML private TableColumn<Task, String>  colTitle;
    @FXML private TableColumn<Task, String>  colDueDate;
    @FXML private TableColumn<Task, Boolean> colDone;

    // ── Status bar ───────────────────────────────────────────────────────────
    @FXML private Label statusLabel;

    private final TaskManager taskManager = new TaskManager();
    private TaskDAO taskDAO;
    private final ObservableList<Task> tableData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colDueDate.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        colDone.setCellValueFactory(new PropertyValueFactory<>("completed"));
        taskTable.setItems(tableData);

        try {
            taskDAO = new TaskDAO();
            refreshTable();
        } catch (SQLException e) {
            showError("DB init failed: " + e.getMessage());
        }

        // Start autosave
        new AutoSaveThread(taskManager).start();
        setStatus("Ready");
    }

    @FXML
    private void handleAddTask() {
        String title = titleField.getText().trim();
        String desc  = descField.getText().trim();
        String date  = dueDateField.getText().trim();

        // ── Validation ───────────────────────────────────────────────────────
        if (title.isEmpty()) { showError("Title cannot be empty."); return; }
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            showError("Date must be YYYY-MM-DD.");
            return;
        }

        try {
            Task task = new Task(title, desc, date);
            taskDAO.insert(task);
            taskManager.addTask(task);
            tableData.add(task);
            clearForm();
            setStatus("Task added: " + title);
            AppLogger.log("Task added: " + task);
        } catch (SQLException e) {
            AppLogger.error("Insert failed", e);
            showError("Could not save task: " + e.getMessage());
        }
    }

    @FXML
    private void handleMarkComplete() {
        Task selected = taskTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("Select a task first."); return; }
        try {
            selected.setCompleted(true);
            taskDAO.update(selected);
            taskManager.markComplete(selected.getId());
            taskTable.refresh();
            setStatus("Marked complete: " + selected.getTitle());
            AppLogger.log("Task completed: " + selected);
        } catch (SQLException e) {
            AppLogger.error("Update failed", e);
            showError("Could not update task.");
        }
    }

    @FXML
    private void handleDeleteTask() {
        Task selected = taskTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("Select a task to delete."); return; }
        try {
            taskDAO.delete(selected.getId());
            taskManager.deleteTask(selected.getId());
            tableData.remove(selected);
            setStatus("Deleted task: " + selected.getTitle());
            AppLogger.log("Task deleted id=" + selected.getId());
        } catch (SQLException e) {
            AppLogger.error("Delete failed", e);
            showError("Could not delete task.");
        }
    }

    @FXML
    private void handleExportText() {
        try {
            FileManager.exportText(taskManager.getAllTasks());
            setStatus("Exported to tasks_export.txt");
        } catch (Exception e) {
            AppLogger.error("Export failed", e);
            showError("Export failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleBackup() {
        try {
            FileManager.backupBinary(taskManager.getAllTasks());
            setStatus("Backup saved to tasks_backup.ser");
        } catch (Exception e) {
            AppLogger.error("Backup failed", e);
            showError("Backup failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleGetCount() {
        new Thread(() -> {
            String result = TaskClient.getTaskCount();
            Platform.runLater(() -> setStatus("Server says: " + result));
        }).start();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void refreshTable() throws SQLException {
        List<Task> tasks = taskDAO.selectAll();
        taskManager.setTasks(tasks);
        tableData.setAll(tasks);
    }

    private void clearForm() {
        titleField.clear();
        descField.clear();
        dueDateField.clear();
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    private void showError(String msg) {
        statusLabel.setText("⚠ " + msg);
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }
}
