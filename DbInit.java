import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;

public class DbInit {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/postgres";
        String user = "postgres";
        String password = "password"; // Match DBUtil.java
        
        try {
            Class.forName("org.postgresql.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);
            Statement stmt = conn.createStatement();
            
            System.out.println("Creating database chatapp_db if it doesn't exist...");
            try {
                stmt.execute("CREATE DATABASE chatapp_db");
            } catch (Exception e) {
                System.out.println("Database might already exist: " + e.getMessage());
            }
            conn.close();

            // Reconnect to the new database
            url = "jdbc:postgresql://localhost:5432/chatapp_db";
            conn = DriverManager.getConnection(url, user, password);
            stmt = conn.createStatement();

            String schema = new String(Files.readAllBytes(Paths.get("schema.sql")));
            for (String sql : schema.split(";")) {
                if (!sql.trim().isEmpty()) {
                    try {
                        stmt.execute(sql);
                        System.out.println("Executed: " + sql.substring(0, Math.min(50, sql.length())).trim() + "...");
                    } catch (Exception e) {
                        System.err.println("Error executing: " + sql.substring(0, Math.min(50, sql.length())).trim() + " - " + e.getMessage());
                    }
                }
            }
            conn.close();
            System.out.println("Database initialization complete.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
