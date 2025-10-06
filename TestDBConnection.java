import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestDBConnection {
    public static void main(String[] args) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                Statement stmt = conn.createStatement();
                // Replace with a simple query for your database
                ResultSet rs = stmt.executeQuery("SELECT 1");
                if (rs.next()) {
                    System.out.println("✅ Test query executed, result: " + rs.getInt(1));
                }
                conn.close();
            } catch (Exception e) {
                System.err.println("❌ Query test failed: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.err.println("❌ Could not establish connection.");
        }
    }
}
