package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static String lastError = "";

    private static final String URL      = "jdbc:mysql://localhost:3306/thrift_shop_db";
    private static final String USER     = "root";
    private static final String PASSWORD = "PASSWORD";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Remembers the error so the popup can show it, and prints it to the terminal. */
    public static void report(SQLException e) {
        lastError = e.getMessage();
        System.out.println("Error: " + e.getMessage());
    }

    public static boolean testConnection() {
        try (Connection c = getConnection()) {
            return c != null && !c.isClosed();
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.out.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }
}
