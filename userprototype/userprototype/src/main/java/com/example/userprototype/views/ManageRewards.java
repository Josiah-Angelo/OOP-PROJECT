package com.example.userprototype.views;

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

    // â”€â”€ Palette â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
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
    private String searchQuery = "";
    private ScrollPane gridWrap;
    private FlowPane searchAndFilterRow;

    public ManageRewards() {}
    public ManageRewards(Stage stage) { this.primaryStage = stage; }

    @Override
    public void start(Stage stage) { this.primaryStage = stage; show(); }

    public void show() {
        HBox root = new HBox(0);
        root.setStyle("-fx-background-color:" + BG + ";");
        root.setPadding(new Insets(14, 14, 14, 3));

        com.example.userprototype.components.AdminSidebar sidebar = new com.example.userprototype.components.AdminSidebar(primaryStage, "rewardsNavItem");
        StackPane mainContainer = buildMainContainer();

        root.getChildren().addAll(sidebar, mainContainer);

        primaryStage.setTitle("Sprout - Manage Rewards");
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

    private StackPane buildMainContainer() {
        StackPane canvas = new StackPane();
        canvas.setPadding(new Insets(14, 14, 14, 14));
        canvas.setStyle("-fx-background-color: transparent;");

        VBox mainFrame = buildMainContent();
        HBox.setHgrow(canvas, Priority.ALWAYS);
        canvas.getChildren().add(mainFrame);
        return canvas;
    }

    private VBox buildMainContent() {
        VBox main = new VBox(0);
        main.setPadding(new Insets(36, 46, 36, 46));
        main.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 24; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");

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

        HBox clockWidget = com.example.userprototype.components.ClockWidget.create();
        clockWidget.setPadding(new Insets(0, 20, 0, 0));
        headerRow.getChildren().addAll(titleBlock, hSp, clockWidget, addBtn);
        main.getChildren().add(headerRow);

        Region g1 = new Region(); g1.setPrefHeight(24);
        main.getChildren().add(g1);

        searchAndFilterRow = buildSearchAndFilterRow();
        main.getChildren().add(searchAndFilterRow);

        Region g2 = new Region(); g2.setPrefHeight(20);
        main.getChildren().add(g2);

        gridWrap = new ScrollPane();
        gridWrap.setContent(buildRewardsGrid());
        gridWrap.setFitToWidth(true);
        gridWrap.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-hbar-policy: never; -fx-vbar-policy: as-needed;");
        VBox.setVgrow(gridWrap, Priority.ALWAYS);

        main.getChildren().add(gridWrap);
        return main;
    }

    private FlowPane buildSearchAndFilterRow() {
        FlowPane rowContainer = new FlowPane();
        rowContainer.setHgap(12);
        rowContainer.setVgap(12);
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
        field.textProperty().addListener((obs, oldV, newV) -> {
            searchQuery = newV.trim().toLowerCase();
            refreshGrid();
        });
        searchBar.getChildren().add(field);

        rowContainer.getChildren().add(searchBar);

        String[] categories = {"All", "Food", "Supplies", "Merchandise", "Tech", "Others", "Archived"};
        for (String cat : categories) {
            rowContainer.getChildren().add(categoryPill(cat, cat.equals(activeCategory)));
        }

        return rowContainer;
    }

    private void refreshGrid() {
        if (gridWrap != null) {
            gridWrap.setContent(buildRewardsGrid());
        }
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
        btn.setOnAction(e -> { 
            activeCategory = label;
            
            // Update button styles
            for (int i = 1; i < searchAndFilterRow.getChildren().size(); i++) {
                if (searchAndFilterRow.getChildren().get(i) instanceof Button) {
                    Button p = (Button) searchAndFilterRow.getChildren().get(i);
                    boolean isAct = p.getText().equals(activeCategory);
                    p.setStyle(isAct ? activeStyle : normalStyle);
                }
            }
            
            refreshGrid();
        });
        return btn;
    }

    private FlowPane buildRewardsGrid() {
        FlowPane grid = new FlowPane();
        grid.setHgap(16);
        grid.setVgap(20);
        grid.setPadding(new Insets(4, 4, 16, 4));
        grid.setAlignment(Pos.TOP_LEFT);

        java.util.List<com.example.userprototype.db.DataStore.Reward> allRewards = com.example.userprototype.db.DataStore.getRewards();
        
        allRewards.sort((r1, r2) -> {
            boolean r1Archived = r1.isArchived || "Archived".equals(r1.category);
            boolean r2Archived = r2.isArchived || "Archived".equals(r2.category);
            if (r1Archived != r2Archived) return r1Archived ? 1 : -1;
            if (r1.isActive != r2.isActive) return r1.isActive ? -1 : 1;
            return Integer.compare(r1.id, r2.id);
        });

        for (com.example.userprototype.db.DataStore.Reward r : allRewards) {
            boolean isArchivedTab = "Archived".equals(activeCategory);
            boolean rIsArchived = r.isArchived || "Archived".equals(r.category);
            
            if (isArchivedTab && !rIsArchived) continue;
            if (!isArchivedTab && rIsArchived) continue;
            
            if (!isArchivedTab && !"All".equals(activeCategory) && !r.category.equals(activeCategory)) continue;
            
            boolean matchesSearch = searchQuery.isEmpty() || r.name.toLowerCase().contains(searchQuery);
            if (!matchesSearch) continue;
            
            VBox card = rewardCard(r);
            card.setPrefWidth(330);
            card.setMinWidth(330);
            card.setMaxWidth(330);
            grid.getChildren().add(card);
        }
        return grid;
    }

    private VBox rewardCard(com.example.userprototype.db.DataStore.Reward r) {
        String name = r.name;
        String category = r.category;
        String desc = r.description;
        String points = String.valueOf((int)r.pointsRequired);
        String stocks = String.valueOf(r.stock);
        String stockLevel = r.stockStatus;
        boolean initialIsActive = r.isActive;

        VBox card = new VBox(0);
        card.setCursor(Cursor.HAND);

        boolean isArchived = r.isArchived || "Archived".equals(category);

        String cardBase  = "-fx-background-color: " + WHITE + "; -fx-background-radius: 36; -fx-border-color: #E5E5E8; -fx-border-radius: 36; -fx-border-width: 1; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.03), 10, 0, 0, 4);";
        String cardHover = "-fx-background-color: " + WHITE + "; -fx-background-radius: 36; -fx-border-color: " + GREEN + "; -fx-border-radius: 36; -fx-border-width: 1; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 14, 0, 0, 6);";
        card.setStyle(cardBase);
        
        if (isArchived) {
            card.setOpacity(0.5);
        }

        card.setOnMouseEntered(e -> card.setStyle(cardHover));
        card.setOnMouseExited(e  -> card.setStyle(cardBase));

        StackPane imgArea = new StackPane();
        imgArea.setPrefHeight(140); // Adjusted
        imgArea.setMinHeight(140);
        imgArea.setMaxHeight(140);
        imgArea.setStyle("-fx-background-color: #EFEFED; -fx-background-radius: 36 36 0 0;");

        ImageView imgView = null;
        if (r.imagePath != null && !r.imagePath.isEmpty()) {
            try {
                byte[] bytes = java.util.Base64.getDecoder().decode(r.imagePath);
                java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(bytes);
                javafx.scene.image.Image img = new javafx.scene.image.Image(bis);
                imgView = new ImageView(img);
                imgView.setFitWidth(140);
                imgView.setFitHeight(140);
                imgView.setPreserveRatio(true);
            } catch(Exception ex) { }
        }
        if (imgView == null) {
            String assetName = switch (category) {
                case "Food"        -> "food_placeholder.png";
                case "Supplies"    -> "supplies_placeholder.png";
                case "Merchandise" -> "merch_placeholder.png";
                case "Tech"        -> "tech_placeholder.png";
                default            -> "rewards_dark.png";
            };
            imgView = getIconImageView(assetName, 60);
        }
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
            EditReward editWindow = new EditReward(primaryStage, r);
            editWindow.show();
        });

        Button archiveBtn = new Button();
        archiveBtn.setCursor(Cursor.HAND);
        archiveBtn.setPrefSize(40, 40);
        archiveBtn.setMinSize(40, 40);
        archiveBtn.setMaxSize(40, 40);

        javafx.scene.shape.SVGPath archiveIcon = new javafx.scene.shape.SVGPath();
        archiveIcon.setContent("M20.54,5.23C20.83,5.57 21,6.02 21,6.5V19C21,20.1 20.1,21 19,21H5C3.9,21 3,20.1 3,19V6.5C3,6.02 3.17,5.57 3.46,5.23L4.84,3.55C5.12,3.21 5.53,3 6,3H18C18.47,3 18.88,3.21 19.15,3.55L20.54,5.23M5.12,6H18.87L17.93,4.86C17.84,4.74 17.69,4.67 17.53,4.67H6.46C6.31,4.67 6.16,4.74 6.07,4.86L5.12,6M12,17.5L16.5,13H13.5V9.5H10.5V13H7.5L12,17.5M5,19H19V8H5V19Z");
        archiveIcon.setFill(javafx.scene.paint.Color.web("#545454"));
        archiveIcon.setScaleX(0.9);
        archiveIcon.setScaleY(0.9);
        StackPane archiveIconPane = new StackPane(archiveIcon);
        archiveIconPane.setPrefSize(20, 20);

        archiveBtn.setGraphic(archiveIconPane);
        archiveBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 12;");
        archiveBtn.setOnMouseEntered(e -> archiveBtn.setStyle("-fx-background-color: #E2E2E2; -fx-background-radius: 12;"));
        archiveBtn.setOnMouseExited(e -> archiveBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 12;"));
        archiveBtn.setOnAction(e -> {
            com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(
                com.example.userprototype.components.CustomAlert.Type.CONFIRMATION,
                "Archive Reward",
                "Are you sure you want to archive '" + r.name + "'? It will be hidden from available rewards."
            );
            if (alert.showAndWait()) {
                r.isActive = false;
                com.example.userprototype.db.DataStore.updateReward(r);
                com.example.userprototype.db.DataStore.archiveReward(r.id);
                refreshGrid();
            }
        });

        Button unarchiveBtn = new Button("Unarchive");
        unarchiveBtn.setStyle("-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 6 12;");
        unarchiveBtn.setCursor(Cursor.HAND);
        unarchiveBtn.setOnAction(e -> {
            com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(
                com.example.userprototype.components.CustomAlert.Type.CONFIRMATION,
                "Unarchive Reward",
                "Are you sure you want to unarchive '" + r.name + "'?"
            );
            if (alert.showAndWait()) {
                if ("Archived".equals(r.category)) {
                    r.category = "Others";
                }
                r.isActive = true;
                com.example.userprototype.db.DataStore.updateReward(r);
                com.example.userprototype.db.DataStore.unarchiveReward(r.id);
                refreshGrid();
            }
        });

        Region nameSp = new Region();
        HBox.setHgrow(nameSp, Priority.ALWAYS);

        Label catPill = new Label(category);
        catPill.setPadding(new Insets(4, 10, 4, 10));
        catPill.setStyle("-fx-background-color: #EFEFED; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        if (isArchived) {
            nameRow.getChildren().addAll(nameLbl, nameSp, unarchiveBtn);
        } else {
            nameRow.getChildren().addAll(nameLbl, editBtn, archiveBtn, nameSp, catPill);
        }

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

        Circle statusDot = new Circle(4);
        String dotColor;
        if (r.stock < 10) dotColor = COLOR_LOW; // Red
        else if (r.stock < 40) dotColor = "#E67E22"; // Orange
        else if (r.stock < 50) dotColor = "#F1C40F"; // Yellow
        else dotColor = COLOR_HIGH; // Green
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
        track.setStyle("-fx-background-color: " + (initialIsActive ? GREEN : "#DCDCDA") + "; -fx-background-radius: 12;");

        Circle thumb = new Circle(7, Color.WHITE);
        thumb.setTranslateX(initialIsActive ? 7 : -7);
        track.getChildren().add(thumb);

        track.setOnMouseClicked(null);
        track.setDisable(true);
        track.setCursor(javafx.scene.Cursor.DEFAULT);
        
        javafx.scene.control.Tooltip toggleTip = new javafx.scene.control.Tooltip("To change the active status, use the Edit window.");
        javafx.scene.control.Tooltip.install(toggleContainer, toggleTip);

        toggleContainer.getChildren().addAll(toggleLbl, track);

        rightControls.getChildren().addAll(stockCounterBox, toggleContainer);
        bottomRow.getChildren().addAll(pointsLbl, ptSp, rightControls);
        body.getChildren().addAll(nameRow, descLbl, bottomRow);
        card.getChildren().addAll(imgArea, body);

        return card;
    }

    public static void main(String[] args) { launch(args); }
}

