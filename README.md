# Personal Task Manager – VS Code Setup Guide

## Requirements

| Tool | Download |
|------|----------|
| JDK 17+ | https://adoptium.net |
| JavaFX SDK 17+ | https://gluonhq.com/products/javafx/ |
| Apache Derby 10.16+ | https://db.apache.org/derby/derby_downloads.html |
| VS Code | https://code.visualstudio.com |
| Extension Pack for Java | VS Code Marketplace |

---

## Project Structure

```
TaskManager/
├── src/main/java/taskmanager/
│   ├── model/        Task.java, TaskManager.java
│   ├── db/           DBConnection.java, TaskDAO.java
│   ├── file/         FileManager.java
│   ├── thread/       AutoSaveThread.java
│   ├── network/      TaskServer.java, TaskClient.java
│   ├── util/         AppLogger.java
│   └── ui/           MainApp.java, MainController.java
├── src/main/resources/taskmanager/
│   └── main.fxml
├── lib/              ← place JAR files here
└── .vscode/
    ├── launch.json
    └── settings.json
```

---

## Step-by-Step Setup

### 1. Place JAR files in `lib/`

Copy these JARs into the `lib/` folder:

- From JavaFX SDK `lib/`:
  - `javafx.controls.jar`
  - `javafx.fxml.jar`
  - `javafx.base.jar`
  - `javafx.graphics.jar`

- From Apache Derby `lib/`:
  - `derby.jar`
  - `derbytools.jar`

### 2. Set JavaFX path environment variable

**Windows (PowerShell):**
```powershell
$env:PATH_TO_FX = "C:\path\to\javafx-sdk\lib"
```

**macOS / Linux:**
```bash
export PATH_TO_FX=/path/to/javafx-sdk/lib
```

Or permanently add it to your system environment variables.

### 3. Open the project in VS Code

```bash
code TaskManager
```

### 4. Let Java Extension scan the project

VS Code will detect `src/main/java` as source root and `lib/*.jar` as libraries automatically (configured in `.vscode/settings.json`).

### 5. Run the application

- Open the **Run and Debug** panel (`Ctrl+Shift+D`)
- Select **Launch Task Manager**
- Click ▶ or press `F5`

The Derby database (`TaskManagerDB/`) is created automatically in the working directory on first run.

---

## Features

| Feature | Location |
|---------|----------|
| Add / view / delete tasks | GUI form (right panel) |
| Mark as complete | "Mark Complete" button |
| Derby persistence | `TaskDAO.java` |
| Text export | `tasks_export.txt` |
| Binary backup | `tasks_backup.ser` (also runs every 30 s) |
| Background thread | `AutoSaveThread.java` |
| Socket server/client | `TaskServer.java` / `TaskClient.java` |
| Logging | `app.log` |

---

## Common Issues

| Problem | Fix |
|---------|-----|
| `Module not found: javafx.controls` | Check `PATH_TO_FX` points to the JavaFX `lib/` folder |
| `ClassNotFoundException: org.apache.derby...` | Ensure `derby.jar` is in `lib/` |
| Port 9090 already in use | Change `TaskServer.PORT` to another value |
| Database locked | Close any other running instance of the app |
