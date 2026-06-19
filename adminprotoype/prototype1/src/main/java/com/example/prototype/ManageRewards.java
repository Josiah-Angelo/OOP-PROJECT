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
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ManageRewards extends Application {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final String BG         = "#EAEAEA";
    private static final String SIDEBAR    = "#363636";
    private static final String GREEN      = "#60915c";
    private static final String GREEN_LT   = "#70A26C";
    private static final String DARK       = "#363636";
    private static final String GRAY       = "#777777";
    private static final String WHITE      = "#FFFFFF";

    private static final String COLOR_HIGH = "#60915c";
    private static final String COLOR_MID  = "#D4A373";
    private static final String COLOR_LOW  = "#B03030";
    private static final String COLOR_NONE = "#DCDCDA";

    private static final String SIDEBAR_SELECTED_BG = "#FFFFFF";

    private Stage primaryStage;
    private String activeCategory = "All";

    private static final String[][] REWARDS = {
            {"School Supplies", "Supplies",    "Notebooks, pens, and other school essentials.", "50",  "30", "MID"},
            {"Snack Packs",     "Food",        "Delicious snacks to enjoy anytime.",             "100", "54", "HIGH"},
            {"Eco Tumbler",     "Merchandise", "Stylish Tumbler for your daily hydration.",      "150", "2",  "LOW"},
            {"Gift Certificate","Supplies",    "Get a gift certificate from our partners.",      "200", "10", "LOW"},
            {"School Bag",      "Merchandise", "Durable bag for your daily school needs.",       "300", "23", "MID"},
            {"Wireless Earbuds","Tech",        "High quality earbuds for your devices.",         "500", "0",  "NONE"},
    };

    public ManageRewards() {}
    public ManageRewards(Stage stage) { this.primaryStage = stage; }

    @Override
    public void start(Stage stage) { this.primaryStage = stage; show(); }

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

        Scene scene = new Scene(root, 1024, 750);
        primaryStage.setScene(scene);
        primaryStage.setTitle("EcoBottle — Manage Rewards");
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
        logoContainer.getChildren().add(getIconImageView("logo.png", 40)); // Adjusted
        bar.getChildren().add(logoContainer);

        VBox homeItem = navItem("home.png", "home_dark.png", false);
        homeItem.setOnMouseClicked(e -> new AdminDashboard(primaryStage).show());
        bar.getChildren().add(homeItem);

        VBox personItem = navItem("students.png", "students_dark.png", false);
        personItem.setOnMouseClicked(e -> new ManageStudents(primaryStage).show());
        bar.getChildren().add(personItem);

        VBox rewardsItem = navItem("rewards.png", "rewards_dark.png", true);
        rewardsItem.setId("rewardsNavItem");
        bar.getChildren().add(rewardsItem);

        VBox reportItem = navItem("reports.png", "reports_dark.png", false);
        reportItem.setOnMouseClicked(e -> new ViewReports(primaryStage).show());
        bar.getChildren().add(reportItem);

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

        VBox titleBlock = new VBox(4);
        Label title = new Label("Manage Rewards");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        Label sub = new Label("Add, edit, and manage available rewards");
        sub.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-text-fill: " + GRAY + ";");
        titleBlock.getChildren().addAll(title, sub);

        Region hSp = new Region();
        HBox.setHgrow(hSp, Priority.ALWAYS);

        Button addBtn = new Button("+ Add Reward");
        addBtn.setCursor(Cursor.HAND);
        addBtn.setPrefHeight(46);
        addBtn.setPadding(new Insets(0, 28, 0, 28));

        String addBase  = "-fx-background-color:" + GREEN + "; -fx-background-radius:23; -fx-font-family:'Poppins'; -fx-font-size:19px; -fx-font-weight:bold; -fx-text-fill:white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);";
        String addHover = "-fx-background-color:" + GREEN_LT + "; -fx-background-radius:23; -fx-font-family:'Poppins'; -fx-font-size:19px; -fx-font-weight:bold; -fx-text-fill:white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 10, 0, 0, 4);";
        addBtn.setStyle(addBase);
        addBtn.setOnMouseEntered(e -> addBtn.setStyle(addHover));
        addBtn.setOnMouseExited(e  -> addBtn.setStyle(addBase));

        addBtn.setOnAction(e -> new AddReward(primaryStage).show());

        headerRow.getChildren().addAll(titleBlock, hSp, addBtn);
        main.getChildren().add(headerRow);

        Region g1 = new Region(); g1.setPrefHeight(24);
        main.getChildren().add(g1);

        main.getChildren().add(buildSearchAndFilterRow());

        Region g2 = new Region(); g2.setPrefHeight(20);
        main.getChildren().add(g2);

        ScrollPane gridWrap = new ScrollPane();
        gridWrap.setContent(buildRewardsGrid());
        gridWrap.setFitToWidth(true);
        gridWrap.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-hbar-policy: never; -fx-vbar-policy: as-needed;");
        VBox.setVgrow(gridWrap, Priority.ALWAYS);

        main.getChildren().add(gridWrap);
        return main;
    }

    private HBox buildSearchAndFilterRow() {
        HBox rowContainer = new HBox(12);
        rowContainer.setAlignment(Pos.CENTER_LEFT);

        HBox searchBar = new HBox(12);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(0, 20, 0, 20));
        searchBar.setPrefHeight(44);
        searchBar.setPrefWidth(320);
        searchBar.setStyle("-fx-background-color: #F2F2F4; -fx-background-radius: 22; -fx-border-color: #E2E2E6; -fx-border-radius: 22; -fx-border-width: 1;");

        ImageView searchIcon = getIconImageView("search.png", 22); // Adjusted
        searchBar.getChildren().add(searchIcon);

        TextField field = new TextField();
        field.setPromptText("Search Rewards...");
        field.setStyle("-fx-background-color: transparent; -fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: " + DARK + "; -fx-prompt-text-fill: " + GRAY + "; -fx-padding: 0;");
        HBox.setHgrow(field, Priority.ALWAYS);
        searchBar.getChildren().add(field);

        rowContainer.getChildren().add(searchBar);

        String[] categories = {"All", "Food", "Supplies", "Merchandise", "Tech"};
        for (String cat : categories) {
            rowContainer.getChildren().add(categoryPill(cat, cat.equals(activeCategory)));
        }

        return rowContainer;
    }

    private Button categoryPill(String label, boolean active) {
        Button btn = new Button(label);
        btn.setCursor(Cursor.HAND);
        btn.setPrefHeight(38);
        btn.setPadding(new Insets(0, 20, 0, 20));

        String activeStyle = "-fx-background-color:" + GREEN + "; -fx-background-radius:20; -fx-font-family:'Poppins'; -fx-font-size:15px; -fx-font-weight:bold; -fx-text-fill:white;";
        String normalStyle = "-fx-background-color:#F2F2F4; -fx-background-radius:20; -fx-font-family:'Poppins'; -fx-font-size:15px; -fx-font-weight:bold; -fx-text-fill:" + DARK + "; -fx-border-color:#E2E2E6; -fx-border-radius:20; -fx-border-width:1;";
        String hoverStyle  = "-fx-background-color:#E2E2E6; -fx-background-radius:20; -fx-font-family:'Poppins'; -fx-font-size:15px; -fx-font-weight:bold; -fx-text-fill:" + DARK + ";";

        btn.setStyle(active ? activeStyle : normalStyle);
        btn.setOnMouseEntered(e -> { if (!btn.getText().equals(activeCategory)) btn.setStyle(hoverStyle); });
        btn.setOnMouseExited(e  -> { if (!btn.getText().equals(activeCategory)) btn.setStyle(normalStyle); });
        btn.setOnAction(e -> { activeCategory = label; System.out.println("Category filter: " + label); });
        return btn;
    }

    private GridPane buildRewardsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(20);
        grid.setPadding(new Insets(4, 4, 16, 4));

        ColumnConstraints col = new ColumnConstraints();
        col.setPercentWidth(33.33);
        col.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col, col, col);

        for (int i = 0; i < REWARDS.length; i++) {
            String[] r = REWARDS[i];
            grid.add(rewardCard(r[0], r[1], r[2], r[3], r[4], r[5]), i % 3, i / 3);
        }
        return grid;
    }

    private VBox rewardCard(String name, String category, String desc, String points, String stocks, String stockLevel) {
        VBox card = new VBox(0);
        card.setCursor(Cursor.HAND);

        String cardBase  = "-fx-background-color: " + WHITE + "; -fx-background-radius: 36; -fx-border-color: #E5E5E8; -fx-border-radius: 36; -fx-border-width: 1; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.03), 10, 0, 0, 4);";
        String cardHover = "-fx-background-color: " + WHITE + "; -fx-background-radius: 36; -fx-border-color: " + GREEN + "; -fx-border-radius: 36; -fx-border-width: 1; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 14, 0, 0, 6);";
        card.setStyle(cardBase);
        card.setOnMouseEntered(e -> card.setStyle(cardHover));
        card.setOnMouseExited(e  -> card.setStyle(cardBase));

        StackPane imgArea = new StackPane();
        imgArea.setPrefHeight(140); // Adjusted
        imgArea.setMinHeight(140);
        imgArea.setMaxHeight(140);
        imgArea.setStyle("-fx-background-color: #EFEFED; -fx-background-radius: 36 36 0 0;");

        String assetName = switch (category) {
            case "Food"        -> "food_placeholder.png";
            case "Supplies"    -> "supplies_placeholder.png";
            case "Merchandise" -> "merch_placeholder.png";
            case "Tech"        -> "tech_placeholder.png";
            default            -> "rewards_dark.png";
        };
        ImageView imgView = getIconImageView(assetName, 60); // Adjusted
        imgArea.getChildren().add(imgView);

        VBox body = new VBox(8);
        body.setPadding(new Insets(16));

        HBox nameRow = new HBox(8);
        nameRow.setAlignment(Pos.CENTER_LEFT);

        Label nameLbl = new Label(name);
        nameLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 17.5px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        Button editBtn = new Button();
        editBtn.setCursor(Cursor.HAND);
        editBtn.setPrefSize(40, 40); // Adjusted
        editBtn.setMinSize(40, 40);
        editBtn.setMaxSize(40, 40);
        editBtn.setGraphic(getIconImageView("edit.png", 20)); // Adjusted
        editBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 12;");
        editBtn.setOnMouseEntered(e -> editBtn.setStyle("-fx-background-color: #F2F2F4; -fx-background-radius: 12;"));
        editBtn.setOnMouseExited(e -> editBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 12;"));

        editBtn.setOnAction(e -> {
            EditReward editWindow = new EditReward(primaryStage, name, category, desc, points, stocks);
            editWindow.show();
        });

        Region nameSp = new Region();
        HBox.setHgrow(nameSp, Priority.ALWAYS);

        Label catPill = new Label(category);
        catPill.setPadding(new Insets(4, 10, 4, 10));
        catPill.setStyle("-fx-background-color: #EFEFED; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        nameRow.getChildren().addAll(nameLbl, editBtn, nameSp, catPill);

        Label descLbl = new Label(desc);
        descLbl.setWrapText(true);
        descLbl.setPrefHeight(45);
        descLbl.setMinHeight(45);
        descLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-text-fill: " + GRAY + "; -fx-line-spacing: 1.2;");

        HBox bottomRow = new HBox(0);
        bottomRow.setAlignment(Pos.BOTTOM_LEFT);

        Label pointsLbl = new Label(points + " pts");
        pointsLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 29px; -fx-font-weight: bold; -fx-text-fill: " + GREEN + ";");

        Region ptSp = new Region();
        HBox.setHgrow(ptSp, Priority.ALWAYS);

        VBox rightControls = new VBox(6);
        rightControls.setAlignment(Pos.CENTER_RIGHT);

        HBox stockCounterBox = new HBox(4);
        stockCounterBox.setAlignment(Pos.CENTER_RIGHT);

        Label stockLbl = new Label(stocks + " in stock");
        stockLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-text-fill: " + GRAY + ";");

        Circle statusDot = new Circle(4); // Adjusted
        String dotColor = switch (stockLevel) {
            case "HIGH" -> COLOR_HIGH;
            case "MID"  -> COLOR_MID;
            case "LOW"  -> COLOR_LOW;
            default     -> COLOR_NONE;
        };
        statusDot.setFill(Color.web(dotColor));

        stockCounterBox.getChildren().addAll(stockLbl, statusDot);

        HBox toggleContainer = new HBox(6);
        toggleContainer.setAlignment(Pos.CENTER_RIGHT);
        toggleContainer.setPadding(new Insets(3, 8, 3, 10));
        toggleContainer.setStyle("-fx-background-color: #F2F2F4; -fx-background-radius: 20;");

        Label toggleLbl = new Label("Active");
        toggleLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-text-fill: " + DARK + ";");

        StackPane track = new StackPane();
        track.setPrefSize(32, 18); // Adjusted
        track.setCursor(Cursor.HAND);
        track.setStyle("-fx-background-color: " + GREEN + "; -fx-background-radius: 12;");

        Circle thumb = new Circle(7, Color.WHITE); // Adjusted
        thumb.setTranslateX(7);
        track.getChildren().add(thumb);

        track.setOnMouseClicked(e -> {
            boolean isActive = thumb.getTranslateX() == 7;
            TranslateTransition anim = new TranslateTransition(Duration.millis(120), thumb);
            anim.setToX(isActive ? -7 : 7);
            anim.play();
            track.setStyle("-fx-background-color: " + (isActive ? "#DCDCDA" : GREEN) + "; -fx-background-radius: 12;");
        });

        toggleContainer.getChildren().addAll(toggleLbl, track);

        rightControls.getChildren().addAll(stockCounterBox, toggleContainer);
        bottomRow.getChildren().addAll(pointsLbl, ptSp, rightControls);
        body.getChildren().addAll(nameRow, descLbl, bottomRow);
        card.getChildren().addAll(imgArea, body);

        return card;
    }

    public static void main(String[] args) { launch(args); }
}