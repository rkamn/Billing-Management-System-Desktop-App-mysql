package in.lightbits.billingmanagementsystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

final class DatabaseConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/billing_system";

    private DatabaseConnection() {
    }

    static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("BILLING_DB_URL", DEFAULT_URL);
        String username = System.getenv("BILLING_DB_USER");
        String password = System.getenv("BILLING_DB_PASSWORD");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new SQLException("Set BILLING_DB_USER and BILLING_DB_PASSWORD before starting the application.");
        }
        return DriverManager.getConnection(url, username, password);
    }
}
