package com.example.prototype;

import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;

public class AdminDashboard extends Application {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final String BG             = "#EAEAEA";
    private static final String SIDEBAR        = "#363636";
    private static final String CARD_BG        = "#EFEFED";
    private static final String ICON_BG        = "#333333";
    private static final String GREEN          = "#60915c";
    private static final String GREEN_LT       = "#70A26C";
    private static final String DARK           = "#363636";
    private static final String GRAY           = "#777777";
    private static final String WHITE          = "#FFFFFF";

    private static final String SIDEBAR_SELECTED_BG = "#FFFFFF";

    private Stage primaryStage;
    private String selectedPeriod = "This Month";

    public AdminDashboard() {}
    public AdminDashboard(Stage stage) { this.primaryStage = stage; }

    @Override
    public void start(Stage stage) { this.primaryStage = stage; show(); }

    public void show() {
        HBox root = new HBox(0);
        root.setStyle("-fx-background-color: " + BG + ";");
        root.setPadding(new Insets(14, 14, 14, 3));

        VBox sidebar = buildSidebar();
        StackPane mainContainer = buildMainContainer();

        root.getChildren().addAll(sidebar, mainContainer);

        VBox homeNavItem = (VBox) sidebar.lookup("#homeNavItem");

        if (homeNavItem != null) {
            String connectedStyle =
                    "-fx-background-color: " + SIDEBAR_SELECTED_BG + ";" +
                            "-fx-background-radius: 24px 0px 0px 24px;" +
                            "-fx-min-width: 110px;" +
                            "-fx-max-width: 110px;" +
                            "-fx-pref-width: 110px;" +
                            "-fx-translate-x: 0px;";

            homeNavItem.setStyle(connectedStyle);
            homeNavItem.setViewOrder(-1.0);
        }

        Scene scene = new Scene(root, 1024, 750);
        primaryStage.setScene(scene);
        primaryStage.setTitle("EcoBottle — Admin Dashboard");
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

        bar.setStyle("-fx-background-color: " + SIDEBAR + "; " +
                "-fx-background-radius: 24px;");
        bar.setAlignment(Pos.TOP_CENTER);
        bar.setPadding(new Insets(14, 0, 14, 0));

        VBox logoContainer = new VBox();
        logoContainer.setAlignment(Pos.CENTER);
        logoContainer.setPadding(new Insets(24, 0, 20, 0));
        logoContainer.getChildren().add(getIconImageView("logo.png", 40)); // Increased from 32
        bar.getChildren().add(logoContainer);

        VBox homeItem = navItem("home.png", "home_dark.png", true);
        homeItem.setId("homeNavItem");
        bar.getChildren().add(homeItem);

        VBox personItem = navItem("students.png", "students_dark.png", false);
        personItem.setOnMouseClicked(e -> new ManageStudents(primaryStage).show());
        bar.getChildren().add(personItem);

        VBox rewardsItem = navItem("rewards.png", "rewards_dark.png", false);
        rewardsItem.setOnMouseClicked(e -> new ManageRewards(primaryStage).show());
        bar.getChildren().add(rewardsItem);

        VBox reportsItem = navItem("reports.png", "reports_dark.png", false);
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

        String baseStyle = "-fx-background-color: transparent;";
        outerContainer.setStyle(baseStyle);

        ImageView iconView = getIconImageView(active ? darkIcon : whiteIcon, 30); // Increased from 24
        outerContainer.getChildren().add(iconView);

        if (!active) {
            outerContainer.setOnMouseEntered(e -> outerContainer.setStyle("-fx-background-color: #262626; -fx-background-radius: 12;"));
            outerContainer.setOnMouseExited(e  -> outerContainer.setStyle(baseStyle));

            outerContainer.setOnMousePressed(e -> {
                outerContainer.setStyle("-fx-background-color: #1A1A1A; -fx-background-radius: 12;");
                iconView.setImage(getIconImageView(darkIcon, 30).getImage());
            });
            outerContainer.setOnMouseReleased(e -> {
                outerContainer.setStyle("-fx-background-color: #262626; -fx-background-radius: 12;");
                iconView.setImage(getIconImageView(whiteIcon, 30).getImage());
            });
        }
        return outerContainer;
    }

    private StackPane buildMainContainer() {
        StackPane canvas = new StackPane();
        canvas.setPadding(new Insets(14, 14, 14, 14));
        canvas.setStyle("-fx-background-color: transparent;");

        VBox mainFrame = new VBox(0);
        mainFrame.setPadding(new Insets(36, 46, 36, 46));
        mainFrame.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 24; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");
        HBox.setHgrow(mainFrame, Priority.ALWAYS);

        mainFrame.getChildren().add(buildHeader());

        Region g1 = new Region(); g1.setPrefHeight(16);
        mainFrame.getChildren().add(g1);

        HBox dropRow = new HBox();
        dropRow.setAlignment(Pos.CENTER_RIGHT);
        dropRow.getChildren().add(buildPeriodDropdown());
        mainFrame.getChildren().add(dropRow);

        Region g2 = new Region(); g2.setPrefHeight(16);
        mainFrame.getChildren().add(g2);

        mainFrame.getChildren().add(buildStatRow());

        Region g3 = new Region(); g3.setPrefHeight(40);
        mainFrame.getChildren().add(g3);

        mainFrame.getChildren().add(buildActionButtons());

        canvas.getChildren().add(mainFrame);
        return canvas;
    }

    private VBox buildHeader() {
        VBox box = new VBox(4);
        Label title = new Label("Admin Dashboard");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        Label sub = new Label("Overview of Sprout program activities");
        sub.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-text-fill: " + GRAY + ";");

        box.getChildren().addAll(title, sub);
        return box;
    }

    private Pane buildPeriodDropdown() {
        HBox selectBtn = new HBox(10);
        selectBtn.setAlignment(Pos.CENTER_LEFT);
        selectBtn.setPadding(new Insets(0, 20, 0, 20));
        selectBtn.setPrefSize(185, 44);
        selectBtn.setCursor(Cursor.HAND);
        selectBtn.setStyle("-fx-background-color: " + GREEN + "; -fx-background-radius: 12;");

        Label selectedText = new Label(selectedPeriod);
        selectedText.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        ImageView arrowIcon = getIconImageView("chevron_down.png", 18); // Increased from 14

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        selectBtn.getChildren().addAll(selectedText, spacer, arrowIcon);

        String[] periods = {"This Week", "This Month", "This Quarter", "This Year", "All Time"};

        Popup dropDownPopup = new Popup();
        dropDownPopup.setAutoHide(true);

        VBox listContainer = new VBox(0);
        listContainer.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 4); " +
                "-fx-border-color: #E2E2E2; -fx-border-width: 1; -fx-border-radius: 12;");
        listContainer.prefWidthProperty().bind(selectBtn.widthProperty());

        for (String option : periods) {
            HBox itemRow = new HBox();
            itemRow.setAlignment(Pos.CENTER_LEFT);
            itemRow.setPadding(new Insets(10, 20, 10, 20));
            itemRow.setCursor(Cursor.HAND);
            itemRow.setStyle("-fx-background-color: transparent;");

            Label itemLabel = new Label(option);
            itemLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 16px; -fx-text-fill: " + DARK + ";");
            itemRow.getChildren().add(itemLabel);

            itemRow.setOnMouseEntered(e -> {
                itemRow.setStyle("-fx-background-color: " + GREEN + ";");
                itemLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 16px; -fx-text-fill: " + WHITE + ";");
            });
            itemRow.setOnMouseExited(e -> {
                itemRow.setStyle("-fx-background-color: transparent;");
                itemLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 16px; -fx-text-fill: " + DARK + ";");
            });

            itemRow.setOnMouseClicked(e -> {
                selectedPeriod = option;
                selectedText.setText(option);
                dropDownPopup.hide();
            });

            listContainer.getChildren().add(itemRow);
        }

        dropDownPopup.getContent().add(listContainer);

        selectBtn.setOnMouseEntered(e -> selectBtn.setStyle("-fx-background-color: " + GREEN_LT + "; -fx-background-radius: 12;"));
        selectBtn.setOnMouseExited(e -> selectBtn.setStyle("-fx-background-color: " + GREEN + "; -fx-background-radius: 12;"));

        selectBtn.setOnMouseClicked(e -> {
            if (dropDownPopup.isShowing()) {
                dropDownPopup.hide();
            } else {
                double posX = selectBtn.localToScreen(selectBtn.getBoundsInLocal()).getMinX();
                double posY = selectBtn.localToScreen(selectBtn.getBoundsInLocal()).getMaxY() + 4;
                dropDownPopup.show(selectBtn.getScene().getWindow(), posX, posY);
            }
        });

        return selectBtn;
    }

    private HBox buildStatRow() {
        HBox row = new HBox(24);
        row.setAlignment(Pos.CENTER);
        row.getChildren().addAll(
                statCard("students.png",    "trend_up.png", "2000", "Total Students", " +20 from today", 15, 17),
                statCard("bottle_dark.png", "trend_up.png", "4832", "Total Bottles Submitted", " +20 from today", 17, 15),
                statCard("rewards.png",     "trend_down.png", "341", "Total Rewards Redeemed", " +8 this week", 17, 15)
        );
        return row;
    }

    private VBox statCard(String iconFile, String trendFile, String number, String label, String sub, int labelSize, int subSize) {
        VBox card = new VBox(2);
        card.setPadding(new Insets(20, 24, 20, 24));
        card.setPrefWidth(280);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 24; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.04), 12, 0, 0, 4);");

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);

        StackPane circularBadge = new StackPane();
        circularBadge.setPrefSize(50, 50); circularBadge.setMinWidth(50); circularBadge.setMaxWidth(50); // Increased from 40
        circularBadge.setStyle("-fx-background-color: " + ICON_BG + "; -fx-background-radius: 25;"); // Radius 25 (half of 50)

        ImageView cardIcon = getIconImageView(iconFile, 30); // Increased from 22
        circularBadge.getChildren().add(cardIcon);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        ImageView trendIcon = getIconImageView(trendFile, 24); // Increased from 18
        topRow.getChildren().addAll(circularBadge, spacer, trendIcon);

        Label numLbl = new Label(number);
        numLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 78px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        Label nameLbl = new Label(label);
        nameLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: " + labelSize + "px; -fx-font-weight: bold; -fx-text-fill: #444444;");

        Label subLbl = new Label(sub);
        subLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: " + subSize + "px; -fx-font-style: italic; -fx-text-fill: " + GRAY + ";");

        card.getChildren().addAll(topRow, numLbl, nameLbl, subLbl);
        return card;
    }

    private VBox buildActionButtons() {
        VBox layoutStack = new VBox(20);
        layoutStack.setAlignment(Pos.CENTER);

        HBox row1 = new HBox(24);
        row1.setAlignment(Pos.CENTER);

        HBox studentBtn = actionBtn("students.png", "Manage Student", "View, edit, and manage student accounts");
        HBox rewardsBtn = actionBtn("rewards.png",  "Manage Rewards", "Add, edit, and remove reward items");

        row1.getChildren().addAll(studentBtn, rewardsBtn);

        HBox row2 = new HBox();
        row2.setAlignment(Pos.CENTER);
        HBox viewReports = actionBtn("reports.png", "View reports", "Generate and export program reports");
        row2.getChildren().add(viewReports);

        layoutStack.getChildren().addAll(row1, row2);
        return layoutStack;
    }

    private HBox actionBtn(String iconFile, String title, String desc) {
        HBox btn = new HBox(16);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(18, 24, 18, 24));
        btn.setPrefWidth(360);
        btn.setCursor(Cursor.HAND);

        String blackBase  = "-fx-background-color: " + SIDEBAR + "; -fx-background-radius: 20;";
        String greenHover = "-fx-background-color: " + GREEN + "; -fx-background-radius: 20;";

        btn.setStyle(blackBase);

        StackPane iconBadge = new StackPane();
        iconBadge.setPrefSize(50, 50); iconBadge.setMinSize(50, 50); iconBadge.setMaxSize(50, 50); // Increased from 40
        iconBadge.setStyle("-fx-background-color: rgba(255, 255, 255, 0.2); -fx-background-radius: 25;"); // Radius 25

        ImageView iconView = getIconImageView(iconFile, 30); // Increased from 22
        iconBadge.getChildren().add(iconView);

        VBox textBlock = new VBox(1);
        Label t = new Label(title);
        t.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label d = new Label(desc);
        d.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-text-fill: rgba(255,255,255,0.8);");
        d.setWrapText(true);
        textBlock.getChildren().addAll(t, d);

        btn.getChildren().addAll(iconBadge, textBlock);

        btn.setOnMouseEntered(e -> btn.setStyle(greenHover));
        btn.setOnMouseExited(e  -> btn.setStyle(blackBase));

        btn.setOnMousePressed(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(60), btn);
            st.setToX(0.97); st.setToY(0.97); st.play();
        });
        btn.setOnMouseReleased(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(60), btn);
            st.setToX(1.0); st.setToY(1.0); st.play();
        });

        btn.setOnMouseClicked(e -> {
            switch (title) {
                case "Manage Student" -> new ManageStudents(primaryStage).show();
                case "Manage Rewards" -> new ManageRewards(primaryStage).show();
                case "View reports"   -> new ViewReports(primaryStage).show();
            }
        });

        return btn;
    }

    public static void main(String[] args) { launch(args); }
}