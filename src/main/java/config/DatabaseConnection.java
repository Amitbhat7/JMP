package config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Singleton database connection manager for the Student Management System.
 * Supports configurable connection properties, automatic reconnection,
 * and seamless fallback handling.
 */
public class DatabaseConnection {
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String PROPERTIES_FILE = "database.properties";

    private static String host = "localhost";
    private static int port = 3306;
    private static String dbName = "student_management";
    private static String username = "root";
    private static String password = "root";
    private static boolean useSSL = false;
    private static String serverTimezone = "UTC";
    private static boolean allowPublicKeyRetrieval = true;

    private static Connection connection = null;
    private static String lastErrorMessage = null;

    static {
        loadProperties();
    }

    private DatabaseConnection() {
        // Private constructor to enforce singleton usage
    }

    /**
     * Loads database credentials from external properties file or classpath resource.
     */
    public static void loadProperties() {
        Properties props = new Properties();
        boolean loaded = false;

        // 1. Try reading from working directory file (runtime config)
        File externalFile = new File(PROPERTIES_FILE);
        if (externalFile.exists()) {
            try (FileInputStream fis = new FileInputStream(externalFile)) {
                props.load(fis);
                loaded = true;
            } catch (Exception ignored) {
            }
        }

        // 2. Try reading from classpath if external file not found
        if (!loaded) {
            try (InputStream is = DatabaseConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
                if (is != null) {
                    props.load(is);
                    loaded = true;
                }
            } catch (Exception ignored) {
            }
        }

        // Apply loaded properties or fall back to defaults
        if (loaded) {
            host = props.getProperty("db.host", host);
            try {
                port = Integer.parseInt(props.getProperty("db.port", String.valueOf(port)));
            } catch (NumberFormatException e) {
                port = 3306;
            }
            dbName = props.getProperty("db.name", dbName);
            username = props.getProperty("db.username", username);
            password = props.getProperty("db.password", password);
            useSSL = Boolean.parseBoolean(props.getProperty("db.useSSL", "false"));
            serverTimezone = props.getProperty("db.serverTimezone", "UTC");
            allowPublicKeyRetrieval = Boolean.parseBoolean(props.getProperty("db.allowPublicKeyRetrieval", "true"));
        }
    }

    /**
     * Saves updated credentials to the runtime properties file.
     */
    public static boolean saveProperties(String newHost, int newPort, String newDbName, String newUsername, String newPassword) {
        host = newHost;
        port = newPort;
        dbName = newDbName;
        username = newUsername;
        password = newPassword;

        Properties props = new Properties();
        props.setProperty("db.host", host);
        props.setProperty("db.port", String.valueOf(port));
        props.setProperty("db.name", dbName);
        props.setProperty("db.username", username);
        props.setProperty("db.password", password);
        props.setProperty("db.useSSL", String.valueOf(useSSL));
        props.setProperty("db.serverTimezone", serverTimezone);
        props.setProperty("db.allowPublicKeyRetrieval", String.valueOf(allowPublicKeyRetrieval));

        try (FileOutputStream fos = new FileOutputStream(PROPERTIES_FILE)) {
            props.store(fos, "Student Management System - Runtime DB Config");
            closeConnection();
            return true;
        } catch (Exception e) {
            lastErrorMessage = e.getMessage();
            return false;
        }
    }

    /**
     * Constructs the JDBC URL.
     */
    public static String getJdbcUrl() {
        return String.format(
                "jdbc:mysql://%s:%d/%s?useSSL=%b&serverTimezone=%s&allowPublicKeyRetrieval=%b",
                host, port, dbName, useSSL, serverTimezone, allowPublicKeyRetrieval
        );
    }

    /**
     * Retrieves an active JDBC Connection. Reconnects if necessary.
     */
    public static synchronized Connection getConnection() throws SQLException {
        try {
            if (connection != null && !connection.isClosed() && connection.isValid(2)) {
                return connection;
            }
        } catch (SQLException ignored) {
            // Re-establish connection
        }

        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            lastErrorMessage = "MySQL JDBC Driver not found: " + e.getMessage();
            throw new SQLException(lastErrorMessage, e);
        }

        try {
            connection = DriverManager.getConnection(getJdbcUrl(), username, password);
            lastErrorMessage = null;
            return connection;
        } catch (SQLException e) {
            // Auto-fallback between empty and "root" password if Access Denied (error 1045)
            if (e.getErrorCode() == 1045) {
                String altPass = (password == null || password.isEmpty()) ? "root" : "";
                try {
                    connection = DriverManager.getConnection(getJdbcUrl(), username, altPass);
                    password = altPass;
                    lastErrorMessage = null;
                    return connection;
                } catch (SQLException ignored) {
                }
            }
            lastErrorMessage = e.getMessage();
            throw e;
        }
    }

    /**
     * Tests connection with specific credentials without permanently applying them.
     */
    public static boolean testConnection(String tHost, int tPort, String tDbName, String tUser, String tPass) {
        String testUrl = String.format(
                "jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                tHost, tPort, tDbName
        );
        try {
            Class.forName(DRIVER);
            try (Connection conn = DriverManager.getConnection(testUrl, tUser, tPass)) {
                return conn != null && !conn.isClosed();
            }
        } catch (Exception e) {
            lastErrorMessage = e.getMessage();
            return false;
        }
    }

    /**
     * Quick status check of database connectivity.
     */
    public static boolean isConnected() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed() && conn.isValid(2);
        } catch (Exception e) {
            lastErrorMessage = e.getMessage();
            return false;
        }
    }

    /**
     * Helper to auto-create the database schema and table if MySQL server is reached
     * but database or table does not exist.
     */
    public static boolean initializeSchemaIfMissing() {
        String serverUrl = String.format(
                "jdbc:mysql://%s:%d/?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                host, port
        );
        try {
            Class.forName(DRIVER);
            try (Connection conn = DriverManager.getConnection(serverUrl, username, password);
                 Statement stmt = conn.createStatement()) {

                // Create database
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
                stmt.executeUpdate("USE " + dbName);

                // Create table
                String createTableSql = "CREATE TABLE IF NOT EXISTS students (" +
                        "student_id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "full_name VARCHAR(100) NOT NULL, " +
                        "usn VARCHAR(20) NOT NULL UNIQUE, " +
                        "gender ENUM('Male', 'Female', 'Other') NOT NULL, " +
                        "dob DATE NOT NULL, " +
                        "email VARCHAR(100) NOT NULL UNIQUE, " +
                        "phone VARCHAR(15) NOT NULL, " +
                        "department VARCHAR(60) NOT NULL, " +
                        "semester INT NOT NULL CHECK (semester >= 1 AND semester <= 8), " +
                        "address TEXT, " +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                        "INDEX idx_students_usn (usn), " +
                        "INDEX idx_students_name (full_name), " +
                        "INDEX idx_students_dept (department), " +
                        "INDEX idx_students_sem (semester)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;";
                stmt.executeUpdate(createTableSql);

                // Auto-seed sample records if table is empty
                try (java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students")) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        String sampleDataSql = "INSERT INTO students (full_name, usn, gender, dob, email, phone, department, semester, address) VALUES " +
                                "('Aarav Sharma', '1MS22CS001', 'Male', '2004-05-14', 'aarav.sharma@college.edu', '9845123456', 'Computer Science & Engineering', 5, '#102, 4th Cross, Malleshwaram, Bengaluru, Karnataka'), " +
                                "('Anya Iyer', '1MS22CS014', 'Female', '2004-09-22', 'ananya.iyer@college.edu', '9876543210', 'Computer Science & Engineering', 5, 'Flat 3B, Sunshine Apts, Indiranagar, Bengaluru, Karnataka'), " +
                                "('Rohan Verma', '1MS22IS035', 'Male', '2003-12-08', 'rohan.verma@college.edu', '9811223344', 'Information Science & Engineering', 5, '#45, Rajajinagar 2nd Block, Bengaluru, Karnataka'), " +
                                "('Priya Kulkarni', '1MS23AI007', 'Female', '2005-03-19', 'priya.kulkarni@college.edu', '9741556677', 'Artificial Intelligence & Machine Learning', 3, '#78, Green Glen Layout, Bellandur, Bengaluru, Karnataka'), " +
                                "('Aditya Patel', '1MS21EC042', 'Male', '2003-07-11', 'aditya.patel@college.edu', '9900112233', 'Electronics & Communication', 7, 'Plot 12, Sector 4, HSR Layout, Bengaluru, Karnataka'), " +
                                "('Sneha Rao', '1MS21EC088', 'Female', '2003-11-25', 'sneha.rao@college.edu', '9880224466', 'Electronics & Communication', 7, '#512, 8th Main, Koramangala, Bengaluru, Karnataka'), " +
                                "('Karthik Nair', '1MS22ME019', 'Male', '2004-01-30', 'karthik.nair@college.edu', '9611335577', 'Mechanical Engineering', 5, '#20, 1st Stage, BTM Layout, Bengaluru, Karnataka'), " +
                                "('Meera Deshmukh', '1MS23DS012', 'Female', '2005-08-16', 'meera.deshmukh@college.edu', '9535446688', 'Data Science', 3, 'Villa 4, Palm Meadows, Whitefield, Bengaluru, Karnataka'), " +
                                "('Vikram Singh', '1MS24CV005', 'Male', '2006-02-10', 'vikram.singh@college.edu', '9448113355', 'Civil Engineering', 1, '#89, Vijayanagar Club Road, Bengaluru, Karnataka'), " +
                                "('Tanvi Hegde', '1MS23IS049', 'Female', '2005-06-28', 'tanvi.hegde@college.edu', '9739002244', 'Information Science & Engineering', 3, '#33, 14th Cross, Jayanagar 4th Block, Bengaluru, Karnataka'), " +
                                "('Darshan Gowda', '1MS22ME054', 'Male', '2004-04-03', 'darshan.gowda@college.edu', '9844778899', 'Mechanical Engineering', 5, '#15, Nagarbhavi 2nd Stage, Bengaluru, Karnataka'), " +
                                "('Pooja Reddy', '1MS24CS021', 'Female', '2006-10-05', 'pooja.reddy@college.edu', '9980665544', 'Computer Science & Engineering', 1, '#67, Electronic City Phase 1, Bengaluru, Karnataka');";
                        stmt.executeUpdate(sampleDataSql);
                    }
                } catch (Exception ignored) {
                }

                return true;
            }
        } catch (Exception e) {
            lastErrorMessage = e.getMessage();
            return false;
        }
    }

    /**
     * Closes the active connection cleanly.
     */
    public static synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ignored) {
            } finally {
                connection = null;
            }
        }
    }

    public static String getLastError() {
        return lastErrorMessage;
    }

    public static String getHost() { return host; }
    public static int getPort() { return port; }
    public static String getDbName() { return dbName; }
    public static String getUsername() { return username; }
    public static String getPassword() { return password; }
}
