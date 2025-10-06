import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/fms_db";
            String user = "root";
            String password = "Shresth2725";
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Connected to MySQL!");
            return conn;
        } catch (Exception e) {
            System.err.println("❌ DB Connection Error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
