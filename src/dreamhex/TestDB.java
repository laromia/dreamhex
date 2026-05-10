package dreamhex;

import java.sql.Connection;

public class TestDB {

public static void main(String[] args) {
    System.out.println("DREAMHEX_DB_URL=" + System.getenv("DREAMHEX_DB_URL"));
    System.out.println("DREAMHEX_DB_HOST=" + System.getenv("DREAMHEX_DB_HOST"));
    System.out.println("DREAMHEX_DB_INSTANCE=" + System.getenv("DREAMHEX_DB_INSTANCE"));
    System.out.println("DREAMHEX_DB_PORT=" + System.getenv("DREAMHEX_DB_PORT"));
    System.out.println("DREAMHEX_DB_NAME=" + System.getenv("DREAMHEX_DB_NAME"));
    System.out.println("DREAMHEX_DB_INTEGRATED=" + System.getenv("DREAMHEX_DB_INTEGRATED"));
    
    Connection conn = DatabaseConnection.getConnection();

    if (conn != null) {
        System.out.println("SUCCESS: DB connected");
    } else {
        System.out.println("FAILED: DB not connected");
    }
}

}
