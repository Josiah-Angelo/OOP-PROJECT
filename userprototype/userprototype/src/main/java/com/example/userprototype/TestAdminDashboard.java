package com.example.userprototype;
import com.example.userprototype.views.AdminDashboard;
import javafx.application.Application;
import javafx.stage.Stage;

public class TestAdminDashboard extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            new AdminDashboard(primaryStage).show();
            System.out.println("AdminDashboard initialized successfully.");
            System.exit(0);
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
    public static void main(String[] args) {
        launch(args);
    }
}
