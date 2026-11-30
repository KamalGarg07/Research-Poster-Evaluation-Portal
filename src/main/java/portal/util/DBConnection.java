package portal.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;








public final class DBConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/research_poster_portal?useSSL=false&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";

    private DBConnection() {

    }

    public static Connection getConnection() throws SQLException {
        String url = setting("portal.db.url", "PORTAL_DB_URL", DEFAULT_URL);
        String user = setting("portal.db.user", "PORTAL_DB_USER", DEFAULT_USER);
        String password = setting("portal.db.password", "PORTAL_DB_PASSWORD", "");

        if (password.isEmpty()) {
            System.err.println("Notice: PORTAL_DB_PASSWORD is empty. Set it if your MySQL account requires a password.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String property, String environment, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.trim().isEmpty()) {
            value = System.getenv(environment);
        }
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }
}
