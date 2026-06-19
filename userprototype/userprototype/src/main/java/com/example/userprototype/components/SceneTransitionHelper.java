package com.example.userprototype.components;

import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class SceneTransitionHelper {

    public static void applySmoothTransition(Stage stage, Pane newRoot) {
        double width = stage.getScene() != null ? stage.getScene().getWidth() : 1280;
        double height = stage.getScene() != null ? stage.getScene().getHeight() : 800;

        Scene scene = new Scene(newRoot, width, height);
        stage.setScene(scene);
        AppConfig.applyWindowSettings(stage);
        stage.show();
    }
}
