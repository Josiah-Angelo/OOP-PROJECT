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

import java.io.InputStream;

public class InstructionsView {

    private MainController mainController;
    private StackPane view;

    public InstructionsView(MainController mainController) {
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
        VBox centerContainer = new VBox(60);
        centerContainer.setAlignment(Pos.CENTER);

        VBox titleBox = new VBox(10);
        titleBox.setAlignment(Pos.CENTER);
        Label title = new Label("How Sprout Works");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 42px; -fx-text-fill: #363636;");
        Label subtitle = new Label("Simple steps to earn rewards while helping the environment.");
        subtitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-style: italic; -fx-font-size: 16px; -fx-text-fill: #5a5a5a;");
        titleBox.getChildren().addAll(title, subtitle);

        HBox stepsBox = new HBox(30);
        stepsBox.setAlignment(Pos.CENTER);
        stepsBox.setMaxHeight(Region.USE_PREF_SIZE); // Ensure it doesn't stretch and stays vertically centered

        stepsBox.getChildren().addAll(
            createStep("1", "register_icon.png", "Register", "Create an account\nas a student."),
            createStep("2", "bottle_icon.png", "Submit Bottles", "Count your plastic\nbottles and submit"),
            createStep("3", "badge_icon.png", "Earn Points", "Earn 0.5 points for\nevery bottle."),
            createStep("4", "Greengift.png", "Redeem Rewards", "Use your points to\nredeem rewards."),
            createStep("5", "chart_icon.png", "Track Progress", "Check your progress\nand rank."),
            createStep("6", "leaf_icon.png", "Help Environment", "Together, we build a\ncleaner future.")
        );
        
        centerContainer.getChildren().addAll(titleBox, stepsBox);
        StackPane.setAlignment(centerContainer, Pos.CENTER);

        // --- RIGHT CHEVRON BUTTON ---
        StackPane rightButton = new StackPane();
        rightButton.setAlignment(Pos.BOTTOM_RIGHT);
        rightButton.setPadding(new Insets(0, 40, 40, 0));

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
            mainController.navigateWithSlideLeftToHeroDashboard();
        });

        rightButton.getChildren().add(chevron);
        rightButton.setPickOnBounds(false);

        // --- LEFT BACK BUTTON ---
        StackPane leftButton = new StackPane();
        leftButton.setAlignment(Pos.TOP_LEFT);
        leftButton.setPadding(new Insets(0, 0, 0, 20));

        Node backChevron = getIcon("goback button.png", 60);
        backChevron.setCursor(Cursor.HAND);

        backChevron.setOnMouseEntered(e -> {
            backChevron.setScaleX(1.1);
            backChevron.setScaleY(1.1);
        });
        backChevron.setOnMouseExited(e -> {
            backChevron.setScaleX(1.0);
            backChevron.setScaleY(1.0);
        });

        backChevron.setOnMouseClicked(e -> {
            mainController.navigateWithSlideRightToWelcome();
        });

        leftButton.getChildren().add(backChevron);
        leftButton.setPickOnBounds(false);

        innerCard.getChildren().addAll(centerContainer, rightButton, leftButton);
        view.getChildren().add(innerCard);
    }

    private VBox createStep(String num, String iconName, String title, String desc) {
        VBox box = new VBox(12);
        box.setAlignment(Pos.TOP_CENTER);
        box.setPrefWidth(160);

        StackPane iconContainer = new StackPane();
        iconContainer.setAlignment(Pos.TOP_LEFT);
        
        Node icon = getIcon(iconName, 64);
        if (!iconName.equals("Greengift.png")) {
            icon.setScaleX(2.3);
            icon.setScaleY(2.3);
        } else {
            icon.setScaleX(1.4);
            icon.setScaleY(1.4);
        }
        StackPane.setAlignment(icon, Pos.CENTER);
        
        StackPane numBadge = new StackPane();
        numBadge.setStyle("-fx-background-color: #363636; -fx-background-radius: 50%;");
        numBadge.setPrefSize(24, 24);
        numBadge.setMaxSize(24, 24);
        Label nLbl = new Label(num);
        nLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: white;");
        numBadge.getChildren().add(nLbl);
        StackPane.setAlignment(numBadge, Pos.TOP_LEFT);
        StackPane.setMargin(numBadge, new Insets(-5, 0, 0, 20));

        iconContainer.getChildren().addAll(icon, numBadge);
        iconContainer.setPrefHeight(100);

        Label tLbl = new Label(title);
        tLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #363636;");
        tLbl.setAlignment(Pos.CENTER);
        
        Label dLbl = new Label(desc);
        dLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #363636;");
        dLbl.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        dLbl.setAlignment(Pos.CENTER);
        dLbl.setWrapText(true);

        box.getChildren().addAll(iconContainer, tLbl, dLbl);
        return box;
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
            
            // Apply green tint for specific icons to match unity
            if (n.contains("_icon")) {
                javafx.scene.effect.ColorAdjust colorAdjust = new javafx.scene.effect.ColorAdjust();
                // We want them to match. Let's just leave them as their default bold color unless otherwise specified.
            }
            
            return iv;
        } catch (Exception e) {
            StackPane placeholder = new StackPane();
            placeholder.setPrefSize(s, s);
            return placeholder;
        }
    }
}
