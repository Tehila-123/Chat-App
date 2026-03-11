import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DbCheck {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/chatapp_db";
        String user = "root";
        String password = "password"; 
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SHOW TABLES");
            System.out.println("Tables in chatapp_db:");
            while (rs.next()) {
                System.out.println("- " + rs.getString(1));
            }
            conn.close();
        } catch (Exception e) {
            System.err.println("DB Connection Failed: " + e.getMessage());
        }
    }
}
