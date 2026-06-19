package com.example.prototype;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.util.Duration;

public class HelloApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("EcoBottle — Portal");
        primaryStage.setResizable(false);

        LoadingScreen loadingScreen = new LoadingScreen();
        loadingScreen.start(primaryStage);

        Timeline transitionToWelcome = new Timeline(new KeyFrame(Duration.seconds(3), event -> {
            loadingScreen.stopAnimation();
            WelcomeScreen welcomeScreen = new WelcomeScreen(primaryStage);
            welcomeScreen.show();
        }));
        transitionToWelcome.play();

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}