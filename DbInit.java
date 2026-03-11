import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;

public class DbInit {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/";
        String user = "root";
        String password = "password"; // From DBUtil.java
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);
            Statement stmt = conn.createStatement();
            
            String schema = new String(Files.readAllBytes(Paths.get("schema.sql")));
            for (String sql : schema.split(";")) {
                if (!sql.trim().isEmpty()) {
                    try {
                        stmt.execute(sql);
                        System.out.println("Executed: " + sql.substring(0, Math.min(50, sql.length())) + "...");
                    } catch (Exception e) {
                        System.err.println("Error executing: " + sql.substring(0, Math.min(50, sql.length())) + " - " + e.getMessage());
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
