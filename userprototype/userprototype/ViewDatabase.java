import java.sql.*;

public class ViewDatabase {
    public static void main(String[] args) throws Exception {
        Class.forName("org.sqlite.JDBC");
        Connection conn = DriverManager.getConnection("jdbc:sqlite:app.db");
        Statement stmt = conn.createStatement();

        String[] tables = {"students", "admins", "transactions", "rewards", "notifications"};

        for (String table : tables) {
            System.out.println("\n" + "=".repeat(80));
            System.out.println("  TABLE: " + table.toUpperCase());
            System.out.println("=".repeat(80));

            try {
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table);
                rs.next();
                int count = rs.getInt(1);
                System.out.println("  Total rows: " + count);
                System.out.println("-".repeat(80));

                rs = stmt.executeQuery("SELECT * FROM " + table);
                ResultSetMetaData meta = rs.getMetaData();
                int cols = meta.getColumnCount();

                // Print column names
                StringBuilder header = new StringBuilder();
                for (int i = 1; i <= cols; i++) {
                    if (i > 1) header.append(" | ");
                    header.append(meta.getColumnName(i));
                }
                System.out.println(header);
                System.out.println("-".repeat(80));

                // Print rows
                while (rs.next()) {
                    StringBuilder row = new StringBuilder();
                    for (int i = 1; i <= cols; i++) {
                        if (i > 1) row.append(" | ");
                        String val = rs.getString(i);
                        // Truncate long values (like base64 images)
                        if (val != null && val.length() > 60) {
                            val = val.substring(0, 57) + "...";
                        }
                        row.append(val != null ? val : "NULL");
                    }
                    System.out.println(row);
                }
            } catch (Exception e) {
                System.out.println("  Error reading table: " + e.getMessage());
            }
        }

        conn.close();
        System.out.println("\n" + "=".repeat(80));
        System.out.println("  DATABASE DUMP COMPLETE");
        System.out.println("=".repeat(80));
    }
}
