package com.example.userprototype;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SubmitBottles extends Application {

    private static final String BG = "#EAEAEA";
    private static final String SIDEBAR = "#363636";
    private static final String GREEN = "#60915c";
    private static final String WHITE = "#FFFFFF";

    private int bottleCount = 1;
    private Label pointsDisplay;

    @Override
    public void start(Stage stage) { show(stage); }

    public void show(Stage stage) {
        HBox root = new HBox(14);
        root.setStyle("-fx-background-color: " + BG + ";");
        root.setPadding(new Insets(14, 14, 14, 3));

        root.getChildren().addAll(buildSidebar(stage), buildSubmitContent());

        double width = stage.getScene() != null ? stage.getScene().getWidth() : 1280;
        double height = stage.getScene() != null ? stage.getScene().getHeight() : 800;
        Scene scene = new Scene(root, width, height);
        stage.setTitle("Submit Bottles - EcoBottle");
        stage.setScene(scene);
        stage.show();
    }

    private VBox buildSubmitContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(40));
        content.setStyle("-fx-background-color: " + WHITE + "; -fx-background-radius: 24; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");
        HBox.setHgrow(content, Priority.ALWAYS);

        // Header Section
        Label conv = new Label("1 bottle = 0.5 points");
        conv.setStyle("-fx-background-color: #363636; -fx-text-fill: white; -fx-padding: 5 15; -fx-background-radius: 15;");
        Label cur = new Label("Current Points: 300");
        cur.setStyle("-fx-background-color: white; -fx-border-color: #363636; -fx-border-width: 2; -fx-padding: 5 15; -fx-background-radius: 20; -fx-font-weight: bold;");
        HBox topRow = new HBox(15, conv, cur);
        topRow.setAlignment(Pos.CENTER_RIGHT);

        Label title = new Label("Submit Bottles");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");
        Label sub = new Label("Earn points and redeem amazing rewards!");
        sub.setStyle("-fx-text-fill: " + GREEN + "; -fx-font-size: 16px;");

        // Form Fields
        DatePicker date = new DatePicker(); date.setPrefWidth(400);
        TextArea notes = new TextArea(); notes.setPrefHeight(100); notes.setPromptText("Any additional information...");

        TextField countField = new TextField("1");
        countField.setAlignment(Pos.CENTER); countField.setPrefWidth(100); countField.setStyle("-fx-border-color: " + GREEN + "; -fx-border-radius: 5;");

        Button minus = new Button("-"); Button plus = new Button("+");
        minus.setStyle("-fx-background-color: #D3D3D3; -fx-text-fill: white; -fx-font-weight: bold;");
        plus.setStyle("-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-font-weight: bold;");
        minus.setOnAction(e -> updatePoints(countField, -1));
        plus.setOnAction(e -> updatePoints(countField, 1));
        HBox counterBox = new HBox(10, minus, countField, plus);

        HBox quickSelect = new HBox(10);
        for (String s : new String[]{"5", "10", "15", "20", "25"}) {
            Button b = new Button(s);
            b.setStyle("-fx-background-color: #F4F4F4; -fx-background-radius: 10;");
            b.setOnAction(e -> { bottleCount = Integer.parseInt(s); countField.setText(s); updatePoints(countField, 0); });
            quickSelect.getChildren().add(b);
        }

        pointsDisplay = new Label("0.5");
        pointsDisplay.setStyle("-fx-font-size: 60px; -fx-font-weight: bold; -fx-text-fill: #444;");
        VBox pointsPanel = new VBox(10, new Label("Earned"), new Label("Points:"), pointsDisplay, new Label("Points"));
        pointsPanel.setAlignment(Pos.CENTER); pointsPanel.setPrefSize(300, 250); pointsPanel.setStyle("-fx-background-color: #F4F4F4; -fx-background-radius: 20;");

        HBox body = new HBox(50, new VBox(15, new Label("Date"), date, new Label("Notes (Optional)"), notes, new Label("Number of Bottles"), counterBox, new Label("Quick select:"), quickSelect), pointsPanel);
        Button submitBtn = new Button("SUBMIT");
        submitBtn.setStyle("-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 15 80; -fx-background-radius: 10;");

        content.getChildren().addAll(topRow, title, sub, body, submitBtn);
        return content;
    }

    private void updatePoints(TextField tf, int delta) {
        bottleCount = Math.max(1, bottleCount + delta);
        tf.setText(String.valueOf(bottleCount));
        pointsDisplay.setText(String.valueOf(bottleCount * 0.5));
    }

    private VBox buildSidebar(Stage stage) {
        VBox bar = new VBox(0);
        bar.setPrefWidth(74); bar.setMinWidth(74); bar.setMaxWidth(74);
        bar.setStyle("-fx-background-color: " + SIDEBAR + "; -fx-background-radius: 24px;");
        bar.setAlignment(Pos.TOP_CENTER);
        bar.setPadding(new Insets(14, 0, 14, 0));

        VBox logo = new VBox(); logo.setPadding(new Insets(10, 0, 20, 0)); logo.setAlignment(Pos.CENTER);
        logo.getChildren().add(getIconImageView("logo.png", 32));
        bar.getChildren().add(logo);

        VBox home = navItem("home.png", "home_dark.png", false);
        home.setOnMouseClicked(e -> new UserDashboard().show(stage));

        VBox bottle = navItem("bottle.png", "bottle_dark.png", true);
        bottle.setStyle("-fx-background-color: white; -fx-background-radius: 24px 0 0 24px; -fx-min-width: 110px;");

        // Reward Navigation added here
        VBox rewards = navItem("rewards.png", "rewards_dark.png", false);
        rewards.setOnMouseClicked(e -> new AvailableRewards().show(stage));

        bar.getChildren().addAll(home, bottle, rewards,
                navItem("chart.png", "chart_dark.png", false),
                navItem("reports.png", "reports_dark.png", false),
                navItem("students.png", "students_dark.png", false),
                navItem("settings.png", "settings_dark.png", false));

        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);
        bar.getChildren().addAll(spacer, navItem("logout.png", "logout_dark.png", false));
        return bar;
    }

    private VBox navItem(String icon, String dIcon, boolean active) {
        VBox b = new VBox(); b.setPrefSize(74, 60); b.setAlignment(Pos.CENTER); b.setCursor(Cursor.HAND);
        b.getChildren().add(getIconImageView(active ? dIcon : icon, 24));
        if (!active) {
            b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #262626; -fx-background-radius: 12;"));
            b.setOnMouseExited(e -> b.setStyle("-fx-background-color: transparent;"));
        }
        return b;
    }

    private ImageView getIconImageView(String n, double s) {
        try {
            ImageView iv = new ImageView(new Image(getClass().getResourceAsStream("/com/example/userprototype/icons/" + n)));
            iv.setFitWidth(s); iv.setFitHeight(s);
            iv.setPreserveRatio(true); return iv;
        } catch (Exception e) { return new ImageView(); }
    }
}