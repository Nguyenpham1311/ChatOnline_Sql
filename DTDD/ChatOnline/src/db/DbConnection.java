package db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DbConnection {
    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=ChatOnlineDB;encrypt=true;trustServerCertificate=true";
    private static final String USER = "chatuser";
    private static final String PASS = "123456";

    private DbConnection() {}

    public static Connection getConnection() throws Exception {
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
