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
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class WelcomeScreenTwo extends Application {

    // ── Palette & Font Guidelines ────────────────────────────────────────────
    private static final String CANVAS_BG  = "#232323";
    private static final String INNER_CARD = "#FFFFFF";
    private static final String DARK_TEXT  = "#363636"; // Updated Black
    private static final String GREEN_TEXT = "#60915c"; // Updated Green
    private static final String MUTED_GRAY = "#777777";
    private static final String FONT_FAMILY = "'Poppins'";

    private Stage primaryStage;

    public WelcomeScreenTwo() {}

    public WelcomeScreenTwo(Stage stage) {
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

        HBox workflowGrid = new HBox(22);
        workflowGrid.setAlignment(Pos.CENTER);
        workflowGrid.setPadding(new Insets(0, 30, 0, 30));

        workflowGrid.getChildren().addAll(
                createWorkflowStep(1, "register_icon.png", "Register", "Create an account\nas a student."),
                createWorkflowStep(2, "bottle_icon.png", "Submit Bottles", "Count your plastic\nbottles and submit."),
                createWorkflowStep(3, "badge_icon.png", "Earn Points", "Earn 0.5 points for\nevery bottle."),
                createWorkflowStep(4, "gift_icon.png", "Redeem Rewards", "Use your points to\nredeem rewards."),
                createWorkflowStep(5, "chart_icon.png", "Track Progress", "Check your progress\nand rank."),
                createWorkflowStep(6, "leaf_icon.png", "Help Environment", "Together, we build a\ncleaner future.")
        );

        HBox interactiveRow = new HBox(0);
        interactiveRow.setAlignment(Pos.CENTER_RIGHT);
        interactiveRow.setPadding(new Insets(0, 80, 0, 0));

        // Increased Arrow Button Size and Font
        Button nextActionButton = new Button("›");
        nextActionButton.setCursor(Cursor.HAND);
        nextActionButton.setAlignment(Pos.CENTER);
        nextActionButton.setPrefSize(60, 60);

        String btnStyleBase = "-fx-background-color: transparent; -fx-text-fill: " + DARK_TEXT + "; -fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 40px; -fx-font-weight: light; -fx-padding: 0;";
        String btnStyleHover = "-fx-background-color: #F4F4F6; -fx-text-fill: " + GREEN_TEXT + "; -fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 40px; -fx-font-weight: light; -fx-padding: 0; -fx-background-radius: 50;";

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

        nextActionButton.setOnAction(e -> routeToNextScreen(innerCard));
        interactiveRow.getChildren().add(nextActionButton);

        Region structuralTopSpacer = new Region();
        VBox.setVgrow(structuralTopSpacer, Priority.ALWAYS);

        Region structuralMiddleSpacer = new Region();
        VBox.setVgrow(structuralMiddleSpacer, Priority.ALWAYS);

        Region structuralBottomSpacer = new Region();
        structuralBottomSpacer.setPrefHeight(60);

        innerCard.getChildren().addAll(
                structuralTopSpacer,
                workflowGrid,
                structuralMiddleSpacer,
                interactiveRow,
                structuralBottomSpacer
        );

        outerCanvas.getChildren().add(innerCard);

        double width = primaryStage.getScene() != null ? primaryStage.getScene().getWidth() : 1280;
        double height = primaryStage.getScene() != null ? primaryStage.getScene().getHeight() : 800;
        Scene scene = new Scene(outerCanvas, width, height);
        scene.getStylesheets().add("https://fonts.googleapis.com/css2?family=Poppins:wght@400;600;700&display=swap");
        primaryStage.setScene(scene);
        
        com.example.userprototype.components.AppConfig.applyWindowSettings(primaryStage);
        primaryStage.setTitle("Sprout — Welcome");
        
        primaryStage.show();
    }

    private VBox createWorkflowStep(int numericalRank, String iconAsset, String headingTitle, String summaryDesc) {
        VBox stepCardBox = new VBox(12);
        stepCardBox.setAlignment(Pos.TOP_CENTER);
        stepCardBox.setPrefWidth(142);

        StackPane badgeContainer = new StackPane();
        badgeContainer.setAlignment(Pos.CENTER);

        Circle badgeCircleBg = new Circle(8);
        badgeCircleBg.setFill(Color.web(DARK_TEXT));

        Label labelIndex = new Label(String.valueOf(numericalRank));
        labelIndex.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 9px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        badgeContainer.getChildren().addAll(badgeCircleBg, labelIndex);

        ImageView vectorImageNode = getIconImageView(iconAsset, 48);

        VBox internalGraphicGroup = new VBox(4);
        internalGraphicGroup.setAlignment(Pos.CENTER);
        internalGraphicGroup.getChildren().addAll(badgeContainer, vectorImageNode);
        VBox.setMargin(badgeContainer, new Insets(0, 0, 0, -32));

        // Updated Title (12px) and Description (11px)
        Label titleLabel = new Label(headingTitle);
        titleLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + DARK_TEXT + ";");
        titleLabel.setAlignment(Pos.CENTER);

        Label detailsLabel = new Label(summaryDesc);
        detailsLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11px; -fx-text-fill: " + MUTED_GRAY + "; -fx-text-alignment: center;");
        detailsLabel.setAlignment(Pos.CENTER);
        detailsLabel.setWrapText(true);

        stepCardBox.getChildren().addAll(internalGraphicGroup, titleLabel, detailsLabel);
        return stepCardBox;
    }

    private void routeToNextScreen(VBox currentLayoutNode) {
        FadeTransition fadeOutTransition = new FadeTransition(Duration.millis(400), currentLayoutNode);
        fadeOutTransition.setFromValue(1.0);
        fadeOutTransition.setToValue(0.0);
        fadeOutTransition.setOnFinished(event -> {
            try {
                com.example.userprototype.MainController mainController = new com.example.userprototype.MainController(primaryStage);
                mainController.navigateToHeroView();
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
