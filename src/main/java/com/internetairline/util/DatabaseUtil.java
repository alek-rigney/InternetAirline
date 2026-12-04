package com.internetairline.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseUtil {
    private static final Logger LOGGER = Logger.getLogger(DatabaseUtil.class.getName());

    // Uses mysql url if mysql is installed, and h2 runs in java if mysql isnt
    // installed
    private static final String DEFAULT_MYSQL_URL = "jdbc:mysql://localhost:3306/internet_airline?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&connectTimeout=1500&socketTimeout=1500";
    private static final String DEFAULT_H2_URL = "jdbc:h2:mem:internet_airline;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1";

    private static String activeUrl;
    private static String activeUser;
    private static String activePassword;
    private static boolean isEmbeddedMode = false;
    private static boolean isInitialized = false;

    static {
        determineDatabaseTarget();
    }

    private DatabaseUtil() {
    }

    private static synchronized void determineDatabaseTarget() {
        /* Initialize all variables of target database */
        // start with environment variables
        String configuredUrl = System.getenv("DB_URL");
        String configuredUser = System.getenv("DB_USER");
        String configuredPassword = System.getenv("DB_PASSWORD");
        String mode = System.getenv("DB_MODE");

        // defaults
        if (configuredUser == null) {
            configuredUser = "root";
        }
        if (configuredPassword == null) {
            configuredPassword = "";
        }

        if ("embedded".equalsIgnoreCase(mode)) {
            activateEmbeddedDatabase();
            return;
        }

        // check environment URL exists, if not use default
        String targetUrl;
        if (configuredUrl != null && !configuredUrl.trim().isEmpty())
            targetUrl = configuredUrl;
        else
            targetUrl = DEFAULT_MYSQL_URL;

        // try to connect to database
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            DriverManager.setLoginTimeout(3);
            try (Connection testConn = DriverManager.getConnection(targetUrl, configuredUser, configuredPassword)) {
                activeUrl = targetUrl;
                activeUser = configuredUser;
                activePassword = configuredPassword;
                isEmbeddedMode = false;
                LOGGER.info("Successfully connected to MySQL Database: " + targetUrl);
                ensureSchemaInitialized(testConn);
                return;
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING,
                    "Could not connect to MySQL at {0} ({1}). Activating embedded database fallback",
                    new Object[] { targetUrl, e.getMessage() });
            activateEmbeddedDatabase();
        }
    }

    private static void activateEmbeddedDatabase() {
        /* initialize embedded h2 databse */
        try {
            Class.forName("org.h2.Driver");
            activeUrl = DEFAULT_H2_URL;
            activeUser = "sa";
            activePassword = "";
            isEmbeddedMode = true;
            LOGGER.info("Active database mode: Embedded H2 database (" + activeUrl + ")");

            try (Connection conn = DriverManager.getConnection(activeUrl, activeUser, activePassword)) {
                // make sure connection is valid
                ensureSchemaInitialized(conn);
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize embedded database", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        /* parameter free method to get connection from dao's */
        if (activeUrl == null)
            determineDatabaseTarget();
        if (isEmbeddedMode) {
            try {
                Class.forName("org.h2.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("H2 driver not found");
            }
        } else {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL Connector/J driver not found", e);
            }
        }

        Connection conn = DriverManager.getConnection(activeUrl, activeUser, activePassword);
        if (!isInitialized) {
            ensureSchemaInitialized(conn);
        }
        return conn;
    }

    public static boolean isEmbedded() {
        return isEmbeddedMode;
    }

    public static boolean hasReservationTriggers(Connection conn) {
        /*
         * make sure reservation triggers are there, shold be fine if using given schema
         */
        if (isEmbeddedMode) {
            return false;
        }
        try {
            String checkSql = "SELECT COUNT(*) FROM information_schema.TRIGGERS " +
                    "WHERE TRIGGER_SCHEMA = DATABASE() AND TRIGGER_NAME = 'reservation_davail'";
            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(checkSql)) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public static synchronized void ensureSchemaInitialized(Connection conn) {
        /* Check if city table exists as CITY or City, and ensure non-empty */
        if (isInitialized) {
            return;
        }

        try {
            DatabaseMetaData meta = conn.getMetaData();
            boolean cityTableExists = false;
            try (ResultSet tables = meta.getTables(null, null, "CITY", null)) {
                if (tables.next()) {
                    cityTableExists = true;
                }
            }
            if (!cityTableExists) {
                try (ResultSet tables = meta.getTables(null, null, "City", null)) {
                    if (tables.next()) {
                        cityTableExists = true;
                    }
                }
            }

            if (!cityTableExists) {
                LOGGER.info("Database tables not found. Executing schema.sql and seed.sql...");
                executeSqlScript(conn, "/db/schema.sql");
                executeSqlScript(conn, "/db/seed.sql");
                LOGGER.info("Database schema and seed data loaded successfully.");
            }
            isInitialized = true;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error checking/initializing databse schema", e);
        }
    }

    public static void executeSqlScript(Connection conn, String resourcePath) {
        /* Execute Sql script, line-by-line, ignoring comments */
        InputStream in = DatabaseUtil.class.getResourceAsStream(resourcePath);
        if (in == null) {
            LOGGER.warning("Could not find script at " + resourcePath);
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                Statement stmt = conn.createStatement()) {

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("--") || trimmed.startsWith("//") || trimmed.isEmpty()) {
                    continue;
                }
                sb.append(line).append("\n");
                if (trimmed.endsWith(";")) {
                    String sql = sb.toString().trim();
                    if (sql.endsWith(";")) {
                        sql = sql.substring(0, sql.length() - 1).trim();
                    }
                    if (!sql.isEmpty() && !sql.toUpperCase().startsWith("DELIMITER")) {
                        try {
                            stmt.execute(sql);
                        } catch (SQLException e) {
                            LOGGER.log(Level.FINE, "Script ececution note: " + e.getMessage() + " for: " + sql);
                        }
                    }
                    sb.setLength(0);
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to run script " + resourcePath, e);
        }
    }
}
