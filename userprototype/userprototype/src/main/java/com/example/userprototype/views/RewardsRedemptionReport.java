package com.example.userprototype.views;

import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.List;
import javafx.stage.Stage;
import javafx.util.Duration;

public class RewardsRedemptionReport {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final String BG         = "#EAEAEA";
    private static final String SIDEBAR    = "#363636";
    private static final String DARK       = "#363636";
    private static final String GREEN      = "#60915c";
    private static final String WHITE      = "#FFFFFF";
    private static final String SIDEBAR_SELECTED_BG = "#FFFFFF";

    private final Stage primaryStage;

    public RewardsRedemptionReport(Stage stage) {
        this.primaryStage = stage;
    }

    public void show() {
        HBox root = new HBox(0);
        root.setStyle("-fx-background-color: " + BG + ";");
        root.setPadding(new Insets(14, 14, 14, 3));

        VBox sidebar = buildSidebar();
        StackPane mainContainer = buildMainContainer();

        root.getChildren().addAll(sidebar, mainContainer);

        // ── Connection Logic ─────────────────────────────────────────────────
        VBox reportsNavItem = (VBox) sidebar.lookup("#reportsNavItem");
        if (reportsNavItem != null) {
            reportsNavItem.setStyle(
                    "-fx-background-color: " + SIDEBAR_SELECTED_BG + ";" +
                            "-fx-background-radius: 24px 0px 0px 24px;" +
                            "-fx-min-width: 110px;" +
                            "-fx-max-width: 110px;" +
                            "-fx-pref-width: 110px;"
            );
            reportsNavItem.setViewOrder(-1.0);
        }

        double width = primaryStage.getScene() != null ? primaryStage.getScene().getWidth() : 1280;
        double height = primaryStage.getScene() != null ? primaryStage.getScene().getHeight() : 800;
        Scene scene = new Scene(root, width, height);
        primaryStage.setScene(scene);
        com.example.userprototype.components.AppConfig.applyWindowSettings(primaryStage);
        primaryStage.setTitle("Sprout — Rewards Redemption Report");
        primaryStage.show();
    }

    private ImageView getIconImageView(String imageName, double size) {
        try {
            String path = getClass().getResource("/com/example/userprototype/icons/" + imageName).toExternalForm();
            Image img = new Image(path);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(size);
            iv.setFitHeight(size);
            iv.setPreserveRatio(true);
            iv.setSmooth(true);
            return iv;
        } catch (Exception e) {
            return new ImageView();
        }
    }

    private VBox buildSidebar() {
        VBox bar = new VBox(0);
        bar.setPrefWidth(84); bar.setMinWidth(84); bar.setMaxWidth(84);
        bar.setStyle("-fx-background-color: " + SIDEBAR + "; -fx-background-radius: 24px;");
        bar.setAlignment(Pos.TOP_CENTER);
        bar.setPadding(new Insets(14, 0, 14, 0));

        VBox logoContainer = new VBox();
        logoContainer.setAlignment(Pos.CENTER);
        logoContainer.setPadding(new Insets(24, 0, 20, 0));
        logoContainer.getChildren().add(getIconImageView("logo.png", 50)); // Adjusted
        bar.getChildren().add(logoContainer);

        VBox homeItem = navItem("home.png", "home_dark.png", false);
        homeItem.setOnMouseClicked(e -> new AdminDashboard(primaryStage).show());
        bar.getChildren().add(homeItem);

        VBox personItem = navItem("students.png", "students_dark.png", false);
        personItem.setOnMouseClicked(e -> new ManageStudents(primaryStage).show());
        bar.getChildren().add(personItem);

        VBox rewardsItem = navItem("rewards.png", "rewards_dark.png", false);
        rewardsItem.setOnMouseClicked(e -> new ManageRewards(primaryStage).show());
        bar.getChildren().add(rewardsItem);

        VBox reportsItem = navItem("reports.png", "reports_dark.png", true);
        reportsItem.setId("reportsNavItem");
        reportsItem.setOnMouseClicked(e -> new ViewReports(primaryStage).show());
        bar.getChildren().add(reportsItem);

        VBox settingsItem = navItem("settings.png", "settings_dark.png", false);
        settingsItem.setOnMouseClicked(e -> new AdminSettings(primaryStage).show());
        bar.getChildren().add(settingsItem);

        Region sp = new Region();
        VBox.setVgrow(sp, Priority.ALWAYS);
        bar.getChildren().add(sp);

        VBox logoutItem = navItem("logout.png", "logout_dark.png", false);
        logoutItem.setOnMouseClicked(e -> { try { new com.example.userprototype.views.LoginScreen().start(primaryStage); } catch (Exception ex) {} });
        bar.getChildren().add(logoutItem);

        Region bot = new Region(); bot.setPrefHeight(20);
        bar.getChildren().add(bot);

        return bar;
    }

    private VBox navItem(String whiteIcon, String darkIcon, boolean active) {
        VBox outerContainer = new VBox();
        outerContainer.setAlignment(Pos.CENTER);
        outerContainer.setPrefWidth(84);
        outerContainer.setPrefHeight(60);
        outerContainer.setCursor(Cursor.HAND);
        outerContainer.setStyle("-fx-background-color: transparent;");

        ImageView iconView = getIconImageView(active ? darkIcon : whiteIcon, 30); // Adjusted
        outerContainer.getChildren().add(iconView);

        if (!active) {
            outerContainer.setOnMouseEntered(e -> outerContainer.setStyle("-fx-background-color: #262626; -fx-background-radius: 12;"));
            outerContainer.setOnMouseExited(e -> outerContainer.setStyle("-fx-background-color: transparent;"));
        }
        return outerContainer;
    }

    private StackPane buildMainContainer() {
        StackPane canvas = new StackPane();
        canvas.setPadding(new Insets(14, 14, 14, 14));
        canvas.setStyle("-fx-background-color: transparent;");
        HBox.setHgrow(canvas, Priority.ALWAYS);

        VBox mainFrame = buildMainContent();
        canvas.getChildren().add(mainFrame);
        return canvas;
    }

    private VBox buildMainContent() {
        VBox main = new VBox(0);
        main.setPadding(new Insets(36, 46, 36, 46));
        main.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 24; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");
        HBox.setHgrow(main, Priority.ALWAYS);

        HBox headerRow = new HBox(0);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label backBtn = new Label("‹");
        backBtn.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 42px; -fx-font-weight: bold; -fx-text-fill: " + DARK + "; -fx-cursor: hand;");
        backBtn.setOnMouseClicked(e -> new ViewReports(primaryStage).show());

        Label cardTitle = new Label("Rewards Redemption Report");
        cardTitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 32.3px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        HBox.setMargin(cardTitle, new Insets(0, 0, 0, 15));

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        headerRow.getChildren().addAll(backBtn, cardTitle, headerSpacer);
        main.getChildren().add(headerRow);

        Region tableSpacer = new Region(); tableSpacer.setPrefHeight(20);
        main.getChildren().add(tableSpacer);

        // ── Table Header ──────────────────────────────────────────────────────
        HBox tableHeader = new HBox(0);
        tableHeader.setPadding(new Insets(12, 20, 12, 20));
        tableHeader.setStyle("-fx-background-color: #F5F5F5; -fx-background-radius: 12 12 0 0; -fx-border-color: transparent transparent #E0E0E0 transparent; -fx-border-width: 0 0 1 0;");
        tableHeader.getChildren().addAll(
            colHeader("USER (Name / Student ID / Course)", 300),
            colHeader("Rewards Claimed", 220),
            colHeader("Points Deducted", 180),
            colHeader("Status", 150)
        );

        VBox tableBody = new VBox(0);
        tableBody.setStyle("-fx-background-color: white; -fx-background-radius: 0 0 12 12; -fx-border-color: #E0E0E0; -fx-border-radius: 0 0 12 12; -fx-border-width: 1;");

        List<com.example.userprototype.db.DataStore.Transaction> txs =
            com.example.userprototype.db.DataStore.getTransactionsForReport(null, "All Time", "Rewards Redemption Report");
        for (com.example.userprototype.db.DataStore.Transaction t : txs) {
            com.example.userprototype.db.DataStore.Student stu = com.example.userprototype.db.DataStore.getStudent(t.studentId);
            String name = stu != null ? stu.name : t.studentId;
            String course = stu != null && stu.course != null ? stu.course : "N/A";

            HBox row = new HBox(0);
            row.setPadding(new Insets(10, 20, 10, 20));
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-border-color: transparent transparent #F0F0F0 transparent; -fx-border-width: 0 0 1 0;");

            VBox userInfo = new VBox(1);
            userInfo.setPrefWidth(300); userInfo.setMinWidth(300);
            Label nameLbl = new Label(name);
            nameLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #363636;");
            Label idLbl = new Label(t.studentId);
            idLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #777777;");
            Label courseLbl = new Label(course);
            courseLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #777777;");
            userInfo.getChildren().addAll(nameLbl, idLbl, courseLbl);

            // Redeemed item name instead of bottle count
            String itemName = t.activityName != null ? t.activityName.replace("Redeemed - ", "") : "-";
            Label rewardLbl = new Label(itemName);
            rewardLbl.setPrefWidth(220); rewardLbl.setMinWidth(220);
            rewardLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #363636;");

            // Points deducted in red
            Label pointsLbl = new Label(t.points != 0 ? String.format("-%.1f pts", Math.abs(t.points)) : "-");
            pointsLbl.setPrefWidth(180); pointsLbl.setMinWidth(180);
            pointsLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #B05050;");

            // Status: CLAIMED or UNCLAIMED
            String vStatus = t.status != null && "CLAIMED".equalsIgnoreCase(t.status) ? "Claimed" : "Unclaimed";
            Label statusLbl = new Label(vStatus);
            statusLbl.setPadding(new Insets(3, 10, 3, 10));
            String sColor = "Claimed".equals(vStatus) ? "#9ebf63" : "#E67E22";
            statusLbl.setStyle("-fx-background-color: " + sColor + "; -fx-background-radius: 8; -fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: white;");

            row.getChildren().addAll(userInfo, rewardLbl, pointsLbl, statusLbl);
            tableBody.getChildren().add(row);
        }

        VBox tableWrapper = new VBox(tableHeader, tableBody);
        ScrollPane scrollPane = new ScrollPane(tableWrapper);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-hbar-policy: never; -fx-vbar-policy: as-needed;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        main.getChildren().add(scrollPane);



        return main;
    }

    private Label colHeader(String text, double width) {
        Label l = new Label(text);
        l.setPrefWidth(width); l.setMinWidth(width);
        l.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #363636;");
        return l;
    }
}

