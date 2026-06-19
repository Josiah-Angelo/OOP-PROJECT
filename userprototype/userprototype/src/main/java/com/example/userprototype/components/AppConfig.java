package com.example.userprototype.components;

import java.util.prefs.Preferences;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.Group;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Region;
import javafx.scene.transform.Scale;

public class AppConfig {
    private static final Preferences prefs = Preferences.userNodeForPackage(AppConfig.class);
    
    public static boolean isMaximized() {
        return prefs.getBoolean("isMaximized", true);
    }
    
    public static void setMaximized(boolean maximized) {
        prefs.putBoolean("isMaximized", maximized);
    }
    
    public static void applyWindowSettings(Stage stage) {
        stage.setResizable(true);
        stage.setMinWidth(1000);
        stage.setMinHeight(700);
        
        // Set window icon
        if (stage.getIcons().isEmpty()) {
            stage.getIcons().add(new javafx.scene.image.Image(AppConfig.class.getResourceAsStream("/com/example/userprototype/icons/APP LOGO (1).png")));
        }
        
        stage.maximizedProperty().addListener((obs, oldVal, newVal) -> {
            setMaximized(newVal);
        });
        
        stage.setMaximized(isMaximized());
    }
}

