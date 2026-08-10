package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection provides the MySQL database connection using JDBC.
 */
public class DBConnection {

    // Database Connection Parameters - Easily configurable
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "bank_management";
    
    // Set your MySQL username and password here
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Dhanu@3010"; // Change to your MySQL password

    // JDBC Driver and Connection URL
    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    /**
     * Obtains a connection to the MySQL database.
     * @return Connection object
     * @throws SQLException if database connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(JDBC_DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Connector/J Driver not found in Classpath! Please add mysql-connector-j-x.x.x.jar to project dependencies.", e);
        }
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
