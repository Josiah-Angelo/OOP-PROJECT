import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CheckAdminAppDB {
    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:sqlite:f:/OOP PROJECT/userprototype/userprototype/app.db");
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM admins");
            ResultSet rs = stmt.executeQuery();
            while(rs.next()) {
                System.out.println("ID: " + rs.getString("id") + ", PWD: " + rs.getString("password"));
            }
            conn.close();
        } catch(Exception e) { e.printStackTrace(); }
    }
}
