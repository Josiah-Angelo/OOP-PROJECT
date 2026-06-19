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

public class AvailableRewards extends Application {

    private static final String BG = "#EAEAEA";
    private static final String SIDEBAR = "#363636";
    private static final String GREEN = "#60915c";
    private static final String WHITE = "#FFFFFF";

    private final String[][] REWARDS = {
            {"School Supplies", "Supplies", "Notebooks, pens, and school essentials.", "50"},
            {"Snack Packs", "Food", "Delicious snacks to enjoy anytime.", "100"},
            {"Eco Tumbler", "Merchandise", "Stylish Tumbler for daily hydration.", "150"},
            {"Gift Certificate", "Supplies", "Get a gift certificate from our partners.", "200"},
            {"School Bag", "Merchandise", "Durable bag for daily school needs.", "300"},
            {"Wireless Earbuds", "Tech", "High quality earbuds for your devices.", "500"}
    };

    @Override
    public void start(Stage stage) { show(stage); }

    public void show(Stage stage) {
        HBox root = new HBox(14);
        root.setStyle("-fx-background-color: " + BG + ";");
        root.setPadding(new Insets(14, 14, 14, 3));

        root.getChildren().addAll(buildSidebar(stage), buildMainContent());

        double width = stage.getScene() != null ? stage.getScene().getWidth() : 1280;
        double height = stage.getScene() != null ? stage.getScene().getHeight() : 800;
        Scene scene = new Scene(root, width, height);
        stage.setTitle("Available Rewards - EcoBottle");
        stage.setScene(scene);
        stage.show();
    }

    private VBox buildMainContent() {
        VBox main = new VBox(20);
        main.setPadding(new Insets(40));
        main.setStyle("-fx-background-color: " + WHITE + "; -fx-background-radius: 24; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");
        HBox.setHgrow(main, Priority.ALWAYS);

        // Header Section
        HBox header = new HBox();
        VBox titleBox = new VBox(5, new Label("Available Rewards"), new Label("Use your points to redeem exciting rewards!"));
        titleBox.getChildren().get(0).setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");
        titleBox.getChildren().get(1).setStyle("-fx-text-fill: " + GREEN + "; -fx-font-size: 16px;");

        HBox pointsBadge = new HBox(new Label("175.0"), new Label(" points available"));
        pointsBadge.getChildren().get(0).setStyle("-fx-text-fill: " + GREEN + "; -fx-font-weight: bold;");
        pointsBadge.setStyle("-fx-background-color: #363636; -fx-padding: 10 20; -fx-background-radius: 10; -fx-text-fill: white;");
        pointsBadge.setAlignment(Pos.CENTER);

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(titleBox, spacer, pointsBadge);

        // Filter Row
        HBox filterRow = new HBox(10);
        TextField search = new TextField("Search Rewards...");
        search.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-border-color: #E2E2E6; -fx-padding: 8 15;");
        filterRow.getChildren().add(search);

        String[] filters = {"All", "Food", "Supplies", "Merchandise", "Tech", "Others"};
        for(String f : filters) filterRow.getChildren().add(createFilterButton(f));

        // Grid
        GridPane grid = new GridPane();
        grid.setHgap(20); grid.setVgap(20);
        for (int i = 0; i < REWARDS.length; i++) {
            grid.add(createRewardCard(REWARDS[i]), i % 3, i / 3);
        }

        main.getChildren().addAll(header, filterRow, grid);
        return main;
    }

    private Button createFilterButton(String label) {
        Button btn = new Button(label);
        btn.setCursor(Cursor.HAND);
        String base = "-fx-background-color: #F2F2F4; -fx-background-radius: 20; -fx-padding: 8 20; -fx-border-color: #E2E2E6; -fx-border-radius: 20; -fx-border-width: 1;";
        String hover = "-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 8 20;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
        return btn;
    }

    private VBox createRewardCard(String[] r) {
        VBox card = new VBox(0);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 20; -fx-border-color: #E5E5E8; -fx-border-width: 1; -fx-border-radius: 20;");
        card.setPrefSize(300, 260);

        StackPane imgPlaceholder = new StackPane();
        imgPlaceholder.setPrefHeight(140);
        imgPlaceholder.setStyle("-fx-background-color: #F0F0F0; -fx-background-radius: 20 20 0 0;");

        VBox body = new VBox(8);
        body.setPadding(new Insets(15));

        HBox titleRow = new HBox(10, new Label(r[0]), new Label(r[1]));
        titleRow.getChildren().get(0).setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        titleRow.getChildren().get(1).setStyle("-fx-background-color: #EFEFEF; -fx-padding: 2 10; -fx-background-radius: 10; -fx-font-size: 10px;");

        Button redeemBtn = new Button("Redeem");
        redeemBtn.setStyle("-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 5 20; -fx-font-weight: bold;");

        Region s = new Region(); HBox.setHgrow(s, Priority.ALWAYS);
        HBox bottom = new HBox(new Label(r[3] + " pts"), s, redeemBtn);
        bottom.setAlignment(Pos.CENTER_LEFT);
        bottom.getChildren().get(0).setStyle("-fx-text-fill: " + GREEN + "; -fx-font-weight: bold; -fx-font-size: 18px;");

        body.getChildren().addAll(titleRow, new Label(r[2]), bottom);
        card.getChildren().addAll(imgPlaceholder, body);
        return card;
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

        VBox bottle = navItem("bottle.png", "bottle_dark.png", false);
        bottle.setOnMouseClicked(e -> new SubmitBottles().show(stage));

        VBox rewards = navItem("rewards.png", "rewards_dark.png", true);
        rewards.setStyle("-fx-background-color: white; -fx-background-radius: 24px 0 0 24px; -fx-min-width: 110px;");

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