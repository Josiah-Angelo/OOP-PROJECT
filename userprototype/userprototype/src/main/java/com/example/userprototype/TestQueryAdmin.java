package com.example.userprototype;
import com.example.userprototype.db.DataStore;
public class TestQueryAdmin {
    public static void main(String[] args) {
        try {
            DataStore.initialize();
            com.example.userprototype.db.DataStore.Admin admin = DataStore.getAdmin("0502405");
            if (admin != null) {
                System.out.println("Admin found! Password: " + admin.password);
            } else {
                System.out.println("Admin NOT found in database.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
