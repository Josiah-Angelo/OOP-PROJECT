package com.example.userprototype.views;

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
    private HBox root;

    public ViewReports() {}
    public ViewReports(Stage stage) { this.primaryStage = stage; }

    @Override
    public void start(Stage stage) { this.primaryStage = stage; show(); }

    public void show() {
        root = new HBox(0);
        root.setStyle("-fx-background-color: " + BG + ";");
        root.setPadding(new Insets(14, 14, 14, 3));

        com.example.userprototype.components.AdminSidebar sidebar = new com.example.userprototype.components.AdminSidebar(primaryStage, "reportsNavItem");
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
        primaryStage.setTitle("Sprout — Reports");
        com.example.userprototype.components.SceneTransitionHelper.applySmoothTransition(primaryStage, root);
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

    // =========================================================================
    //  SIDEBAR
    // =========================================================================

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
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox headerRow = new HBox(titleBlock, spacer, com.example.userprototype.components.ClockWidget.create());
        headerRow.setAlignment(Pos.CENTER_LEFT);
        
        main.getChildren().add(headerRow);

        Region spacer2 = new Region();
        spacer2.setPrefHeight(36);
        main.getChildren().add(spacer2);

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

        cardsGrid.add(createReportCard("Bottles Submission Report", "View detailed reports of\nsubmission bottles.", "bottle.png", "Bottles"), 0, 0);
        cardsGrid.add(createReportCard("Points Summary Report", "View points earned and\nredeemed summary.", "reports.png", "Points"), 1, 0);
        cardsGrid.add(createReportCard("Rewards Redemption Report", "View redeemed rewards\nand details.", "gift.png", "Rewards"), 0, 1);
        cardsGrid.add(createReportCard("Leaderboard Report", "View top recyclers and\nrankings.", "chart.png", "Leaderboard"), 1, 1);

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
        ImageView iconView = getIconImageView(iconFileName, 80);
        
        javafx.scene.effect.Lighting lighting = new javafx.scene.effect.Lighting();
        lighting.setDiffuseConstant(1.0);
        lighting.setSpecularConstant(0.0);
        lighting.setSpecularExponent(0.0);
        lighting.setSurfaceScale(0.0);
        // All icons use grey color
        lighting.setLight(new javafx.scene.effect.Light.Distant(45, 90, javafx.scene.paint.Color.web("#777777")));
        iconView.setEffect(lighting);
        
        upperLayout.getChildren().addAll(textBlock, spacer, iconView);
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

        Runnable genAction = () -> {
            new com.example.userprototype.components.GenerateReportPopup(title, timeline -> {
                javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
                fc.setTitle("Save PDF Report");
                fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
                fc.setInitialFileName(title.replace(" ", "_") + "_" + timeline.replace(" ", "_") + ".pdf");
                java.io.File file = fc.showSaveDialog(primaryStage);
                if (file != null) {
                    try {
                        java.util.List<com.example.userprototype.db.DataStore.Transaction> txs = null;
                        java.util.List<com.example.userprototype.db.DataStore.Student> sts = null;
                        if ("Leaderboard Report".equals(title)) {
                            sts = com.example.userprototype.db.DataStore.getStudents();
                            sts.sort((s1, s2) -> Double.compare(com.example.userprototype.db.DataStore.getStudentPoints(s2.id), com.example.userprototype.db.DataStore.getStudentPoints(s1.id)));
                        } else {
                            txs = com.example.userprototype.db.DataStore.getTransactionsForReport(null, timeline, title);
                        }
                        com.example.userprototype.services.PdfGenerator.generateReport(file.getAbsolutePath(), title, timeline, txs, sts);
                        com.example.userprototype.components.NotificationToast.show(root, com.example.userprototype.components.NotificationToast.Type.BOTTOM_RIGHT, "Report Generated", "Report PDF Generated Successfully!", "badge_icon.png");
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        com.example.userprototype.components.AlertPopup.showError(primaryStage, "Failed to generate PDF.");
                    }
                }
            }).show(primaryStage);
        };

        viewBtn.setOnAction(e -> navAction.run());
        generateBtn.setOnAction(e -> genAction.run());

        operationalRow.getChildren().addAll(viewBtn, generateBtn);
        card.getChildren().add(operationalRow);

        card.setOnMousePressed(e -> { ScaleTransition st = new ScaleTransition(Duration.millis(60), card); st.setToX(0.98); st.setToY(0.98); st.play(); });
        card.setOnMouseReleased(e -> { ScaleTransition st = new ScaleTransition(Duration.millis(60), card); st.setToX(1.0); st.setToY(1.0); st.play(); });

        return card;
    }

    public static void main(String[] args) { launch(args); }
}

