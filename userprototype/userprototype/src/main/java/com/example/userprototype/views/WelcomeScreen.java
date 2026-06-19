package com.example.userprototype.views;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import javafx.util.Duration;

public class WelcomeScreen extends Application {

    // ── Palette Guidelines ───────────────────────────────────────────────────
    private static final String CANVAS_BG  = "#232323"; // Dark outer modern frame
    private static final String INNER_CARD = "#FFFFFF"; // Clean white background
    private static final String DARK_TEXT  = "#363636"; // Custom Black Color
    private static final String GREEN_TEXT = "#60915c"; // Custom Green Color
    private static final String MUTED_GRAY = "#777777";

    private Stage primaryStage;

    public WelcomeScreen() {}

    public WelcomeScreen(Stage stage) {
        this.primaryStage = stage;
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        show();
    }

    public void show() {
        StackPane outerCanvas = new StackPane();
        outerCanvas.setPadding(new Insets(10, 14, 14, 14));
        outerCanvas.setStyle("-fx-background-color: " + CANVAS_BG + ";");

        VBox innerCard = new VBox(0);
        innerCard.setAlignment(Pos.CENTER);
        innerCard.setStyle("-fx-background-color: " + INNER_CARD + "; -fx-background-radius: 32;");

        HBox textRow = new HBox(6);
        textRow.setAlignment(Pos.CENTER);

        Label lblRecycle = new Label("RECYCLE");
        lblRecycle.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 41px; -fx-font-weight: normal; -fx-text-fill: " + DARK_TEXT + "; -fx-letter-spacing: 2px;");

        Label lblPlastic = new Label("PLASTIC.");
        lblPlastic.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 41px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_TEXT + "; -fx-letter-spacing: 2px;");

        Label lblSprout = new Label("SPROUT");
        lblSprout.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 41px; -fx-font-weight: normal; -fx-text-fill: " + DARK_TEXT + "; -fx-letter-spacing: 2px;");

        Label lblRewards = new Label("REWARDS.");
        lblRewards.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 41px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_TEXT + "; -fx-letter-spacing: 2px;");

        textRow.getChildren().addAll(lblRecycle, lblPlastic, lblSprout, lblRewards);

        Line horizontalDivider = new Line();
        horizontalDivider.setStartX(0);
        horizontalDivider.setEndX(720);
        horizontalDivider.setStroke(Color.web("#DCDCDA"));
        horizontalDivider.setStrokeWidth(1.5);

        Label subTagline = new Label("Submit bottles. Earn points. Redeem products.");
        subTagline.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-style: italic; -fx-text-fill: " + MUTED_GRAY + ";");
        VBox.setMargin(subTagline, new Insets(10, 0, 0, 0));

        VBox middleMessagingGroup = new VBox(4);
        middleMessagingGroup.setAlignment(Pos.CENTER);
        middleMessagingGroup.getChildren().addAll(textRow, horizontalDivider, subTagline);

        HBox interactiveRow = new HBox(0);
        interactiveRow.setAlignment(Pos.CENTER_RIGHT);
        interactiveRow.setPadding(new Insets(0, 80, 0, 0));

        Button nextActionButton = new Button("›");
        nextActionButton.setCursor(Cursor.HAND);
        nextActionButton.setAlignment(Pos.CENTER);
        nextActionButton.setPrefSize(54, 54);

        String btnStyleBase = "-fx-background-color: transparent; -fx-text-fill: " + DARK_TEXT + "; -fx-font-family: 'Poppins'; -fx-font-size: 44px; -fx-font-weight: light; -fx-padding: 0 0 8 0;";
        String btnStyleHover = "-fx-background-color: #F4F4F6; -fx-text-fill: " + GREEN_TEXT + "; -fx-font-family: 'Poppins'; -fx-font-size: 44px; -fx-font-weight: light; -fx-padding: 0 0 8 0; -fx-background-radius: 50;";

        nextActionButton.setStyle(btnStyleBase);
        nextActionButton.setOnMouseEntered(e -> nextActionButton.setStyle(btnStyleHover));
        nextActionButton.setOnMouseExited(e -> nextActionButton.setStyle(btnStyleBase));

        nextActionButton.setOnMousePressed(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(60), nextActionButton);
            st.setToX(0.9); st.setToY(0.9); st.play();
        });
        nextActionButton.setOnMouseReleased(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(60), nextActionButton);
            st.setToX(1.0); st.setToY(1.0); st.play();
        });

        // Trigger sequence destination router updated for WelcomeScreenTwo
        nextActionButton.setOnAction(e -> routeToNextScreen(innerCard));

        interactiveRow.getChildren().add(nextActionButton);

        VBox footerBrandingBox = new VBox();
        footerBrandingBox.setAlignment(Pos.BOTTOM_CENTER);

        ImageView miniLogoView = getIconImageView("bottle_mini.png", 22);
        footerBrandingBox.getChildren().add(miniLogoView);

        Region structuralTopSpacer = new Region();
        VBox.setVgrow(structuralTopSpacer, Priority.ALWAYS);

        Region structuralMiddleSpacer = new Region();
        VBox.setVgrow(structuralMiddleSpacer, Priority.ALWAYS);

        Region structuralBottomSpacer = new Region();
        structuralBottomSpacer.setPrefHeight(40);

        innerCard.getChildren().addAll(
                structuralTopSpacer,
                middleMessagingGroup,
                structuralMiddleSpacer,
                interactiveRow,
                structuralBottomSpacer,
                footerBrandingBox
        );

        VBox.setMargin(footerBrandingBox, new Insets(0, 0, 20, 0));
        outerCanvas.getChildren().add(innerCard);

        double width = primaryStage.getScene() != null ? primaryStage.getScene().getWidth() : 1280;
        double height = primaryStage.getScene() != null ? primaryStage.getScene().getHeight() : 800;
        Scene scene = new Scene(outerCanvas, width, height);
        primaryStage.setScene(scene);
        com.example.userprototype.components.AppConfig.applyWindowSettings(primaryStage);
        primaryStage.show();
    }

    private void routeToNextScreen(VBox currentLayoutNode) {
        FadeTransition fadeOutTransition = new FadeTransition(Duration.millis(400), currentLayoutNode);
        fadeOutTransition.setFromValue(1.0);
        fadeOutTransition.setToValue(0.0);
        fadeOutTransition.setOnFinished(event -> {
            try {
                WelcomeScreenTwo nextScreen = new WelcomeScreenTwo(primaryStage);
                nextScreen.show();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        fadeOutTransition.play();
    }

    private ImageView getIconImageView(String imageName, double targetDimensions) {
        try {
            String path = getClass().getResource("/com/example/userprototype/icons/" + imageName).toExternalForm();
            Image graphicSourceFile = new Image(path);
            ImageView renderedNodeView = new ImageView(graphicSourceFile);
            renderedNodeView.setFitWidth(targetDimensions);
            renderedNodeView.setFitHeight(targetDimensions);
            renderedNodeView.setPreserveRatio(true);
            renderedNodeView.setSmooth(true);
            return renderedNodeView;
        } catch (Exception e) {
            return new ImageView();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
