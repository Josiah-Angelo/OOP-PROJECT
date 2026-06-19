package com.example.prototype;

import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class EditReward extends Application {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final String BG         = "#EAEAEA";
    private static final String SIDEBAR    = "#363636";
    private static final String GREEN      = "#60915c";
    private static final String DARK       = "#363636";
    private static final String GRAY       = "#777777";
    private static final String WHITE      = "#FFFFFF";
    private static final String SIDEBAR_SELECTED_BG = "#FFFFFF";

    private Stage primaryStage;

    private TextField nameInput;
    private ComboBox<String> catInput;
    private TextArea descInput;
    private TextField pointsInput;
    private TextField stockInput;
    private Label stockStatusDotLabel;
    private Circle statusDot;
    private StackPane track;
    private Circle thumb;
    private boolean isActive = true;

    private String rewardName;
    private String rewardCategory;
    private String rewardDesc;
    private String rewardPoints;
    private String rewardStocks;

    public EditReward() {
        this.rewardName = "School Supplies";
        this.rewardCategory = "Supplies";
        this.rewardDesc = "Notebooks, pens, and other school essentials.";
        this.rewardPoints = "50";
        this.rewardStocks = "30";
    }

    public EditReward(Stage stage, String name, String category, String desc, String points, String stocks) {
        this.primaryStage = stage;
        this.rewardName = name;
        this.rewardCategory = category;
        this.rewardDesc = desc;
        this.rewardPoints = points;
        this.rewardStocks = stocks;
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        show();
    }

    public void show() {
        HBox root = new HBox(0);
        root.setStyle("-fx-background-color:" + BG + ";");
        root.setPadding(new Insets(14, 14, 14, 3));

        VBox sidebar = buildSidebar();
        StackPane mainContainer = buildMainContainer();

        root.getChildren().addAll(sidebar, mainContainer);

        VBox rewardsNavItem = (VBox) sidebar.lookup("#rewardsNavItem");
        if (rewardsNavItem != null) {
            String connectedStyle =
                    "-fx-background-color: " + SIDEBAR_SELECTED_BG + ";" +
                            "-fx-background-radius: 24px 0px 0px 24px;" +
                            "-fx-min-width: 110px;" +
                            "-fx-max-width: 110px;" +
                            "-fx-pref-width: 110px;" +
                            "-fx-translate-x: 0px;";
            rewardsNavItem.setStyle(connectedStyle);
            rewardsNavItem.setViewOrder(-1.0);
        }

        Scene scene = new Scene(root, 1024, 768);
        primaryStage.setScene(scene);
        primaryStage.setTitle("EcoBottle — Edit Reward");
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
        homeItem.setOnMouseClicked(e -> { AdminDashboard dash = new AdminDashboard(primaryStage); dash.show(); });
        bar.getChildren().add(homeItem);

        VBox personItem = navItem("students.png", "students_dark.png", false);
        personItem.setOnMouseClicked(e -> { ManageStudents ms = new ManageStudents(primaryStage); ms.show(); });
        bar.getChildren().add(personItem);

        VBox rewardsItem = navItem("rewards.png", "rewards_dark.png", true);
        rewardsItem.setId("rewardsNavItem");
        bar.getChildren().add(rewardsItem);

        VBox reportsItem = navItem("reports.png", "reports_dark.png", false);
        reportsItem.setOnMouseClicked(e -> { ViewReports vr = new ViewReports(primaryStage); vr.show(); });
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

        ImageView iconView = getIconImageView(active ? darkIcon : whiteIcon, 30); // Adjusted
        outerContainer.getChildren().add(iconView);

        if (!active) {
            outerContainer.setOnMouseEntered(e -> outerContainer.setStyle("-fx-background-color: #262626; -fx-background-radius: 12; -fx-margin: 0 4 0 4;"));
            outerContainer.setOnMouseExited(e  -> outerContainer.setStyle(baseStyle));
            outerContainer.setOnMousePressed(e -> {
                outerContainer.setStyle("-fx-background-color: #1A1A1A; -fx-background-radius: 12; -fx-margin: 0 4 0 4;");
                iconView.setImage(getIconImageView(darkIcon, 30).getImage());
            });
            outerContainer.setOnMouseReleased(e -> {
                outerContainer.setStyle("-fx-background-color: #262626; -fx-background-radius: 12; -fx-margin: 0 4 0 4;");
                iconView.setImage(getIconImageView(whiteIcon, 30).getImage());
            });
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

        VBox mainFrame = new VBox(0);
        mainFrame.setPadding(new Insets(30, 40, 30, 40));
        mainFrame.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 24; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");

        HBox headerRow = new HBox(0);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBlock = new VBox(4);
        Label title = new Label("Manage Rewards");
        title.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        Label sub = new Label("Add, edit, and manage available rewards");
        sub.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 22px; -fx-text-fill: " + GRAY + ";");
        titleBlock.getChildren().addAll(title, sub);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button addRewardsBtn = new Button("+ Add Rewards");
        addRewardsBtn.setStyle("-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 12 24 12 24;");
        addRewardsBtn.setCursor(Cursor.HAND);
        headerRow.getChildren().addAll(titleBlock, headerSpacer, addRewardsBtn);
        mainFrame.getChildren().add(headerRow);

        Region corePaddingGap = new Region();
        corePaddingGap.setPrefHeight(30);
        mainFrame.getChildren().add(corePaddingGap);

        VBox cardWorkspaceWrapper = new VBox();
        cardWorkspaceWrapper.setAlignment(Pos.CENTER);
        VBox.setVgrow(cardWorkspaceWrapper, Priority.ALWAYS);

        VBox interactiveCard = buildInteractiveFormCard();
        cardWorkspaceWrapper.getChildren().add(interactiveCard);
        mainFrame.getChildren().add(cardWorkspaceWrapper);

        HBox actionButtonTray = new HBox(14);
        actionButtonTray.setAlignment(Pos.CENTER_RIGHT);
        actionButtonTray.setPadding(new Insets(20, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setCursor(Cursor.HAND);
        cancelBtn.setPrefHeight(44); cancelBtn.setPadding(new Insets(0, 28, 0, 28));
        cancelBtn.setStyle("-fx-background-color: #F2F2F4; -fx-background-radius: 20; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + GRAY + ";");
        cancelBtn.setOnAction(e -> new ManageRewards(primaryStage).show());

        Button saveBtn = new Button("Save Changes");
        saveBtn.setCursor(Cursor.HAND);
        saveBtn.setPrefHeight(44); saveBtn.setPadding(new Insets(0, 36, 0, 36));
        saveBtn.setStyle("-fx-background-color: " + GREEN + "; -fx-background-radius: 20; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");
        saveBtn.setOnAction(e -> {
            System.out.println("Committed catalog adjustments safely: " + nameInput.getText());
            new ManageRewards(primaryStage).show();
        });

        actionButtonTray.getChildren().addAll(cancelBtn, saveBtn);
        mainFrame.getChildren().add(actionButtonTray);

        canvas.getChildren().add(mainFrame);
        return canvas;
    }

    private VBox buildInteractiveFormCard() {
        VBox card = new VBox(0);
        card.setMinWidth(500);
        card.setMaxWidth(540);
        card.setStyle("-fx-background-color: " + WHITE + "; -fx-background-radius: 32; -fx-border-color: #E2E2E6; -fx-border-radius: 32; -fx-border-width: 1; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.04), 15, 0, 0, 6);");

        StackPane graphicBanner = new StackPane();
        graphicBanner.setPrefHeight(210);
        graphicBanner.setStyle("-fx-background-color: #DCECF7; -fx-background-radius: 32 32 0 0;");

        Button addImageBtn = new Button("+ Add Image");
        addImageBtn.setCursor(Cursor.HAND);
        addImageBtn.setStyle("-fx-background-color: " + WHITE + "; -fx-text-fill: " + DARK + "; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 10 20 10 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);");
        addImageBtn.setOnAction(e -> System.out.println("Triggered localized media asset file chooser portal process..."));
        graphicBanner.getChildren().add(addImageBtn);
        StackPane.setAlignment(addImageBtn, Pos.CENTER);

        VBox body = new VBox(14);
        body.setPadding(new Insets(22, 24, 22, 24));

        HBox headerInputsRow = new HBox(10);
        headerInputsRow.setAlignment(Pos.CENTER_LEFT);

        HBox nameInputWrapper = new HBox(6);
        nameInputWrapper.setAlignment(Pos.CENTER_LEFT);
        nameInputWrapper.setStyle("-fx-border-color: #E2E2E6; -fx-border-radius: 14; -fx-padding: 5 12 5 12;");
        nameInput = new TextField(rewardName);
        nameInput.setStyle("-fx-background-color: transparent; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + DARK + "; -fx-padding: 0;");
        nameInput.setPrefWidth(230);
        ImageView editIcon = getIconImageView("edit_pen.png", 20); // Adjusted
        nameInputWrapper.getChildren().addAll(nameInput, editIcon);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        catInput = new ComboBox<>();
        catInput.getItems().addAll("Food", "Supplies", "Merchandise", "Tech");
        catInput.setValue(rewardCategory);
        catInput.setStyle("-fx-background-color: #EFEFED; -fx-background-radius: 18; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + DARK + "; -fx-padding: 5 12 5 12;");
        headerInputsRow.getChildren().addAll(nameInputWrapper, headerSpacer, catInput);

        descInput = new TextArea(rewardDesc);
        descInput.setWrapText(true);
        descInput.setPrefHeight(60);
        descInput.setStyle("-fx-control-inner-background: transparent; -fx-background-color: transparent; -fx-viewport-background: transparent; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 14px; -fx-text-fill: " + GRAY + "; -fx-border-color: #E2E2E6; -fx-border-radius: 14; -fx-padding: 7;");

        HBox bottomControllerRow = new HBox(0);
        bottomControllerRow.setAlignment(Pos.CENTER_LEFT);

        HBox pointsInputWrapper = new HBox(8);
        pointsInputWrapper.setAlignment(Pos.CENTER_LEFT);
        pointsInput = new TextField(rewardPoints);
        pointsInput.setPrefWidth(88);
        pointsInput.setPrefHeight(80);
        pointsInput.setStyle("-fx-background-color: transparent; -fx-border-color: #E2E2E6; -fx-border-radius: 13; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 42px; -fx-font-weight: bold; -fx-text-fill: " + GREEN + "; -fx-padding: 2 5 2 5; -fx-alignment: center;");
        Label ptsLabel = new Label("pts");
        ptsLabel.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: " + GRAY + ";");
        pointsInputWrapper.getChildren().addAll(pointsInput, ptsLabel);

        Region bottomSpacerRow = new Region();
        HBox.setHgrow(bottomSpacerRow, Priority.ALWAYS);

        VBox utilityRightStack = new VBox(10);
        utilityRightStack.setAlignment(Pos.CENTER_RIGHT);

        HBox stockConfigBox = new HBox(6);
        stockConfigBox.setAlignment(Pos.CENTER_RIGHT);

        stockInput = new TextField(rewardStocks);
        stockInput.setPrefWidth(46);
        stockInput.setStyle("-fx-background-color: transparent; -fx-border-color: #E2E2E6; -fx-border-radius: 9; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: " + DARK + "; -fx-alignment: center; -fx-padding: 2;");

        Label stockStaticLabel = new Label("in stock");
        stockStaticLabel.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: " + GRAY + ";");

        stockStatusDotLabel = new Label("•");
        statusDot = new Circle(4);

        stockConfigBox.getChildren().addAll(stockInput, stockStaticLabel, statusDot, stockStatusDotLabel);

        stockInput.textProperty().addListener((observable, oldValue, newValue) -> evaluateInventoryThresholds(newValue));
        evaluateInventoryThresholds(rewardStocks);

        HBox statusToggleSwitch = new HBox(7);
        statusToggleSwitch.setAlignment(Pos.CENTER_RIGHT);
        statusToggleSwitch.setCursor(Cursor.HAND);
        statusToggleSwitch.setPadding(new Insets(5, 10, 5, 12));
        statusToggleSwitch.setStyle("-fx-background-color: #F2F2F4; -fx-background-radius: 18;");

        Label toggleStatusLabel = new Label("Active");
        toggleStatusLabel.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: " + DARK + ";");

        track = new StackPane();
        track.setPrefSize(32, 18);
        track.setStyle("-fx-background-color: " + GREEN + "; -fx-background-radius: 9;");
        thumb = new Circle(6.5, Color.WHITE);
        thumb.setTranslateX(6);
        track.getChildren().add(thumb);
        statusToggleSwitch.getChildren().addAll(toggleStatusLabel, track);
        statusToggleSwitch.setOnMouseClicked(e -> toggleRewardState());

        utilityRightStack.getChildren().addAll(stockConfigBox, statusToggleSwitch);
        bottomControllerRow.getChildren().addAll(pointsInputWrapper, bottomSpacerRow, utilityRightStack);

        body.getChildren().addAll(headerInputsRow, descInput, bottomControllerRow);
        card.getChildren().addAll(graphicBanner, body);

        return card;
    }

    private void evaluateInventoryThresholds(String value) {
        try {
            int quantity = Integer.parseInt(value.trim());
            if (quantity < 15) {
                stockStatusDotLabel.setText("Low");
                stockStatusDotLabel.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: #C15C5C; -fx-font-weight: bold;");
                statusDot.setFill(Color.web("#C15C5C"));
            } else if (quantity < 50) {
                stockStatusDotLabel.setText("Mid");
                stockStatusDotLabel.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: #D4A373; -fx-font-weight: bold;");
                statusDot.setFill(Color.web("#D4A373"));
            } else {
                stockStatusDotLabel.setText("High");
                stockStatusDotLabel.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: #60915c; -fx-font-weight: bold;");
                statusDot.setFill(Color.web("#60915c"));
            }
        } catch (NumberFormatException e) {
            stockStatusDotLabel.setText("N/A");
            stockStatusDotLabel.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: " + GRAY + ";");
            statusDot.setFill(Color.web(GRAY));
        }
    }

    private void toggleRewardState() {
        isActive = !isActive;
        TranslateTransition anim = new TranslateTransition(Duration.millis(120), thumb);
        if (isActive) {
            track.setStyle("-fx-background-color: " + GREEN + "; -fx-background-radius: 9;");
            anim.setToX(6);
        } else {
            track.setStyle("-fx-background-color: #CCCCD0; -fx-background-radius: 9;");
            anim.setToX(-6);
        }
        anim.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}