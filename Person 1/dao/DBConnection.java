package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centralised JDBC connection factory.
 *
 * *** UPDATE THE THREE CONSTANTS BELOW TO MATCH YOUR POSTGRESQL SETUP ***
 */
public class DBConnection {

    private static final String URL = "jdbc:postgresql://localhost:5432/cleaning_inventory";
    private static final String USER = "postgres";
    private static final String PASSWORD = "@6PLK.08.work6@";

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver not found on classpath. "
                    + "Make sure lib/postgresql-42.7.3.jar is added to the project.");
        }
    }

    private DBConnection() { }

    /**
     * Returns a brand-new connection every call. Short-lived connections
     * (opened in a try-with-resources block by each DAO method) are simpler
     * and safer for a desktop app than sharing one long-lived connection.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
