package dreamhex;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
        "jdbc:sqlserver://AICHA\\SQLEXPRESS;" +
        "databaseName=DreamHexDB;" +
        "encrypt=true;" +
        "trustServerCertificate=true;";

    private static final String USER = "dreamhex_user";
    private static final String PASSWORD = "DreamHex123";
        
    public static Connection getConnection() {

        try {

            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

            Connection conn =
                DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("Connected to DreamHexDB!");

            return conn;

        } catch (ClassNotFoundException e) {

            System.out.println("Driver not found!");
            e.printStackTrace();

        } catch (SQLException e) {

            System.out.println("Connection failed!");
            e.printStackTrace();

        }

        return null;
    }
}