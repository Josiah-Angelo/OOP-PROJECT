package com.example.userprototype.components;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;

public class AlertPopup {

    public static void showSuccess(Stage owner, String message) {
        show(owner, "Success", message, "#60915c", "✓");
    }

    public static void showError(Stage owner, String message) {
        show(owner, "Error", message, "#d9534f", "!");
    }

    public static void showWarning(Stage owner, String message) {
        show(owner, "Notice", message, "#f0ad4e", "!");
    }

    private static void show(Stage owner, String titleText, String message, String colorHex, String iconChar) {
        Platform.runLater(() -> {
            Popup popup = new Popup();
            
            HBox alertBox = new HBox(15);
            alertBox.setAlignment(Pos.CENTER_LEFT);
            alertBox.setPadding(new Insets(15, 25, 15, 20));
            
            String bgColor = "#FDFDFD";
            String borderColor = colorHex;
            if (colorHex.equals("#60915c")) {
                bgColor = "#f7faf3";
                borderColor = "#9ebf63";
            } else if (colorHex.equals("#d9534f")) {
                bgColor = "#fcf2f2";
                borderColor = "#B05050";
            } else if (colorHex.equals("#f0ad4e")) {
                bgColor = "#fdf8f4";
                borderColor = "#E67E22";
            }

            alertBox.setStyle("-fx-background-color: " + bgColor + "; -fx-background-radius: 12; -fx-border-color: " + borderColor + "; -fx-border-radius: 12; -fx-border-width: 1.5; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 15, 0, 0, 5);");

            StackPane iconPane = new StackPane();
            Circle circle = new Circle(16);
            circle.setFill(Color.web(colorHex));
            Label iconLbl = new Label(iconChar);
            iconLbl.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-family: 'Poppins'; -fx-font-size: 16px;");
            iconPane.getChildren().addAll(circle, iconLbl);

            VBox textBox = new VBox(2);
            Label titleLbl = new Label(titleText);
            titleLbl.setStyle("-fx-text-fill: " + borderColor + "; -fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-font-weight: bold;");

            Label msgLbl = new Label(message);
            msgLbl.setStyle("-fx-text-fill: #363636; -fx-font-family: 'Poppins'; -fx-font-size: 13px;");
            msgLbl.setWrapText(true);
            msgLbl.setPrefWidth(400);
            msgLbl.setMaxWidth(400);
            msgLbl.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
            
            textBox.getChildren().addAll(titleLbl, msgLbl);

            alertBox.getChildren().addAll(iconPane, textBox);

            popup.getContent().add(alertBox);
            popup.setAutoHide(true);

            // Calculate width and center it at the bottom
            double width = message.length() * 7 + 100;
            if (width > 500) width = 500;
            double x = owner.getX() + (owner.getWidth() - width) / 2;
            double y = owner.getY() + owner.getHeight() - 150; // Increased Y offset to give room for multiline
            
            popup.show(owner, x, y);

            TranslateTransition tt = new TranslateTransition(Duration.millis(350), alertBox);
            tt.setFromY(50);
            tt.setToY(0);
            
            FadeTransition ft = new FadeTransition(Duration.millis(350), alertBox);
            ft.setFromValue(0);
            ft.setToValue(1);

            tt.play();
            ft.play();

            long sleepTime = Math.max(3500, message.length() * 50L);

            new Thread(() -> {
                try { Thread.sleep(sleepTime); } catch (InterruptedException e) {}
                Platform.runLater(() -> {
                    FadeTransition fadeOut = new FadeTransition(Duration.millis(300), alertBox);
                    fadeOut.setFromValue(1);
                    fadeOut.setToValue(0);
                    
                    TranslateTransition fadeOutT = new TranslateTransition(Duration.millis(300), alertBox);
                    fadeOutT.setFromY(0);
                    fadeOutT.setToY(20);

                    fadeOut.setOnFinished(e -> popup.hide());
                    fadeOut.play();
                    fadeOutT.play();
                });
            }).start();
        });
    }
}
