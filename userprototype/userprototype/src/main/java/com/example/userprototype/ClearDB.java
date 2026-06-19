package com.example.userprototype;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class ClearDB {
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:app.db");
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM transactions");
            System.out.println("Transactions cleared!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
