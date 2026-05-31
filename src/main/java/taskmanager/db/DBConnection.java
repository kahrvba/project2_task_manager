package taskmanager.db;

import java.sql.*;

/**
 * Singleton class managing the Apache Derby JDBC connection.
 */
public class DBConnection {

    private static final String DB_URL = "jdbc:derby:TaskManagerDB;create=true";
    private static DBConnection instance;
    private Connection connection;

    private DBConnection() throws SQLException {
        connection = DriverManager.getConnection(DB_URL);
        createTableIfNotExists();
    }

    public static synchronized DBConnection getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void createTableIfNotExists() throws SQLException {
        String sql = "CREATE TABLE tasks ("
                + "id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),"
                + "title VARCHAR(255) NOT NULL,"
                + "description VARCHAR(1000),"
                + "due_date VARCHAR(50),"
                + "completed BOOLEAN DEFAULT FALSE,"
                + "PRIMARY KEY (id)"
                + ")";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            // Table already exists — Derby throws X0Y32
            if (!e.getSQLState().equals("X0Y32")) {
                throw e;
            }
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
            // Shutdown Derby cleanly
            try {
                DriverManager.getConnection("jdbc:derby:;shutdown=true");
            } catch (SQLException se) {
                // Derby always throws on shutdown — that's expected
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
