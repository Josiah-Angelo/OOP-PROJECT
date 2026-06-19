package com.example.prototype;

import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ViewReports extends Application {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final String BG         = "#EAEAEA";
    private static final String SIDEBAR    = "#363636";
    private static final String DARK       = "#363636";
    private static final String GREEN      = "#60915c";
    private static final String GRAY       = "#777777";
    private static final String WHITE      = "#FFFFFF";
    private static final String SIDEBAR_SELECTED_BG = "#FFFFFF";

    private Stage primaryStage;

    public ViewReports() {}
    public ViewReports(Stage stage) { this.primaryStage = stage; }

    @Override
    public void start(Stage stage) { this.primaryStage = stage; show(); }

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
        primaryStage.setTitle("EcoBottle — Reports");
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

    // =========================================================================
    //  SIDEBAR
    // =========================================================================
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

    // =========================================================================
    //  MAIN CONTAINER
    // =========================================================================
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

        VBox titleBlock = new VBox(4);
        Label title = new Label("Reports");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        Label sub = new Label("Generate and view system reports.");
        sub.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-text-fill: " + GRAY + ";");
        titleBlock.getChildren().addAll(title, sub);
        main.getChildren().add(titleBlock);

        Region spacer = new Region();
        spacer.setPrefHeight(36);
        main.getChildren().add(spacer);

        ScrollPane scrollContainer = new ScrollPane();
        scrollContainer.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-hbar-policy: never; -fx-vbar-policy: as-needed;");
        scrollContainer.setFitToWidth(true);
        VBox.setVgrow(scrollContainer, Priority.ALWAYS);

        GridPane cardsGrid = new GridPane();
        cardsGrid.setHgap(28);
        cardsGrid.setVgap(28);
        ColumnConstraints col = new ColumnConstraints();
        col.setPercentWidth(50);
        cardsGrid.getColumnConstraints().addAll(col, col);

        cardsGrid.add(createReportCard("Bottles Submission Report", "View detailed reports of\nsubmission bottles.", "bottle_icon.png", "Bottles"), 0, 0);
        cardsGrid.add(createReportCard("Points Summary Report", "View points earned and\nredeemed summary.", "points_icon.png", "Points"), 1, 0);
        cardsGrid.add(createReportCard("Rewards Redemption Report", "View redeemed rewards\nand details.", "gift_icon.png", "Rewards"), 0, 1);
        cardsGrid.add(createReportCard("Leaderboard Report", "View top recyclers and\nrankings.", "leaderboard_icon.png", "Leaderboard"), 1, 1);

        scrollContainer.setContent(cardsGrid);
        main.getChildren().add(scrollContainer);
        return main;
    }

    private VBox createReportCard(String title, String description, String iconFileName, String navigationTarget) {
        VBox card = new VBox(0);
        card.setPadding(new Insets(32, 32, 32, 32));
        card.setStyle("-fx-background-color: #EFEFED; -fx-background-radius: 24; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.04), 12, 0, 0, 4);");

        HBox upperLayout = new HBox(12);
        VBox textBlock = new VBox(10);
        Label cardTitle = new Label(title);
        cardTitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        Label cardDesc = new Label(description);
        cardDesc.setWrapText(true);
        cardDesc.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 21px; -fx-text-fill: " + GRAY + ";");
        textBlock.getChildren().addAll(cardTitle, cardDesc);

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        upperLayout.getChildren().addAll(textBlock, spacer, getIconImageView(iconFileName, 80)); // Adjusted
        card.getChildren().add(upperLayout);

        Region vSpacer = new Region(); vSpacer.setMinHeight(28);
        card.getChildren().add(vSpacer);

        HBox operationalRow = new HBox(16);

        Button viewBtn = new Button("View");
        viewBtn.setCursor(Cursor.HAND);
        viewBtn.setPrefSize(150, 48);
        String viewBase = "-fx-background-color: #D6D6D6; -fx-background-radius: 12; -fx-font-family: 'Poppins'; -fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";";
        String viewHover = "-fx-background-color: " + GREEN + "; -fx-background-radius: 12; -fx-font-family: 'Poppins'; -fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + WHITE + ";";
        viewBtn.setStyle(viewBase);
        viewBtn.setOnMouseEntered(e -> viewBtn.setStyle(viewHover));
        viewBtn.setOnMouseExited(e -> viewBtn.setStyle(viewBase));

        Button generateBtn = new Button("Generate");
        generateBtn.setCursor(Cursor.HAND);
        generateBtn.setPrefSize(160, 48);
        String genBase = "-fx-background-color: " + SIDEBAR + "; -fx-background-radius: 12; -fx-font-family: 'Poppins'; -fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + WHITE + ";";
        String genHover = "-fx-background-color: #4A4A4A; -fx-background-radius: 12; -fx-font-family: 'Poppins'; -fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + WHITE + ";";
        generateBtn.setStyle(genBase);
        generateBtn.setOnMouseEntered(e -> generateBtn.setStyle(genHover));
        generateBtn.setOnMouseExited(e -> generateBtn.setStyle(genBase));

        Runnable navAction = () -> {
            switch (navigationTarget) {
                case "Bottles"    -> new BottlesSubmissionReport(primaryStage).show();
                case "Points"     -> new PointsSummaryReport(primaryStage).show();
                case "Rewards"    -> new RewardsRedemptionReport(primaryStage).show();
                case "Leaderboard"-> new LeaderboardReport(primaryStage).show();
            }
        };

        viewBtn.setOnAction(e -> navAction.run());
        generateBtn.setOnAction(e -> navAction.run());

        operationalRow.getChildren().addAll(viewBtn, generateBtn);
        card.getChildren().add(operationalRow);

        card.setOnMousePressed(e -> { ScaleTransition st = new ScaleTransition(Duration.millis(60), card); st.setToX(0.98); st.setToY(0.98); st.play(); });
        card.setOnMouseReleased(e -> { ScaleTransition st = new ScaleTransition(Duration.millis(60), card); st.setToX(1.0); st.setToY(1.0); st.play(); });

        return card;
    }

    public static void main(String[] args) { launch(args); }
}