package connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Database connection parameters
    private static final String URL = "jdbc:postgresql://<ENTER-HOST>:<ENTER-PORT>/<ENTER-DATABASE-NAME>";
    private static final String USER = "<ENTER-USERNAME>";
    private static final String PASSWORD = "<ENTER-PASSWORD>";

    public Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC Driver not found", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
