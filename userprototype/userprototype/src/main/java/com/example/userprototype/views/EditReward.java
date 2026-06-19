package com.example.userprototype.views;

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

    private com.example.userprototype.db.DataStore.Reward reward;
    private String[] selectedImagePath = {null};

    public EditReward(Stage stage, com.example.userprototype.db.DataStore.Reward reward) {
        this.primaryStage = stage;
        this.reward = reward;
        this.selectedImagePath[0] = reward.imagePath;
        this.isActive = reward.isActive;
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        show();
    }

    public void show() {
        javafx.scene.Scene scene = primaryStage.getScene();
        if (scene == null) return;

        javafx.scene.Parent originalRoot = scene.getRoot();
        if (!(originalRoot instanceof StackPane)) {
            StackPane newRoot = new StackPane();
            scene.setRoot(newRoot);
            newRoot.getChildren().add(originalRoot);
        }
        StackPane currentRoot = (StackPane) scene.getRoot();

        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox dialogBox = new VBox(20);
        dialogBox.setAlignment(Pos.CENTER);
        dialogBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        Label titleLbl = new Label("Edit Reward");
        titleLbl.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: white;");

        VBox interactiveCard = buildInteractiveFormCard();

        HBox actionButtonTray = new HBox(14);
        actionButtonTray.setAlignment(Pos.CENTER);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setCursor(Cursor.HAND);
        cancelBtn.setPrefHeight(44); cancelBtn.setPadding(new Insets(0, 28, 0, 28));
        cancelBtn.setStyle("-fx-background-color: #F2F2F4; -fx-background-radius: 20; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + GRAY + ";");
        cancelBtn.setOnAction(e -> {
            if (hasUnsavedChanges()) {
                com.example.userprototype.components.CustomAlert confirm = new com.example.userprototype.components.CustomAlert(com.example.userprototype.components.CustomAlert.Type.CONFIRMATION, "Unsaved Changes", "You have unsaved changes. Are you sure you want to discard them?");
                boolean res = confirm.showAndWait();
                if (res) {
                    closeOverlay(currentRoot, overlay);
                }
            } else {
                closeOverlay(currentRoot, overlay);
            }
        });

        Button saveBtn = new Button("Save Changes");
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
            try { 
                int stk = Integer.parseInt(stockInput.getText()); 
                if (stk < 0) throw new NumberFormatException();
            } catch(Exception ex) {
                com.example.userprototype.components.AlertPopup.showWarning(primaryStage, "Please enter a valid stock amount.");
                return;
            }
            try { 
                double pts = Double.parseDouble(pointsInput.getText()); 
                if (pts < 0) throw new NumberFormatException();
            } catch(Exception ex) {
                com.example.userprototype.components.AlertPopup.showWarning(primaryStage, "Please enter a valid points amount.");
                return;
            }

            saveChanges();
            closeOverlay(currentRoot, overlay);
            new ManageRewards(primaryStage).show();
            com.example.userprototype.components.NotificationToast.show(currentRoot, com.example.userprototype.components.NotificationToast.Type.BOTTOM_RIGHT, "Reward Updated", "Reward updated successfully!", "badge_icon.png");
        });

        actionButtonTray.getChildren().addAll(cancelBtn, saveBtn);

        dialogBox.getChildren().addAll(titleLbl, interactiveCard, actionButtonTray);
        overlay.getChildren().add(dialogBox);

        overlay.setOpacity(0.0);
        javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(Duration.millis(300), overlay);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        currentRoot.getChildren().add(overlay);
        ft.play();
    }

    private void closeOverlay(StackPane root, StackPane overlay) {
        javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(Duration.millis(200), overlay);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setOnFinished(ev -> root.getChildren().remove(overlay));
        ft.play();
    }

    private boolean hasUnsavedChanges() {
        if (!nameInput.getText().equals(reward.name)) return true;
        if (!catInput.getValue().equals(reward.category)) return true;
        if (!descInput.getText().equals(reward.description)) return true;
        if (!stockInput.getText().equals(String.valueOf(reward.stock))) return true;
        if (!pointsInput.getText().equals(String.valueOf((int)reward.pointsRequired))) return true;
        if (this.isActive != reward.isActive) return true;
        if (selectedImagePath[0] != null && !selectedImagePath[0].equals(reward.imagePath)) return true;
        return false;
    }

    private void saveChanges() {
        int stk = 0;
        double pts = 0;
        try { stk = Integer.parseInt(stockInput.getText()); } catch(Exception ex){}
        try { pts = Double.parseDouble(pointsInput.getText()); } catch(Exception ex){}
        reward.name = nameInput.getText();
        reward.category = catInput.getValue();
        reward.description = descInput.getText();
        reward.stock = stk;
        reward.pointsRequired = pts;
        reward.stockStatus = stockStatusDotLabel.getText();
        reward.imagePath = selectedImagePath[0];
        if ("Archived".equals(reward.category)) {
            reward.isActive = false;
        } else {
            reward.isActive = this.isActive;
        }
        com.example.userprototype.db.DataStore.updateReward(reward);
    }

    private VBox buildInteractiveFormCard() {
        VBox card = new VBox(0);
        card.setMinWidth(500);
        card.setMaxWidth(540);
        card.setStyle("-fx-background-color: " + WHITE + "; -fx-background-radius: 32; -fx-border-color: #E2E2E6; -fx-border-radius: 32; -fx-border-width: 1; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.04), 15, 0, 0, 6);");

        StackPane graphicBanner = new StackPane();
        graphicBanner.setPrefHeight(210);
        graphicBanner.setStyle("-fx-background-color: #DCECF7; -fx-background-radius: 32 32 0 0;");

        Button addImageBtn = new Button("+ Update Image");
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
                        selectedImagePath[0] = base64;
                        addImageBtn.setText("Image Updated!");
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
        nameInput = new TextField(reward.name);
        nameInput.setStyle("-fx-background-color: transparent; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + DARK + "; -fx-padding: 0;");
        nameInput.setPrefWidth(230);
        ImageView editIcon = null;
        try {
            String path = getClass().getResource("/com/example/userprototype/icons/edit_pen.png").toExternalForm();
            Image img = new Image(path);
            editIcon = new ImageView(img);
            editIcon.setFitWidth(20);
            editIcon.setFitHeight(20);
            editIcon.setPreserveRatio(true);
            editIcon.setSmooth(true);
        } catch (Exception e) {
            editIcon = new ImageView();
        }
        nameInputWrapper.getChildren().addAll(nameInput, editIcon);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        catInput = new ComboBox<>();
        catInput.getItems().addAll("Food", "Supplies", "Merchandise", "Tech", "Others", "Archived");
        catInput.setValue(reward.category);
        catInput.setStyle("-fx-background-color: #EFEFED; -fx-background-radius: 18; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + DARK + "; -fx-padding: 5 12 5 12;");
        headerInputsRow.getChildren().addAll(nameInputWrapper, headerSpacer, catInput);

        descInput = new TextArea(reward.description);
        descInput.setWrapText(true);
        descInput.setPrefHeight(60);
        descInput.setStyle("-fx-control-inner-background: transparent; -fx-background-color: transparent; -fx-viewport-background: transparent; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 14px; -fx-text-fill: " + GRAY + "; -fx-border-color: #E2E2E6; -fx-border-radius: 14; -fx-padding: 7;");

        HBox bottomControllerRow = new HBox(0);
        bottomControllerRow.setAlignment(Pos.CENTER_LEFT);

        HBox pointsInputWrapper = new HBox(8);
        pointsInputWrapper.setAlignment(Pos.CENTER_LEFT);
        pointsInput = new TextField(String.valueOf((int)reward.pointsRequired));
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

        stockInput = new TextField(String.valueOf(reward.stock));
        stockInput.setPrefWidth(46);
        stockInput.setStyle("-fx-background-color: transparent; -fx-border-color: #E2E2E6; -fx-border-radius: 9; -fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: " + DARK + "; -fx-alignment: center; -fx-padding: 2;");

        Label stockStaticLabel = new Label("in stock");
        stockStaticLabel.setStyle("-fx-font-family: 'Poppins', 'Arial'; -fx-font-size: 16px; -fx-text-fill: " + GRAY + ";");

        stockStatusDotLabel = new Label("•");
        statusDot = new Circle(4);

        stockConfigBox.getChildren().addAll(stockInput, stockStaticLabel, statusDot, stockStatusDotLabel);

        stockInput.textProperty().addListener((observable, oldValue, newValue) -> evaluateInventoryThresholds(newValue));
        evaluateInventoryThresholds(String.valueOf(reward.stock));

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
        
        if (!this.isActive) {
            track.setStyle("-fx-background-color: #CCCCD0; -fx-background-radius: 9;");
            thumb.setTranslateX(-6);
        }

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
