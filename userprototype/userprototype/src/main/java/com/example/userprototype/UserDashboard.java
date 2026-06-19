package com.example.userprototype;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.InputStream;

public class UserDashboard extends Application {

    private static final String BG = "#EAEAEA";
    private static final String SIDEBAR = "#363636";
    private static final String GREEN = "#60915c";
    private static final String WHITE = "#FFFFFF";

    @Override
    public void start(Stage stage) {
        show(stage);
    }

    public void show(Stage stage) {
        HBox root = new HBox(0);
        root.setStyle("-fx-background-color: " + BG + ";");
        root.setPadding(new Insets(14, 14, 14, 3));

        VBox sidebar = buildSidebar(stage);
        StackPane mainContainer = buildMainContainer(stage);

        HBox.setHgrow(mainContainer, Priority.ALWAYS);
        root.getChildren().addAll(sidebar, mainContainer);

        // Highlight Home as active
        VBox homeNavItem = (VBox) sidebar.lookup("#homeNavItem");
        if (homeNavItem != null) {
            homeNavItem.setStyle("-fx-background-color: " + WHITE + ";" +
                    "-fx-background-radius: 24px 0px 0px 24px;" +
                    "-fx-min-width: 110px; -fx-max-width: 110px;");
            homeNavItem.setViewOrder(-1.0);
        }

        double width = stage.getScene() != null ? stage.getScene().getWidth() : 1280;
        double height = stage.getScene() != null ? stage.getScene().getHeight() : 800;
        Scene scene = new Scene(root, width, height);
        stage.setTitle("EcoBottle — Student Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    private VBox buildSidebar(Stage stage) {
        VBox bar = new VBox(0);
        bar.setPrefWidth(74); bar.setMinWidth(74); bar.setMaxWidth(74);
        bar.setStyle("-fx-background-color: " + SIDEBAR + "; -fx-background-radius: 24px;");
        bar.setAlignment(Pos.TOP_CENTER);
        bar.setPadding(new Insets(14, 0, 14, 0));

        VBox logoContainer = new VBox();
        logoContainer.setPadding(new Insets(10, 0, 20, 0));
        logoContainer.setAlignment(Pos.CENTER);
        logoContainer.getChildren().add(getIcon("logo.png", 32));
        bar.getChildren().add(logoContainer);

        // Define Navigation Items
        VBox homeItem = navItem("home.png", "home_dark.png", true);
        homeItem.setId("homeNavItem");

        VBox bottleItem = navItem("bottle.png", "bottle_dark.png", false);
        bottleItem.setOnMouseClicked(e -> new SubmitBottles().show(stage));

        VBox rewardItem = navItem("rewards.png", "rewards_dark.png", false);
        rewardItem.setOnMouseClicked(e -> new AvailableRewards().show(stage));

        bar.getChildren().addAll(
                homeItem,
                bottleItem,
                rewardItem,
                navItem("chart.png", "chart_dark.png", false),
                navItem("reports.png", "reports_dark.png", false),
                navItem("students.png", "students_dark.png", false),
                navItem("settings.png", "settings_dark.png", false)
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        bar.getChildren().add(spacer);
        bar.getChildren().addAll(navItem("logout.png", "logout_dark.png", false));
        return bar;
    }

    private VBox navItem(String icon, String dIcon, boolean active) {
        VBox b = new VBox();
        b.setPrefSize(74, 60);
        b.setAlignment(Pos.CENTER);
        b.setCursor(Cursor.HAND);
        b.getChildren().add(getIcon(active ? dIcon : icon, 24));

        if (!active) {
            b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #262626; -fx-background-radius: 12;"));
            b.setOnMouseExited(e -> b.setStyle("-fx-background-color: transparent;"));
        }
        return b;
    }

    private StackPane buildMainContainer(Stage stage) {
        StackPane canvas = new StackPane();
        canvas.setPadding(new Insets(14));

        VBox contentCard = new VBox(35);
        contentCard.setPadding(new Insets(60, 80, 60, 80));
        contentCard.setStyle("-fx-background-color: " + WHITE + "; -fx-background-radius: 24; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");

        HBox topRow = new HBox(100);
        topRow.setAlignment(Pos.CENTER_LEFT);
        VBox textCol = new VBox(15);
        Label line1 = new Label("Recycle Bottles,");
        line1.setStyle("-fx-font-size: 68px; -fx-text-fill: #222; -fx-font-weight: bold;");
        Label line2 = new Label("Earn Rewards!");
        line2.setStyle("-fx-font-size: 68px; -fx-text-fill: " + GREEN + "; -fx-font-weight: bold;");
        Label badge = new Label("Why it Matters?");
        badge.setStyle("-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-padding: 8 22; -fx-background-radius: 10; -fx-font-weight: bold; -fx-font-size: 18px;");
        Text desc = new Text("Small Action, Big Impact!\nTogether, small actions create lasting change.");
        desc.setStyle("-fx-font-size: 22px; -fx-fill: #555;");
        textCol.getChildren().addAll(line1, line2, badge, desc);
        topRow.getChildren().addAll(textCol, getIcon("recycling_bin.png", 350));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        HBox statsBar = new HBox(40);
        statsBar.setAlignment(Pos.CENTER);
        statsBar.setPadding(new Insets(30));
        statsBar.setStyle("-fx-background-color: " + GREEN + "; -fx-background-radius: 16;");
        statsBar.getChildren().addAll(
                statItem("logo.png", "5,280+", "Bottles Recycled", true),
                statItem("students.png", "320+", "Active Students", true),
                statItem("ranking.png", "12,560+", "Points Earned", true),
                statItem("rewards.png", "180+", "Rewards Claimed", false)
        );

        Node arrowIcon = getIcon("chevron_down.png", 24);
        StackPane arrowContainer = new StackPane(arrowIcon);
        arrowContainer.setPadding(new Insets(10));
        arrowContainer.setCursor(Cursor.HAND);
        arrowContainer.setOnMouseClicked(e -> new DashboardTwo().show(stage));

        VBox statsSection = new VBox(10, statsBar, arrowContainer);
        statsSection.setAlignment(Pos.CENTER);

        contentCard.getChildren().addAll(topRow, spacer, statsSection);
        canvas.getChildren().add(contentCard);
        return canvas;
    }

    private HBox statItem(String icon, String val, String desc, boolean showDivider) {
        HBox container = new HBox(15);
        container.setAlignment(Pos.CENTER);
        VBox textCol = new VBox(2, new Label(val), new Label(desc));
        textCol.getChildren().get(0).setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
        textCol.getChildren().get(1).setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
        container.getChildren().addAll(getIcon(icon, 30), textCol);

        if (showDivider) {
            Region div = new Region();
            div.setStyle("-fx-background-color: rgba(255,255,255,0.3); -fx-pref-width: 1px; -fx-pref-height: 40px;");
            container.getChildren().add(div);
        }
        return container;
    }

    // UPDATED: Failsafe Image Loader
    private Node getIcon(String n, double s) {
        try {
            String path = "/com/example/userprototype/icons/" + n;
            InputStream stream = getClass().getResourceAsStream(path);
            if (stream == null) throw new IllegalArgumentException("Resource not found");

            Image img = new Image(stream);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(s);
            iv.setFitHeight(s);
            iv.setPreserveRatio(true);
            return iv;
        } catch (Exception e) {
            // Returns a grey box so your layout doesn't break if the image is missing
            Region placeholder = new Region();
            placeholder.setPrefSize(s, s);
            placeholder.setMinSize(s, s);
            placeholder.setMaxSize(s, s);
            placeholder.setStyle("-fx-background-color: #999999; -fx-background-radius: 4;");
            return placeholder;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}