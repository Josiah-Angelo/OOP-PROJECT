package com.example.userprototype.views;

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

public class AddReward extends Application {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final String BG                  = "#EAEAEA";
    private static final String SIDEBAR             = "#363636";
    private static final String GREEN               = "#60915c";
    private static final String DARK                = "#363636";
    private static final String GRAY                = "#777777";
    private static final String WHITE               = "#FFFFFF";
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
    private String pendingBase64Image = null;

    public AddReward() {}

    public AddReward(Stage stage) {
        this.primaryStage = stage;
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

        com.example.userprototype.components.AdminSidebar sidebar = new com.example.userprototype.components.AdminSidebar(primaryStage, "rewardsNavItem");
        sidebar.setUnsavedGuard(() -> hasUnsavedChanges());
        StackPane mainContainer = buildMainContainer();

        root.getChildren().addAll(sidebar, mainContainer);

        double width = primaryStage.getScene() != null ? primaryStage.getScene().getWidth() : 1280;
        double height = primaryStage.getScene() != null ? primaryStage.getScene().getHeight() : 800;
        Scene scene = new Scene(root, width, height);
        primaryStage.setScene(scene);
        com.example.userprototype.components.AppConfig.applyWindowSettings(primaryStage);
        primaryStage.setTitle("Sprout — Add New Reward");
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

    // =========================================================================
    //  SIDEBAR
    // =========================================================================
    private boolean hasUnsavedChanges() {
        if (nameInput != null && !nameInput.getText().isEmpty()) return true;
        if (catInput != null && catInput.getValue() != null && !catInput.getValue().equals("Merchandise")) return true;
        if (descInput != null && !descInput.getText().isEmpty()) return true;
        if (stockInput != null && !stockInput.getText().equals("0")) return true;
        if (pointsInput != null && !pointsInput.getText().equals("0")) return true;
        if (pendingBase64Image != null) return true;
        return false;
    }

    // =========================================================================
    //  MAIN CONTAINER CANVAS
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
        addRewardsBtn.setDisable(true);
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
        cancelBtn.setOnAction(e -> {
            if (hasUnsavedChanges()) {
                com.example.userprototype.components.CustomAlert confirm = new com.example.userprototype.components.CustomAlert(
                    com.example.userprototype.components.CustomAlert.Type.CONFIRMATION, 
                    "Unsaved Changes", 
                    "You have unsaved changes. Are you sure you want to leave?");
                if (!confirm.showAndWait()) {
                    return;
                }
            }
            new ManageRewards(primaryStage).show();
        });

        Button saveBtn = new Button("Add Reward");
        saveBtn.setCursor(Cursor.HAND);
        saveBtn.setPrefHeight(44); saveBtn.setPadding(new Insets(0, 36, 0, 36));
        saveBtn.setStyle("-fx-background-color: " + GREEN + "; -fx-background-radius: 20; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");
        saveBtn.setOnAction(e -> {
            String name = nameInput.getText() != null ? nameInput.getText().trim() : "";
            if (name.isEmpty()) {
                com.example.userprototype.components.AlertPopup.showWarning(primaryStage, "Please enter a reward name.");
                return;
            }
            if (catInput.getValue() == null) {
                com.example.userprototype.components.AlertPopup.showWarning(primaryStage, "Please select a category.");
                return;
            }
            if (descInput.getText() == null || descInput.getText().trim().isEmpty()) {
                com.example.userprototype.components.AlertPopup.showWarning(primaryStage, "Please enter a description.");
                return;
            }
            
            int stk = 0;
            double pts = 0;
            try { 
                stk = Integer.parseInt(stockInput.getText()); 
                if (stk < 0) throw new NumberFormatException();
            } catch(Exception ex) {
                com.example.userprototype.components.AlertPopup.showWarning(primaryStage, "Please enter a valid stock amount.");
                return;
            }
            try { 
                pts = Double.parseDouble(pointsInput.getText()); 
                if (pts < 0) throw new NumberFormatException();
            } catch(Exception ex) {
                com.example.userprototype.components.AlertPopup.showWarning(primaryStage, "Please enter a valid points amount.");
                return;
            }
            
            String cat = catInput.getValue();
            String desc = descInput.getText().trim();
            String stockStatus = stockStatusDotLabel.getText();
            boolean finalIsActive = "Archived".equals(cat) ? false : isActive;
            
            com.example.userprototype.db.DataStore.Reward newReward = new com.example.userprototype.db.DataStore.Reward(
                0, name, cat, pts, desc, stk, stockStatus, finalIsActive, pendingBase64Image, false
            );
            com.example.userprototype.db.DataStore.addReward(newReward);

            System.out.println("Successfully added new reward entry: " + name);
            new ManageRewards(primaryStage).show();
            com.example.userprototype.components.NotificationToast.show(canvas, com.example.userprototype.components.NotificationToast.Type.BOTTOM_RIGHT, "Reward Added", "New reward successfully added!", "badge_icon.png");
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
        graphicBanner.setPrefHeight(200);
        graphicBanner.setStyle("-fx-background-color: #EAEAEA; -fx-background-radius: 32 32 0 0;");

        Button addImageBtn = new Button("+ Add Image");
        addImageBtn.setCursor(Cursor.HAND);
        addImageBtn.setStyle("-fx-background-color: " + WHITE + "; -fx-text-fill: " + DARK + "; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 10 20 10 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 8, 0, 0, 2);");
        
        addImageBtn.setOnAction(e -> {
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Select Reward Image");
            fc.getExtensionFilters().addAll(
                new javafx.stage.FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
            );
            java.io.File file = fc.showOpenDialog(primaryStage);
            if (file != null) {
                try {
                    Image originalImage = new Image(file.toURI().toString());
                    new ImageCropperPopup(originalImage, base64 -> {
                        pendingBase64Image = base64;
                        addImageBtn.setText("Image Added!");
                    });
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        graphicBanner.getChildren().add(addImageBtn);
        StackPane.setAlignment(addImageBtn, Pos.CENTER);

        VBox body = new VBox(14);
        body.setPadding(new Insets(22, 24, 22, 24));

        HBox headerInputsRow = new HBox(10);
        headerInputsRow.setAlignment(Pos.CENTER_LEFT);

        HBox nameInputWrapper = new HBox(6);
        nameInputWrapper.setAlignment(Pos.CENTER_LEFT);
        nameInputWrapper.setStyle("-fx-border-color: #E2E2E6; -fx-border-radius: 14; -fx-padding: 5 12 5 12;");
        nameInput = new TextField();
        nameInput.setPromptText("Enter item name...");
        nameInput.setStyle("-fx-background-color: transparent; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + DARK + "; -fx-padding: 0;");
        nameInput.setPrefWidth(230);
        ImageView editIcon = getIconImageView("edit_pen.png", 20); // Adjusted
        nameInputWrapper.getChildren().addAll(nameInput, editIcon);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        catInput = new ComboBox<>();
        catInput.getItems().addAll("Food", "Supplies", "Merchandise", "Tech", "Others", "Archived");
        catInput.setPromptText("Category");
        catInput.setStyle("-fx-background-color: #EFEFED; -fx-background-radius: 18; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + DARK + "; -fx-padding: 5 12 5 12;");
        headerInputsRow.getChildren().addAll(nameInputWrapper, headerSpacer, catInput);

        descInput = new TextArea();
        descInput.setPromptText("Write item description here...");
        descInput.setWrapText(true);
        descInput.setPrefHeight(60);
        descInput.setStyle("-fx-control-inner-background: transparent; -fx-background-color: transparent; -fx-viewport-background: transparent; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 14px; -fx-text-fill: " + DARK + "; -fx-border-color: #E2E2E6; -fx-border-radius: 14; -fx-padding: 7;");

        HBox bottomControllerRow = new HBox(0);
        bottomControllerRow.setAlignment(Pos.CENTER_LEFT);

        HBox pointsInputWrapper = new HBox(8);
        pointsInputWrapper.setAlignment(Pos.CENTER_LEFT);
        pointsInput = new TextField("0");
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

        stockInput = new TextField("0");
        stockInput.setPrefWidth(46);
        stockInput.setStyle("-fx-background-color: transparent; -fx-border-color: #E2E2E6; -fx-border-radius: 9; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: " + DARK + "; -fx-alignment: center; -fx-padding: 2;");

        Label stockStaticLabel = new Label("in stock");
        stockStaticLabel.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: " + GRAY + ";");

        stockStatusDotLabel = new Label("•");
        statusDot = new Circle(4);

        stockConfigBox.getChildren().addAll(stockInput, stockStaticLabel, statusDot, stockStatusDotLabel);

        stockInput.textProperty().addListener((observable, oldValue, newValue) -> evaluateInventoryThresholds(newValue));
        evaluateInventoryThresholds("0");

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
            if (quantity <= 0) {
                stockStatusDotLabel.setText("Out of Stock");
                stockStatusDotLabel.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: #C15C5C; -fx-font-weight: bold;");
                statusDot.setFill(Color.web("#C15C5C"));
            } else if (quantity < 15) {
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

