package com.example.userprototype.components;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.InputStream;

public class NotificationToast {

    public enum Type {
        TOP_LEFT, BOTTOM_RIGHT
    }

    private static int activeTopLeft = 0;
    private static int activeBottomRight = 0;

    public static void show(Pane parent, Type type, String title, String message, String customIconName) {
        
        StackPane container = new StackPane();
        container.setPickOnBounds(false);
        container.setMaxWidth(Region.USE_PREF_SIZE);
        container.setMaxHeight(Region.USE_PREF_SIZE);
        
        // Always build natively to ensure a compact, responsive pill shape
        HBox toast = new HBox(15);
        toast.setMaxWidth(Region.USE_PREF_SIZE);
        toast.setMaxHeight(Region.USE_PREF_SIZE);
        
        VBox textBx = new VBox(2);
        textBx.setAlignment(Pos.CENTER_LEFT);
        
        Label tLbl = new Label(title);
        tLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: 900; -fx-font-size: 16px; -fx-text-fill: #60905c;");
        
        Label mLbl = new Label(message);
        mLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #363636;");
        mLbl.setWrapText(true);
        mLbl.setMaxWidth(240); // Ensures it stays a compact pill and never spans the screen
        
        textBx.getChildren().addAll(tLbl, mLbl);
        
        if (type == Type.TOP_LEFT) {
            // Girl avatar crop (left edge of the pill)
            Node avatar = getCroppedImage("GirlNotifsSheet.jpg", 52, 142, 110, 110, 50);
            toast.setStyle("-fx-background-color: #f6f6f4; -fx-background-radius: 40px; -fx-padding: 8 20 8 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 4);");
            toast.setAlignment(Pos.CENTER_LEFT);
            toast.getChildren().addAll(avatar, textBx);
        } else {
            // Boy avatar crop (right edge of the pill)
            Node avatar = getCroppedImage("BoyNotifsSheet.jpg", 127 + 823 - 179, 112, 179, 179, 60);
            toast.setStyle("-fx-background-color: #f1f3f0; -fx-background-radius: 40px; -fx-padding: 8 8 8 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 4);");
            toast.setAlignment(Pos.CENTER_RIGHT);
            toast.getChildren().addAll(textBx, avatar);
        }
        
        final int finalActiveTopLeft = activeTopLeft;
        final int finalActiveBottomRight = activeBottomRight;
        
        if (type == Type.TOP_LEFT) {
            activeTopLeft++;
            StackPane.setAlignment(container, Pos.TOP_LEFT);
            StackPane.setMargin(container, new Insets(30 + (finalActiveTopLeft * 80), 0, 0, 30));
            container.setTranslateX(-20);
        } else {
            activeBottomRight++;
            StackPane.setAlignment(container, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(container, new Insets(0, 30, 30 + (finalActiveBottomRight * 80), 0));
            container.setTranslateX(20);
        }
        
        container.getChildren().add(toast);
        container.setOpacity(0);
        container.setViewOrder(-100); // Always on top layer
        
        parent.getChildren().add(container);
        
        Timeline fadeIn = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(container.opacityProperty(), 0), new KeyValue(container.translateXProperty(), type == Type.TOP_LEFT ? -20 : 20)),
            new KeyFrame(Duration.millis(300), new KeyValue(container.opacityProperty(), 1), new KeyValue(container.translateXProperty(), 0))
        );
        
        Timeline fadeOut = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(container.opacityProperty(), 1), new KeyValue(container.translateXProperty(), 0)),
            new KeyFrame(Duration.millis(300), new KeyValue(container.opacityProperty(), 0), new KeyValue(container.translateXProperty(), type == Type.TOP_LEFT ? -20 : 20))
        );
        
        fadeOut.setOnFinished(e -> {
            parent.getChildren().remove(container);
            if (type == Type.TOP_LEFT) activeTopLeft--;
            else activeBottomRight--;
            
            if (activeTopLeft < 0) activeTopLeft = 0;
            if (activeBottomRight < 0) activeBottomRight = 0;
        });
        
        fadeIn.play();
        
        new Thread(() -> {
            try {
                Thread.sleep(4000);
                Platform.runLater(fadeOut::play);
            } catch (Exception e) {}
        }).start();
    }

    private static Node getCroppedImage(String n, double x, double y, double w, double h, double targetWidth) {
        try {
            InputStream stream = NotificationToast.class.getResourceAsStream("/com/example/userprototype/icons/" + n);
            if (stream == null) throw new IllegalArgumentException();
            Image img = new Image(stream);
            ImageView iv = new ImageView(img);
            iv.setViewport(new Rectangle2D(x, y, w, h));
            iv.setFitWidth(targetWidth);
            iv.setPreserveRatio(true);
            return iv;
        } catch (Exception e) {
            StackPane placeholder = new StackPane();
            placeholder.setStyle("-fx-background-color: #60905c; -fx-background-radius: 50%;");
            placeholder.setPrefSize(40, 40);
            return placeholder;
        }
    }
}
