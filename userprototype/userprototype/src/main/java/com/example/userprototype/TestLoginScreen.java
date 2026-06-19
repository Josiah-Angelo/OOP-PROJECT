package com.example.userprototype;
import com.example.userprototype.views.LoginScreen;
import javafx.application.Application;
import javafx.stage.Stage;

public class TestLoginScreen extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            new LoginScreen().start(primaryStage);
            System.out.println("LoginScreen initialized successfully.");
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
