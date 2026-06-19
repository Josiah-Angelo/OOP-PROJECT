package com.example.userprototype.views;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.InputStream;

public class AdminSettings extends Application implements com.example.userprototype.MainController.UnsavedChangesProvider {

    private static final String BG         = "#EAEAEA";
    private static final String SIDEBAR    = "#363636";
    private static final String SIDEBAR_SELECTED_BG = "#FFFFFF";

    private Stage primaryStage;
    private VBox rightContentArea;
    private VBox profileTab, securityTab, notifTab, privacyTab, displayTab;
    private boolean isSecurityEditable = false;
    private String pendingAdminBase64Image = null;
    private boolean isEditing = false;

    @Override
    public boolean hasUnsavedChanges() {
        return isEditing;
    }

    public AdminSettings() {}
    public AdminSettings(Stage stage) { this.primaryStage = stage; }

    @Override
    public void start(Stage stage) { this.primaryStage = stage; show(); }

    public void show() {
        HBox root = new HBox(0);
        root.setStyle("-fx-background-color:" + BG + ";");
        root.setPadding(new Insets(14, 14, 14, 3));

        com.example.userprototype.components.AdminSidebar sidebar = new com.example.userprototype.components.AdminSidebar(primaryStage, "settingsNavItem");
        sidebar.setUnsavedGuard(this);
        StackPane mainContainer = buildMainContainer();

        root.getChildren().addAll(sidebar, mainContainer);

        VBox settingsItem = (VBox) sidebar.lookup("#settingsNavItem");
        if (settingsItem != null) {
            String connectedStyle =
                    "-fx-background-color: " + SIDEBAR_SELECTED_BG + ";" +
                            "-fx-background-radius: 24px 0px 0px 24px;" +
                            "-fx-min-width: 110px;" +
                            "-fx-max-width: 110px;" +
                            "-fx-pref-width: 110px;" +
                            "-fx-translate-x: 0px;";
            settingsItem.setStyle(connectedStyle);
            settingsItem.setViewOrder(-1.0);
        }

        primaryStage.setTitle("Sprout — Admin Settings");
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
        HBox.setHgrow(canvas, Priority.ALWAYS);

        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(20, 40, 20, 40));

        // Header
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Admin Settings");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 48px; -fx-text-fill: #363636;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(title, spacer, com.example.userprototype.components.ClockWidget.create());

        HBox contentBox = new HBox(30);
        contentBox.setAlignment(Pos.TOP_LEFT);
        contentBox.setFillHeight(false);

        // Left Column (Menu)
        VBox leftCol = new VBox(10);
        leftCol.setStyle("-fx-background-color: white; -fx-background-radius: 24px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");
        leftCol.setPadding(new Insets(20, 10, 20, 10));
        leftCol.setPrefWidth(280);

        securityTab = createMenuTab("Security", "Privacy_Icon.png", true);
        notifTab = createMenuTab("Notifications", "Notification_Icon.png", false);
        privacyTab = createMenuTab("Privacy", "Password_Icon.png", false);

        securityTab.setOnMouseClicked(e -> handleTabClick("Security"));
        notifTab.setOnMouseClicked(e -> handleTabClick("Notifications"));
        privacyTab.setOnMouseClicked(e -> handleTabClick("Privacy"));

        leftCol.getChildren().addAll(securityTab, notifTab, privacyTab);

        // Right Column (Content)
        rightContentArea = new VBox();
        rightContentArea.setStyle("-fx-background-color: white; -fx-background-radius: 24px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");
        rightContentArea.setPadding(new Insets(40, 60, 40, 60));
        HBox.setHgrow(rightContentArea, Priority.ALWAYS);

        contentBox.getChildren().addAll(leftCol, rightContentArea);
        mainLayout.getChildren().addAll(header, contentBox);

        ScrollPane scroll = new ScrollPane(mainLayout);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        canvas.getChildren().add(scroll);
        switchTab("Security");
        return canvas;
    }

    private VBox createMenuTab(String name, String icon, boolean active) {
        VBox box = new VBox();
        box.setAlignment(Pos.CENTER_LEFT);

        HBox content = new HBox(20);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(15, 20, 15, 20));
        content.setStyle(active ? "-fx-background-color: #dcedc8; -fx-background-radius: 20px;" : "-fx-background-color: transparent;");
        content.setCursor(Cursor.HAND);

        Node iNode = getIcon(icon, 30);
        Label lbl = new Label(name);
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 18px; -fx-text-fill: " + (active ? "#60905c" : "#363636") + ";");

        content.getChildren().addAll(iNode, lbl);
        box.getChildren().add(content);
        return box;
    }

    private void handleTabClick(String tabName) {
        if (isEditing) {
            com.example.userprototype.components.AlertPopup.showWarning(primaryStage, "You have unsaved changes. Please save or cancel them before switching tabs.");
            rightContentArea.setStyle("-fx-background-color: white; -fx-background-radius: 24px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4); -fx-border-color: red; -fx-border-radius: 24px; -fx-border-width: 2px;");
            return;
        }
        rightContentArea.setStyle("-fx-background-color: white; -fx-background-radius: 24px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");
        switchTab(tabName);
    }

    private void switchTab(String tabName) {
        updateTabState(securityTab, "Security", "Security".equals(tabName));
        updateTabState(notifTab, "Notifications", "Notifications".equals(tabName));
        updateTabState(privacyTab, "Privacy", "Privacy".equals(tabName));

        rightContentArea.getChildren().clear();

        VBox header = new VBox(5);
        Label hTitle = new Label(tabName);
        hTitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 28px; -fx-text-fill: #60905c;");
        Label hSub = new Label();
        hSub.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 16px; -fx-text-fill: #363636;");
        header.getChildren().addAll(hTitle, hSub);

        VBox body = new VBox(20);
        body.setPadding(new Insets(20, 0, 0, 0));

        StackPane saveBtn = new StackPane();
        saveBtn.setStyle("-fx-background-color: #60905c; -fx-background-radius: 8px; -fx-padding: 12 30;");
        saveBtn.setCursor(Cursor.HAND);
        Label sLbl = new Label();
        sLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: white;");
        saveBtn.getChildren().add(sLbl);

        HBox btnRow = new HBox(saveBtn);
        btnRow.setAlignment(Pos.CENTER);
        btnRow.setPadding(new Insets(30, 0, 0, 0));

        if (tabName.equals("Security")) {
            hSub.setText("Manage admin password and security.");
            
            VBox currentPwdBox = createInputField("Current Admin Password", "Enter current password", isSecurityEditable);
            VBox newPwdBox = createInputField("New Password", "Enter new password", isSecurityEditable);
            VBox confirmPwdBox = createInputField("Confirm New Password", "Confirm new password", isSecurityEditable);
            
            PasswordField newP = (PasswordField)((StackPane)newPwdBox.getChildren().get(1)).getChildren().get(0);
            PasswordField confirmP = (PasswordField)((StackPane)confirmPwdBox.getChildren().get(1)).getChildren().get(0);
            TextField newT = (TextField)((StackPane)newPwdBox.getChildren().get(1)).getChildren().get(1);
            TextField confirmT = (TextField)((StackPane)confirmPwdBox.getChildren().get(1)).getChildren().get(1);
            
            javafx.beans.value.ChangeListener<String> pwdListener = (obs, oldVal, newVal) -> {
                if (confirmP.getText().isEmpty() && confirmT.getText().isEmpty()) {
                    confirmP.setStyle("-fx-background-color: " + (isSecurityEditable ? "white" : "#f4f4f4") + "; -fx-border-color: #e0e0e0; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-font-family: 'Poppins'; -fx-padding: 12 40 12 15;");
                    confirmT.setStyle("-fx-background-color: " + (isSecurityEditable ? "white" : "#f4f4f4") + "; -fx-border-color: #e0e0e0; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-font-family: 'Poppins'; -fx-padding: 12 40 12 15;");
                } else if (newP.getText().equals(confirmP.getText())) {
                    confirmP.setStyle("-fx-background-color: " + (isSecurityEditable ? "white" : "#f4f4f4") + "; -fx-border-color: #4CAF50; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-font-family: 'Poppins'; -fx-padding: 12 40 12 15; -fx-border-width: 2px;");
                    confirmT.setStyle("-fx-background-color: " + (isSecurityEditable ? "white" : "#f4f4f4") + "; -fx-border-color: #4CAF50; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-font-family: 'Poppins'; -fx-padding: 12 40 12 15; -fx-border-width: 2px;");
                } else {
                    confirmP.setStyle("-fx-background-color: " + (isSecurityEditable ? "white" : "#f4f4f4") + "; -fx-border-color: #F44336; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-font-family: 'Poppins'; -fx-padding: 12 40 12 15; -fx-border-width: 2px;");
                    confirmT.setStyle("-fx-background-color: " + (isSecurityEditable ? "white" : "#f4f4f4") + "; -fx-border-color: #F44336; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-font-family: 'Poppins'; -fx-padding: 12 40 12 15; -fx-border-width: 2px;");
                }
            };
            newP.textProperty().addListener(pwdListener);
            confirmP.textProperty().addListener(pwdListener);
            
            Region divider = new Region();
            divider.setStyle("-fx-border-color: transparent transparent #EAEAEA transparent; -fx-border-width: 0 0 1 0;");
            VBox.setMargin(divider, new Insets(10, 0, 10, 0));
            
            Label authLabel = new Label("Set up your security questions");
            authLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #60905c;");
            
            VBox luckyBox = createTextField("What is your lucky number?", "e.g. 7", true, isSecurityEditable);
            VBox cityBox = createTextField("What city were you born in?", "e.g. Calamba", false, isSecurityEditable);
            VBox nickBox = createTextField("What was your childhood nickname?", "e.g. Fred", false, isSecurityEditable);
            
            // Check if remember me admin is logged in or default admin
            String[] session = com.example.userprototype.db.SessionManager.getRememberedSession();
            String adminId = "0502405";
            if (session != null && "admin".equals(session[0])) adminId = session[1];
            
            com.example.userprototype.db.DataStore.Admin currentAdmin = com.example.userprototype.db.DataStore.getAdmin(adminId);
            if (currentAdmin != null) {
                if (currentAdmin.luckyNumber != null) ((TextField)luckyBox.getChildren().get(1)).setText(currentAdmin.luckyNumber);
                if (currentAdmin.birthCity != null) ((TextField)cityBox.getChildren().get(1)).setText(currentAdmin.birthCity);
                if (currentAdmin.childhoodNickname != null) ((TextField)nickBox.getChildren().get(1)).setText(currentAdmin.childhoodNickname);
            }
            
            body.getChildren().addAll(currentPwdBox, newPwdBox, confirmPwdBox, divider, authLabel, luckyBox, cityBox, nickBox);
            
            String finalAdminId = adminId;
            if (!isSecurityEditable) {
                sLbl.setText("Edit Security Settings");
                saveBtn.setOnMouseClicked(e -> {
                    isSecurityEditable = true;
                    switchTab("Security");
                });
            } else {
                sLbl.setText("Save Changes");
                
                StackPane cancelBtn = new StackPane();
                cancelBtn.setStyle("-fx-background-color: #EAEAEA; -fx-background-radius: 8px; -fx-padding: 12 30;");
                Label cLbl = new Label("Cancel");
                cLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #363636;");
                cancelBtn.getChildren().add(cLbl);
                cancelBtn.setCursor(Cursor.HAND);
                cancelBtn.setOnMouseClicked(e -> {
                    isSecurityEditable = false;
                    switchTab("Security");
                });
                btnRow.getChildren().add(0, cancelBtn);
                btnRow.setSpacing(20);
                
                saveBtn.setOnMouseClicked(e -> {
                    String currentP = ((PasswordField)((StackPane)currentPwdBox.getChildren().get(1)).getChildren().get(0)).getText();
                    String newPStr = ((PasswordField)((StackPane)newPwdBox.getChildren().get(1)).getChildren().get(0)).getText();
                    String confirmPStr = ((PasswordField)((StackPane)confirmPwdBox.getChildren().get(1)).getChildren().get(0)).getText();
                    
                    if (newPStr != null && !newPStr.isEmpty()) {
                        if (currentP == null || currentP.isEmpty()) {
                            com.example.userprototype.components.AlertPopup.showWarning(primaryStage, "Please enter your current password to change it.");
                            return;
                        }
                        com.example.userprototype.db.DataStore.Admin adm = com.example.userprototype.db.DataStore.getAdmin(finalAdminId);
                        if (adm == null || !adm.password.equals(currentP)) {
                            com.example.userprototype.components.AlertPopup.showError(primaryStage, "Incorrect current password.");
                            return;
                        }
                        if (!newPStr.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[\\W_]).{8,}$")) {
                            com.example.userprototype.components.AlertPopup.showWarning(primaryStage, "New Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one symbol.");
                            return;
                        }
                        if (!newPStr.equals(confirmPStr)) {
                            com.example.userprototype.components.AlertPopup.showWarning(primaryStage, "New password and confirm password do not match.");
                            return;
                        }
                    }

                    String lucky = ((TextField)luckyBox.getChildren().get(1)).getText();
                    String city = ((TextField)cityBox.getChildren().get(1)).getText();
                    String nick = ((TextField)nickBox.getChildren().get(1)).getText();
                    com.example.userprototype.db.DataStore.setAdminSecurityQuestions(finalAdminId, lucky, city, nick);
                    
                    if (newPStr != null && !newPStr.isEmpty()) {
                        com.example.userprototype.db.DataStore.updateAdminPassword(finalAdminId, newPStr);
                        com.example.userprototype.components.AlertPopup.showSuccess(primaryStage, "Password successfully changed!");
                    }
                    isSecurityEditable = false;
                    isEditing = false;
                    com.example.userprototype.components.NotificationToast.show(rightContentArea, com.example.userprototype.components.NotificationToast.Type.BOTTOM_RIGHT, "Saved!", "Security updated.", "badge_icon.png");
                    switchTab("Security");
                });
            }
        } else if (tabName.equals("Notifications")) {
            hSub.setText("Manage admin alerts.");
            body.getChildren().addAll(
                createToggleRow("New Registration", "Notify when a student registers.", "NOTIF.png", true),
                createToggleRow("Stock Alerts", "Notify when rewards are low stock.", "Star.png", true),
                createToggleRow("Redemption Alerts", "Notify when a user redeems a reward.", "redeem.png", false)
            );
            saveBtn.setOnMouseClicked(e -> {
                isEditing = false;
                com.example.userprototype.components.NotificationToast.show(rightContentArea, com.example.userprototype.components.NotificationToast.Type.BOTTOM_RIGHT, "Changes Saved!", "Your notification preferences are saved.", "badge_icon.png");
            });
            sLbl.setText("Save Changes");
        } else if (tabName.equals("Privacy")) {
            hSub.setText("Manage data and logs.");
            VBox toggles = new VBox();
            toggles.setStyle("-fx-border-color: #e0e0e0; -fx-border-radius: 12px;");
            toggles.getChildren().addAll(
                createSimpleToggle("Enable Audit Logs", "Track all admin dashboard actions.", true, true),
                createSimpleToggle("System Analytics", "Send analytics to developers.", false, false)
            );
            Button dataPrivacyBtn = new Button("Data Privacy Acknowledgement");
            dataPrivacyBtn.setStyle("-fx-background-color: #f2f2f2; -fx-text-fill: #363636; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-padding: 10 20; -fx-cursor: hand;");
            dataPrivacyBtn.setOnAction(e -> {
                com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(
                        com.example.userprototype.components.CustomAlert.Type.INFORMATION,
                        "Privacy Policy",
                        "We are committed to protecting your personal data. By using this application, you acknowledge that we may collect and use your data for analytical and functional purposes as outlined in our privacy policy."
                );
                alert.showAndWait();
            });
            
            body.getChildren().addAll(toggles, dataPrivacyBtn);
            saveBtn.setOnMouseClicked(e -> {
                isEditing = false;
                com.example.userprototype.components.NotificationToast.show(rightContentArea, com.example.userprototype.components.NotificationToast.Type.BOTTOM_RIGHT, "Changes Saved!", "Your privacy preferences are saved.", "badge_icon.png");
            });
            sLbl.setText("Save Changes");
        }

        rightContentArea.getChildren().addAll(header, body, btnRow);
        
        // Reset the editing flag so that initial programmatic value settings don't trigger unsaved changes
        isEditing = false;
    }

    private void updateTabState(VBox tab, String name, boolean active) {
        HBox content = (HBox) tab.getChildren().get(0);
        content.setStyle(active ? "-fx-background-color: #dcedc8; -fx-background-radius: 20px;" : "-fx-background-color: transparent;");
        Label lbl = (Label) content.getChildren().get(1);
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 18px; -fx-text-fill: " + (active ? "#60905c" : "#363636") + ";");
    }

    private VBox createInputField(String label, String prompt, boolean editable) {
        VBox box = new VBox(5);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #60905c;");
        
        StackPane inputContainer = new StackPane();
        inputContainer.setMaxWidth(600);
        
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.setStyle("-fx-background-color: " + (editable ? "white" : "#f4f4f4") + "; -fx-border-color: #e0e0e0; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-font-family: 'Poppins'; -fx-padding: 12 40 12 15;");
        pf.textProperty().addListener((obs, oldVal, newVal) -> isEditing = true);
        
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: " + (editable ? "white" : "#f4f4f4") + "; -fx-border-color: #e0e0e0; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-font-family: 'Poppins'; -fx-padding: 12 40 12 15;");
        tf.setManaged(false);
        tf.setVisible(false);
        tf.textProperty().addListener((obs, oldVal, newVal) -> isEditing = true);
        
        tf.textProperty().bindBidirectional(pf.textProperty());
        
        Label eyeIcon = new Label("\uD83D\uDC41"); // Eye icon
        eyeIcon.setStyle("-fx-font-size: 18px; -fx-text-fill: #888; -fx-cursor: hand;");
        StackPane eyeBtn = new StackPane(eyeIcon);
        eyeBtn.setMaxSize(StackPane.USE_PREF_SIZE, StackPane.USE_PREF_SIZE);
        eyeBtn.setPadding(new Insets(0, 15, 0, 0));
        StackPane.setAlignment(eyeBtn, Pos.CENTER_RIGHT);
        
        eyeBtn.setOnMouseClicked(e -> {
            if (pf.isVisible()) {
                pf.setVisible(false); pf.setManaged(false);
                tf.setVisible(true); tf.setManaged(true);
                eyeIcon.setText("\uD83D\uDE48");
            } else {
                tf.setVisible(false); tf.setManaged(false);
                pf.setVisible(true); pf.setManaged(true);
                eyeIcon.setText("\uD83D\uDC41");
            }
        });
        
        inputContainer.getChildren().addAll(pf, tf, eyeBtn);
        inputContainer.setDisable(!editable);
        
        box.getChildren().addAll(lbl, inputContainer);
        return box;
    }

    private VBox createTextField(String label, String prompt, boolean numberOnly, boolean editable) {
        VBox box = new VBox(5);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #60905c;");
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: " + (editable ? "white" : "#f4f4f4") + "; -fx-border-color: #e0e0e0; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-font-family: 'Poppins'; -fx-padding: 12 15;");
        tf.setMaxWidth(600);
        tf.setDisable(!editable);
        tf.textProperty().addListener((obs, oldVal, newVal) -> isEditing = true);
        if (numberOnly) {
            tf.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!newVal.matches("\\d*")) {
                    tf.setText(newVal.replaceAll("[^\\d]", ""));
                }
            });
        }
        box.getChildren().addAll(lbl, tf);
        return box;
    }

    private HBox createToggleRow(String title, String desc, String iconName, boolean active) {
        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-border-color: transparent transparent #EAEAEA transparent; -fx-border-width: 0 0 1 0; -fx-padding: 15 0;");

        StackPane iBox = new StackPane();
        iBox.setStyle("-fx-background-color: #eef5ed; -fx-background-radius: 8px;");
        iBox.setPrefSize(64, 64);
        iBox.getChildren().add(getIcon(iconName, 36));

        VBox tBox = new VBox(2);
        Label tLbl = new Label(title);
        tLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #60905c;");
        Label dLbl = new Label(desc);
        dLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #363636;");
        tBox.getChildren().addAll(tLbl, dLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane toggle = new StackPane();
        toggle.setPrefSize(42, 22);
        toggle.setMinSize(42, 22);
        toggle.setMaxSize(42, 22);
        toggle.setCursor(Cursor.HAND);
        boolean[] isActive = {active};

        Runnable updateToggle = () -> {
            toggle.setStyle("-fx-background-color: " + (isActive[0] ? "#60905c" : "#cccccc") + "; -fx-background-radius: 11px;");
            toggle.getChildren().clear();
            javafx.scene.shape.Circle knob = new javafx.scene.shape.Circle(9, javafx.scene.paint.Color.WHITE);
            StackPane.setAlignment(knob, isActive[0] ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            StackPane.setMargin(knob, new Insets(0, 2, 0, 2));
            toggle.getChildren().add(knob);
        };
        updateToggle.run();
        
        row.setCursor(Cursor.HAND);
        row.setOnMouseClicked(e -> {
            isActive[0] = !isActive[0];
            updateToggle.run();
            isEditing = true;
        });
        
        row.getChildren().addAll(iBox, tBox, spacer, toggle);
        return row;
    }

    private HBox createSimpleToggle(String title, String desc, boolean active, boolean borderBottom) {
        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        if (borderBottom) row.setStyle("-fx-border-color: transparent transparent #cccccc transparent; -fx-border-width: 0 0 1 0; -fx-padding: 15;");
        else row.setStyle("-fx-padding: 15;");

        VBox tBox = new VBox(2);
        Label tLbl = new Label(title);
        tLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #60905c;");
        Label dLbl = new Label(desc);
        dLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #363636;");
        tBox.getChildren().addAll(tLbl, dLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane toggle = new StackPane();
        toggle.setPrefSize(42, 22);
        toggle.setMinSize(42, 22);
        toggle.setMaxSize(42, 22);
        toggle.setCursor(Cursor.HAND);
        boolean[] isActive = {active};

        Runnable updateToggle = () -> {
            toggle.setStyle("-fx-background-color: " + (isActive[0] ? "#60905c" : "#cccccc") + "; -fx-background-radius: 11px;");
            toggle.getChildren().clear();
            javafx.scene.shape.Circle knob = new javafx.scene.shape.Circle(9, javafx.scene.paint.Color.WHITE);
            StackPane.setAlignment(knob, isActive[0] ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            StackPane.setMargin(knob, new Insets(0, 2, 0, 2));
            toggle.getChildren().add(knob);
        };
        updateToggle.run();
        
        row.setCursor(Cursor.HAND);
        row.setOnMouseClicked(e -> {
            isActive[0] = !isActive[0];
            updateToggle.run();
            isEditing = true;
        });
        
        row.getChildren().addAll(tBox, spacer, toggle);
        return row;
    }

    private Node getIcon(String n, double s) {
        try {
            InputStream stream = getClass().getResourceAsStream("/com/example/userprototype/icons/" + n);
            if (stream == null) throw new IllegalArgumentException();
            Image img = new Image(stream);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(s);
            iv.setPreserveRatio(true);
            return iv;
        } catch (Exception e) {
            StackPane placeholder = new StackPane();
            placeholder.setStyle("-fx-background-color: #cccccc; -fx-background-radius: 4px;");
            placeholder.setPrefSize(s, s);
            return placeholder;
        }
    }
}

