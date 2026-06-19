package com.example.userprototype;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        // Load custom fonts
        String[] fonts = {
            "Poppins-Regular.ttf",
            "Poppins-Bold.ttf",
            "Poppins-Black.ttf",
            "MochiyPopOne-Regular.ttf",
            "Mansalva-Regular.ttf"
        };
        for (String font : fonts) {
            javafx.scene.text.Font.loadFont(getClass().getResourceAsStream("/com/example/userprototype/fonts/" + font), 12);
        }

        try {
            javafx.scene.image.Image icon = new javafx.scene.image.Image(getClass().getResourceAsStream("/com/example/userprototype/icons/leaflogo.png"));
            stage.getIcons().add(icon);
        } catch (Exception e) {}

        com.example.userprototype.db.DataStore.initialize();
        MainController mainController = new MainController(stage);
        mainController.navigateToLoadingView();
    }
}
