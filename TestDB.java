import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestDB {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:mysql://localhost:3306/chatapp_db?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
        String user = "root";
        String[] passwords = {"", "password", "root"};

        for (String pwd : passwords) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection conn = DriverManager.getConnection(url, user, pwd);
                System.out.println("SUCCESS with password: '" + pwd + "'");
                conn.close();
                return;
            } catch (SQLException e) {
                System.out.println("FAILED with password: '" + pwd + "' - " + e.getMessage());
            }
        }
    }
}
