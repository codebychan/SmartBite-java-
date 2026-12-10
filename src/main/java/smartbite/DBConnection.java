package smartbite;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// SINGLETON DESIGN PATTERN (from syllabus - Module 3)
public class DBConnection {
    private static Connection connection;

    // Update these to match your MySQL setup
    private static final String URL = "jdbc:mysql://localhost:3306/smartbite";
    private static final String USER = "root";
    private static final String PASSWORD = "Chandana@2006";

    private DBConnection() { } // private constructor -> no external instantiation

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found", e);
            }
        }
        return connection;
    }
}
