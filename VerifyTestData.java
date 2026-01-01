import java.sql.*;

public class VerifyTestData {
    public static void main(String[] args) {
        try {
            // Connect to MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/erp_system",
                "root",
                "francisngunjiri"
            );
            System.out.println("✓ Connected to MySQL database: erp_system");
            
            // Check each table
            String[] tables = {"customers", "products", "suppliers", "employees", "invoices", "ledger_entries", "attendance"};
            
            for (String table : tables) {
                try {
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM " + table);
                    if (rs.next()) {
                        int count = rs.getInt("count");
                        System.out.println("✓ " + table + ": " + count + " records");
                    }
                } catch (SQLException e) {
                    System.out.println("✗ " + table + ": " + e.getMessage());
                }
            }
            
            conn.close();
            System.out.println("\n✓ Test data verification complete!");
            
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
