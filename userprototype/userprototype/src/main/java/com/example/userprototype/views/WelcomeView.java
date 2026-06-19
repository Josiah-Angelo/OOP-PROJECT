package com.example.userprototype.views;

import com.example.userprototype.MainController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

import java.io.InputStream;

public class WelcomeView {

    private MainController mainController;
    private StackPane view;

    public WelcomeView(MainController mainController) {
        this.mainController = mainController;
        buildView();
    }

    public Node getView() {
        return view;
    }

    private void buildView() {
        view = new StackPane();
        view.setStyle("-fx-background-color: transparent;");
        view.setPadding(new Insets(10, 14, 14, 14));

        StackPane innerCard = new StackPane();
        innerCard.setStyle("-fx-background-color: white; -fx-background-radius: 32px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 8);");
        innerCard.setPadding(new Insets(40));
        
        // --- CENTER CONTENT ---
        VBox centerBox = new VBox(15);
        centerBox.setAlignment(Pos.CENTER);
        
        // Title row — uses TextFlow for perfect inline text rendering
        javafx.scene.text.TextFlow titleFlow = new javafx.scene.text.TextFlow();
        titleFlow.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        javafx.scene.text.Text tRecycle  = styledText("RECYCLE ",  "#363636", false, 38);
        javafx.scene.text.Text tPlastic  = styledText("PLASTIC",   "#60905c", true,  38);
        javafx.scene.text.Text tDot1     = styledText(". ",        "#363636", false, 38);
        javafx.scene.text.Text tSprout   = styledText("SPROUT ",   "#363636", false, 38);
        javafx.scene.text.Text tRewards  = styledText("REWARDS.",  "#60905c", true,  38);

        titleFlow.getChildren().addAll(tRecycle, tPlastic, tDot1, tSprout, tRewards);
        
        // Thin gray line
        Region divider = new Region();
        divider.setPrefHeight(1);
        divider.setMaxWidth(620);
        divider.setStyle("-fx-background-color: #c0c0c0;");
        
        // Subtitle
        Label subtitle = new Label("Submit bottles. Earn points. Redeem products.");
        subtitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-style: italic; -fx-font-size: 15px; -fx-text-fill: #5a5a5a;");
        
        centerBox.getChildren().addAll(titleFlow, divider, subtitle);
        
        // --- RIGHT CHEVRON BUTTON ---
        StackPane rightButton = new StackPane();
        rightButton.setAlignment(Pos.BOTTOM_RIGHT);
        rightButton.setPadding(new Insets(0, 40, 40, 0));
        
        // Use the proceed button icon
        Node chevron = getIcon("proceed button.png", 60);
        chevron.setCursor(Cursor.HAND);
        
        chevron.setOnMouseEntered(e -> {
            chevron.setScaleX(1.1);
            chevron.setScaleY(1.1);
        });
        chevron.setOnMouseExited(e -> {
            chevron.setScaleX(1.0);
            chevron.setScaleY(1.0);
        });
        
        chevron.setOnMouseClicked(e -> {
            mainController.navigateWithSplitRevealToInstructions(); // Split reveal to instructions
        });
        
        rightButton.getChildren().add(chevron);
        
        // --- BOTTOM ICON ---
        StackPane bottomBox = new StackPane();
        bottomBox.setAlignment(Pos.BOTTOM_CENTER);
        bottomBox.setPadding(new Insets(0, 0, 40, 0));
        bottomBox.setPickOnBounds(false);
        
        Node bottleIcon = getIcon("bottle_recycle_icon.png", 40);
        bottomBox.getChildren().add(bottleIcon);
        
        rightButton.setPickOnBounds(false);
        centerBox.setPickOnBounds(false);
        
        // --- ANIMATIONS ---
        innerCard.setOpacity(1); // Set to 1 directly to prevent invisible views!
        
        innerCard.getChildren().addAll(centerBox, bottomBox, rightButton);
        view.getChildren().add(innerCard);
    }
    
    private Node getIcon(String n, double s) {
        try {
            InputStream stream = getClass().getResourceAsStream("/com/example/userprototype/icons/" + n);
            if (stream == null) throw new IllegalArgumentException();
            Image img = new Image(stream);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(s);
            iv.setFitHeight(s);
            iv.setPreserveRatio(true);
            return iv;
        } catch (Exception e) {
            StackPane placeholder = new StackPane();
            placeholder.setPrefSize(s, s);
            return placeholder;
        }
    }

    private javafx.scene.text.Text styledText(String text, String color, boolean bold, double size) {
        javafx.scene.text.Text t = new javafx.scene.text.Text(text);
        t.setStyle(
            "-fx-font-family: 'Poppins';" +
            "-fx-font-weight: " + (bold ? "bold" : "normal") + ";" +
            "-fx-font-size: " + (int) size + "px;" +
            "-fx-fill: " + color + ";"
        );
        return t;
    }
}
