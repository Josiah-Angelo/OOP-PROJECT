package com.example.userprototype;
import com.example.userprototype.db.DataStore;
public class TestAdminLogin {
    public static void main(String[] args) {
        try {
            boolean success = DataStore.checkAdminLogin("0502405", "thisisadmin_123");
            System.out.println("Admin login success: " + success);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
