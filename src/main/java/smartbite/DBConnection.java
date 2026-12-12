package smartbite;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

// SINGLETON DESIGN PATTERN
public class DBConnection {

    private static Connection connection;

    // Load .env file
    private static final Properties env = new Properties();

    static {
        try (FileInputStream fis = new FileInputStream(".env")) {
            env.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Could not load .env file", e);
        }
    }

    // MySQL setup
    private static final String URL =
            "jdbc:mysql://localhost:3306/smartbite";

    private static final String USER =
            env.getProperty("DB_USER");

    private static final String PASSWORD =
            env.getProperty("DB_PASSWORD");

    // Private constructor
    private DBConnection() {
    }

    // Get database connection
    public static Connection getConnection() throws SQLException {

        if (connection == null || connection.isClosed()) {

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");

                connection = DriverManager.getConnection(
                        URL,
                        USER,
                        PASSWORD
                );

            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found", e);
            }
        }

        return connection;
    }
}