package com.example.userprototype;

import javafx.application.Application;
import javafx.stage.Stage;

public class TestWelcome extends Application {
    @Override
    public void start(Stage stage) {
        com.example.userprototype.db.DataStore.initialize();
        MainController mainController = new MainController(stage);
        try {
            mainController.navigateToWelcomeView();
            System.out.println("SUCCESSFULLY NAVIGATED TO WELCOME VIEW");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
