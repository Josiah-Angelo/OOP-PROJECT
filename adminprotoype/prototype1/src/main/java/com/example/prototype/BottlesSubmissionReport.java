package com.example.prototype;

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
import javafx.stage.Stage;
import javafx.util.Duration;

public class BottlesSubmissionReport {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final String BG         = "#EAEAEA";
    private static final String SIDEBAR    = "#363636";
    private static final String DARK       = "#363636";
    private static final String GREEN      = "#60915c";
    private static final String WHITE      = "#FFFFFF";
    private static final String SIDEBAR_SELECTED_BG = "#FFFFFF";

    private final Stage primaryStage;

    public BottlesSubmissionReport(Stage stage) {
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

        Scene scene = new Scene(root, 1024, 750);
        primaryStage.setScene(scene);
        primaryStage.setTitle("EcoBottle — Bottles Submission Report");
        primaryStage.show();
    }

    private ImageView getIconImageView(String imageName, double size) {
        try {
            String path = getClass().getResource("/com/example/prototype/icons/" + imageName).toExternalForm();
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
        bar.setPrefWidth(74); bar.setMinWidth(74); bar.setMaxWidth(74);
        bar.setStyle("-fx-background-color: " + SIDEBAR + "; -fx-background-radius: 24px;");
        bar.setAlignment(Pos.TOP_CENTER);
        bar.setPadding(new Insets(14, 0, 14, 0));

        VBox logoContainer = new VBox();
        logoContainer.setAlignment(Pos.CENTER);
        logoContainer.setPadding(new Insets(24, 0, 20, 0));
        logoContainer.getChildren().add(getIconImageView("logo.png", 40)); // Adjusted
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
        bar.getChildren().add(settingsItem);

        Region sp = new Region();
        VBox.setVgrow(sp, Priority.ALWAYS);
        bar.getChildren().add(sp);

        VBox logoutItem = navItem("logout.png", "logout_dark.png", false);
        bar.getChildren().add(logoutItem);

        Region bot = new Region(); bot.setPrefHeight(20);
        bar.getChildren().add(bot);

        return bar;
    }

    private VBox navItem(String whiteIcon, String darkIcon, boolean active) {
        VBox outerContainer = new VBox();
        outerContainer.setAlignment(Pos.CENTER);
        outerContainer.setPrefWidth(74);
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

        Label cardTitle = new Label("Bottles Submission Report");
        cardTitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 32.3px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        ImageView graphicView = getIconImageView("bottle_icon.png", 80); // Adjusted

        headerRow.getChildren().addAll(cardTitle, headerSpacer, graphicView);
        main.getChildren().add(headerRow);

        Region middleContentSpacer = new Region();
        VBox.setVgrow(middleContentSpacer, Priority.ALWAYS);
        main.getChildren().add(middleContentSpacer);

        HBox actionRow = new HBox(0);
        actionRow.setAlignment(Pos.CENTER_RIGHT);

        Button generateBtn = new Button("Generate");
        generateBtn.setCursor(Cursor.HAND);
        generateBtn.setPrefSize(160, 48);

        String genBase  = "-fx-background-color: " + SIDEBAR + "; -fx-background-radius: 12; -fx-font-family: 'Poppins'; -fx-font-size: 20.9px; -fx-font-weight: bold; -fx-text-fill: " + WHITE + ";";
        String genHover = "-fx-background-color: " + GREEN + "; -fx-background-radius: 12; -fx-font-family: 'Poppins'; -fx-font-size: 20.9px; -fx-font-weight: bold; -fx-text-fill: " + WHITE + ";";

        generateBtn.setStyle(genBase);
        generateBtn.setOnMouseEntered(e -> generateBtn.setStyle(genHover));
        generateBtn.setOnMouseExited(e -> generateBtn.setStyle(genBase));

        generateBtn.setOnMousePressed(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(60), generateBtn);
            st.setToX(0.96); st.setToY(0.96); st.play();
        });
        generateBtn.setOnMouseReleased(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(60), generateBtn);
            st.setToX(1.0); st.setToY(1.0); st.play();
        });
        generateBtn.setOnAction(e -> System.out.println("Generating Report Process Launched..."));

        actionRow.getChildren().add(generateBtn);
        main.getChildren().add(actionRow);

        return main;
    }
}