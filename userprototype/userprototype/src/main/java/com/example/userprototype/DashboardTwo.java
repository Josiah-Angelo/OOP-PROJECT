package com.example.userprototype;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class DashboardTwo extends Application {

    private static final String BG = "#EAEAEA";
    private static final String SIDEBAR = "#363636";
    private static final String GREEN = "#60915c";
    private static final String WHITE = "#FFFFFF";

    @Override
    public void start(Stage stage) { show(stage); }

    public void show(Stage stage) {
        // HBox(0) and Insets(14, 14, 14, 3) create the seamless connection
        HBox root = new HBox(0);
        root.setStyle("-fx-background-color: " + BG + ";");
        root.setPadding(new Insets(14, 14, 14, 3));

        root.getChildren().addAll(buildSidebar(stage), buildDashboardContent());
        double width = stage.getScene() != null ? stage.getScene().getWidth() : 1280;
        double height = stage.getScene() != null ? stage.getScene().getHeight() : 800;
        Scene scene = new Scene(root, width, height);
        stage.setTitle("Dashboard Two - EcoBottle");
        stage.setScene(scene);
        stage.show();
    }

    public StackPane buildDashboardContent() {
        StackPane canvas = new StackPane();
        canvas.setPadding(new Insets(14));
        HBox.setHgrow(canvas, Priority.ALWAYS);

        VBox content = new VBox(25);
        content.setPadding(new Insets(40));
        content.setStyle("-fx-background-color: " + WHITE + "; -fx-background-radius: 24; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");

        // Header Section
        HBox header = new HBox(10, new Label("Hello, Juan!"), getIconImageView("leaflogo.png", 32));
        header.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().get(0).setStyle("-fx-font-size: 42px; -fx-font-weight: bold;");
        Label subHeader = new Label("Welcome back to your dashboard");
        subHeader.setStyle("-fx-text-fill: #666; -fx-font-style: italic; -fx-font-size: 16px;");

        // Points Box
        HBox pointsContainer = new HBox(20);
        pointsContainer.setAlignment(Pos.CENTER_LEFT);
        pointsContainer.setPadding(new Insets(20));
        pointsContainer.setStyle("-fx-border-color: #333; -fx-border-width: 2; -fx-background-radius: 12;");
        VBox pointsInfo = new VBox(5, new Label("AVAILABLE POINTS BALANCE:"), new Label("175.0"));
        pointsInfo.getChildren().get(0).setStyle("-fx-font-weight: bold;");
        pointsInfo.getChildren().get(1).setStyle("-fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: " + GREEN + ";");
        pointsContainer.getChildren().add(pointsInfo);

        // Right side: Exchange Button
        VBox rightSide = new VBox(10);
        rightSide.setAlignment(Pos.CENTER);
        Button exchangeBtn = new Button("EXCHANGE");
        exchangeBtn.setStyle("-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 15 40; -fx-background-radius: 10;");
        rightSide.getChildren().addAll(getIconImageView("three_bottles.png", 100), exchangeBtn);

        HBox topSection = new HBox(30, pointsContainer, rightSide);

        // Metrics Grid
        HBox metricsGrid = new HBox(15);
        metricsGrid.setAlignment(Pos.CENTER);
        metricsGrid.getChildren().addAll(
                createMetricCard("bottle.png", "350", "Total Bottles", "+20 today"),
                createMetricCard("rewards.png", "175.0", "Total Earned", "+47 month"),
                createMetricCard("ranking.png", "4", "Current Rank", "Top 40%"),
                createMetricCard("gift.png", "2", "Redeemed", "This month")
        );

        content.getChildren().addAll(new VBox(header, subHeader), topSection, metricsGrid);
        canvas.getChildren().add(content);
        return canvas;
    }

    private VBox buildSidebar(Stage stage) {
        VBox bar = new VBox(0);
        bar.setPrefWidth(74); bar.setMinWidth(74); bar.setMaxWidth(74);
        bar.setStyle("-fx-background-color: " + SIDEBAR + "; -fx-background-radius: 24px;");
        bar.setAlignment(Pos.TOP_CENTER);
        bar.setPadding(new Insets(14, 0, 14, 0));

        VBox logoContainer = new VBox(); logoContainer.setPadding(new Insets(10, 0, 20, 0)); logoContainer.setAlignment(Pos.CENTER);
        logoContainer.getChildren().add(getIconImageView("logo.png", 32));
        bar.getChildren().add(logoContainer);

        // Navigation (Home Active)
        VBox home = navItem("home.png", "home_dark.png", true);
        home.setOnMouseClicked(e -> new DashboardTwo().show(stage));

        VBox bottle = navItem("bottle.png", "bottle_dark.png", false);
        bottle.setOnMouseClicked(e -> new SubmitBottles().show(stage));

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

        if (active) {
            b.setStyle("-fx-background-color: " + WHITE + "; -fx-background-radius: 24px 0 0 24px;");
        } else {
            b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #262626; -fx-background-radius: 12;"));
            b.setOnMouseExited(e -> b.setStyle("-fx-background-color: transparent;"));
        }
        return b;
    }

    private VBox createMetricCard(String icon, String val, String desc, String subDesc) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #F4F4F4; -fx-padding: 20; -fx-background-radius: 12;");
        card.setPrefSize(200, 150);
        StackPane iconContainer = new StackPane(getIconImageView(icon, 24));
        iconContainer.setPrefSize(40, 40);
        iconContainer.setStyle("-fx-background-color: black; -fx-background-radius: 8;");
        Label valLbl = new Label(val); valLbl.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        card.getChildren().addAll(iconContainer, valLbl, new Label(desc), new Label(subDesc));
        return card;
    }

    private ImageView getIconImageView(String n, double s) {
        try {
            ImageView iv = new ImageView(new Image(getClass().getResourceAsStream("/com/example/userprototype/icons/" + n)));
            iv.setFitWidth(s); iv.setFitHeight(s);
            iv.setPreserveRatio(true); return iv;
        } catch (Exception e) { return new ImageView(); }
    }
}