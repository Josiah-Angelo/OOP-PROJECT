package com.example.userprototype.views;

import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MobileLoginScreen extends Application {

    // ── Palette Configuration Harmonized with Project Standards ──────────
    private static final String CANVAS_BG  = "#232323";
    private static final String INNER_CARD = "#FFFFFF";
    private static final String DARK_TEXT  = "#363636"; // Updated black color
    private static final String GREEN_TEXT = "#60915c"; // Updated green color
    private static final String GREEN_HOVER= "#4b7348"; // Adjusted relative hover dark shade
    private static final String MUTED_GRAY = "#777777";
    private static final String ICON_GRAY  = "#CCCCCC";
    private static final String FIELD_BG   = "#F4F4F4";

    private Stage primaryStage;
    private boolean passwordVisible = false;
    private PasswordField passwordField;
    private TextField passwordVisible_field;

    public MobileLoginScreen() {}

    public MobileLoginScreen(Stage stage) {
        this.primaryStage = stage;
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        com.example.userprototype.components.AppConfig.applyWindowSettings(stage);
        show();
    }

    public void show() {
        // ── Outer Canvas Matching LoginScreen Frame Dimensions ───────────
        StackPane outerCanvas = new StackPane();
        outerCanvas.setPadding(new Insets(10, 14, 14, 14));
        outerCanvas.setStyle("-fx-background-color: " + CANVAS_BG + ";");

        // ── Card Core Shell Layout ───────────────────────────────────────────
        // StackPane container enables absolute coordinate layer mapping over the central contents
        StackPane cardContainer = new StackPane();
        cardContainer.setStyle("-fx-background-color: " + INNER_CARD + "; -fx-background-radius: 32;");

        VBox cardContent = new VBox(0);
        cardContent.setAlignment(Pos.CENTER);

        // Top structural anchoring layout spacer
        Region topSpacer = new Region();
        VBox.setVgrow(topSpacer, Priority.ALWAYS);

        // ── Absolute Positioned Overlay Pane for Upper-Left Back Button ──────
        AnchorPane canvasOverlay = new AnchorPane();
        canvasOverlay.setPickOnBounds(false); // Allow clicks to pass through to the form below

        Label backBtn = new Label("‹");
        backBtn.setStyle(
                "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 52px;" + // Enhanced visibility scale matching Student screen updates
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK_TEXT + ";" +
                        "-fx-cursor: hand;"
        );
        backBtn.setOnMouseClicked(e -> {
            try {
                LoginScreen login = new LoginScreen();
                login.start(primaryStage);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        // Anchor the back button precisely into the upper-left corner coordinates of the card
        AnchorPane.setTopAnchor(backBtn, 24.0);
        AnchorPane.setLeftAnchor(backBtn, 36.0);
        canvasOverlay.getChildren().add(backBtn);

        // ── Header Text Group ─────────────────────────────────────────────────
        VBox headerGroup = new VBox(0);
        headerGroup.setAlignment(Pos.CENTER);
        headerGroup.setPadding(new Insets(0, 0, 32, 0));

        // Font: Poppins, Size: 100px
        Label title = new Label("Hello There!");
        title.setStyle(
                "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 100px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK_TEXT + ";"
        );

        // Font: Poppins, Size: 20px
        Label sub = new Label("Login to continue");
        sub.setStyle(
                "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 20px;" +
                        "-fx-text-fill: " + DARK_TEXT + ";"
        );
        VBox.setMargin(sub, new Insets(-10, 0, 0, 0));

        headerGroup.getChildren().addAll(title, sub);

        // ── Mobile Number Input Field Block ──────────────────────────────────
        VBox mobileBlock = new VBox(8);
        mobileBlock.setAlignment(Pos.CENTER_LEFT);
        mobileBlock.setMaxWidth(360);
        VBox.setMargin(mobileBlock, new Insets(0, 0, 20, 0));

        // Font: Poppins, Size: 18px
        Label mobileLabel = new Label("Mobile Number");
        mobileLabel.setStyle(
                "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK_TEXT + ";"
        );

        HBox mobileRow = new HBox(12);
        mobileRow.setAlignment(Pos.CENTER_LEFT);
        mobileRow.setPadding(new Insets(0, 16, 0, 16));
        mobileRow.setPrefHeight(48);
        mobileRow.setStyle(
                "-fx-background-color: " + FIELD_BG + ";" +
                        "-fx-background-radius: 14;"
        );

        Label phoneIcon = new Label("👤");
        phoneIcon.setStyle("-fx-font-size: 18px; -fx-text-fill: " + ICON_GRAY + ";");

        // Font: Poppins, Size: 18px
        TextField mobileField = new TextField();
        mobileField.setPromptText("Enter your mobile number");
        mobileField.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 18px;" +
                        "-fx-text-fill: " + DARK_TEXT + ";" +
                        "-fx-prompt-text-fill: " + MUTED_GRAY + ";"
        );
        HBox.setHgrow(mobileField, Priority.ALWAYS);
        mobileField.textProperty().addListener((obs, oldV, newV) -> {
            if (!newV.matches("\\d*")) {
                mobileField.setText(newV.replaceAll("[^\\d]", ""));
            }
        });

        mobileRow.getChildren().addAll(phoneIcon, mobileField);
        mobileBlock.getChildren().addAll(mobileLabel, mobileRow);

        // ── Password Input Field Block ───────────────────────────────────────
        VBox pwBlock = new VBox(8);
        pwBlock.setAlignment(Pos.CENTER_LEFT);
        pwBlock.setMaxWidth(360);
        VBox.setMargin(pwBlock, new Insets(0, 0, 16, 0));

        // Font: Poppins, Size: 18px
        Label pwLabel = new Label("Password");
        pwLabel.setStyle(
                "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK_TEXT + ";"
        );

        HBox passwordContainer = new HBox(12);
        passwordContainer.setAlignment(Pos.CENTER_LEFT);
        passwordContainer.setPadding(new Insets(0, 16, 0, 16));
        passwordContainer.setPrefHeight(48);
        passwordContainer.setStyle(
                "-fx-background-color: " + FIELD_BG + ";" +
                        "-fx-background-radius: 14;"
        );

        Label lockIcon = new Label("🔒");
        lockIcon.setStyle("-fx-font-size: 18px; -fx-text-fill: " + ICON_GRAY + ";");

        // Font: Poppins, Size: 18px
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 18px;" +
                        "-fx-text-fill: " + DARK_TEXT + ";" +
                        "-fx-prompt-text-fill: " + MUTED_GRAY + ";"
        );
        HBox.setHgrow(passwordField, Priority.ALWAYS);

        // Font: Poppins, Size: 18px
        passwordVisible_field = new TextField();
        passwordVisible_field.setPromptText("Enter your password");
        passwordVisible_field.setStyle(passwordField.getStyle());
        passwordVisible_field.setManaged(false);
        passwordVisible_field.setVisible(false);
        HBox.setHgrow(passwordVisible_field, Priority.ALWAYS);

        // Responsive Synchronization Binding Setup
        passwordField.textProperty().addListener((obs, o, n) -> {
            if (!passwordVisible_field.isFocused()) passwordVisible_field.setText(n);
        });
        passwordVisible_field.textProperty().addListener((obs, o, n) -> {
            if (!passwordField.isFocused()) passwordField.setText(n);
        });

        Label eyeBtn = new Label("👁");
        eyeBtn.setStyle("-fx-font-size: 18px; -fx-cursor: hand; -fx-text-fill: " + ICON_GRAY + ";");
        eyeBtn.setOnMouseClicked(e -> togglePassword(eyeBtn));

        passwordContainer.getChildren().addAll(lockIcon, passwordField, passwordVisible_field, eyeBtn);
        pwBlock.getChildren().addAll(pwLabel, passwordContainer);

        // ── Auxiliary Footer Selection Actions Link Row ─────────────────────
        HBox remRow = new HBox();
        remRow.setAlignment(Pos.CENTER_LEFT);
        remRow.setMaxWidth(360);
        VBox.setMargin(remRow, new Insets(0, 0, 36, 0));

        // Font: Poppins, Size: 18px
        CheckBox rememberMe = new CheckBox("Remember Me");
        rememberMe.setStyle(
                "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK_TEXT + ";"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Font: Poppins, Size: 18px
        Label forgotPw = new Label("Forgot Password?");
        forgotPw.setCursor(Cursor.HAND);
        forgotPw.setStyle(
                "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK_TEXT + ";"
        );
        forgotPw.setOnMouseEntered(e -> forgotPw.setStyle(
                "-fx-font-family:'Poppins'; -fx-font-size:18px; -fx-font-weight:bold; -fx-text-fill:" + GREEN_TEXT + ";"));
        forgotPw.setOnMouseExited(e -> forgotPw.setStyle(
                "-fx-font-family:'Poppins'; -fx-font-size:18px; -fx-font-weight:bold; -fx-text-fill:" + DARK_TEXT + ";"));
        forgotPw.setOnMouseClicked(e -> {
            ForgotPasswordPopup fpp = new ForgotPasswordPopup(() -> outerCanvas.getChildren().remove(outerCanvas.getChildren().size() - 1));
            outerCanvas.getChildren().add(fpp.getView());
        });

        remRow.getChildren().addAll(rememberMe, spacer, forgotPw);

        // ── Action Confirmation Submit Button ────────────────────────────────
        Button loginBtn = new Button("Login");
        loginBtn.setPrefSize(250, 46);
        loginBtn.setCursor(Cursor.HAND);
        loginBtn.setStyle("-fx-background-color: #60915c; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle("-fx-background-color: #4b7348; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;"));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle("-fx-background-color: #60915c; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;"));
        loginBtn.setOnAction(e -> {
            javafx.animation.ScaleTransition st = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(100), loginBtn);
            st.setToX(0.96); st.setToY(0.96); st.setAutoReverse(true); st.setCycleCount(2);
            st.setOnFinished(ev -> {
                javafx.application.Platform.runLater(() -> {
                    String mobileText = mobileField.getText();
                    String pwdText = passwordField.getText();

                    if (mobileText == null || mobileText.trim().isEmpty() || pwdText == null || pwdText.trim().isEmpty()) {
                        com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(com.example.userprototype.components.CustomAlert.Type.WARNING, "Missing Fields", "Please enter both Mobile Number and Password."); alert.showAndWait();
                        return;
                    }

                    if (com.example.userprototype.db.DataStore.checkAdminLogin(mobileText, pwdText)) {
                        if (rememberMe.isSelected()) {
                            com.example.userprototype.db.SessionManager.rememberSession("admin", mobileText);
                            com.example.userprototype.components.NotificationToast.show(cardContainer, com.example.userprototype.components.NotificationToast.Type.TOP_LEFT, "Remember Me", "Your credentials have been securely saved.", null);
                        }
                        try {
                            new AdminDashboard(primaryStage).show();
                        } catch (Throwable t) {
                            com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(com.example.userprototype.components.CustomAlert.Type.ERROR, "Dashboard Error", "Error loading dashboard: " + t.getMessage()); alert.showAndWait();
                            t.printStackTrace();
                        }
                        return;
                    }

                    com.example.userprototype.db.DataStore.Student s = com.example.userprototype.db.DataStore.getStudentByMobileAndPassword(mobileText, pwdText);
                    if (s != null) {
                        if (s.isDeleted) {
                            showAccountDeletedScreen(cardContainer);
                            return;
                        }
                        com.example.userprototype.db.SessionManager.setCurrentStudentId(s.id);
                        if (rememberMe.isSelected()) {
                            com.example.userprototype.db.SessionManager.rememberSession("student", s.id);
                        }
                        com.example.userprototype.MainController mainController = new com.example.userprototype.MainController(primaryStage);
                        mainController.navigateToWelcomeView();
                        com.example.userprototype.components.NotificationToast.show(mainController.getRootPane(), com.example.userprototype.components.NotificationToast.Type.TOP_LEFT, "Logged In Successfully", "Welcome back to Sprout.", null);
                        
                        if (rememberMe.isSelected()) {
                            com.example.userprototype.components.NotificationToast.show(mainController.getRootPane(), com.example.userprototype.components.NotificationToast.Type.TOP_LEFT, "Remember Me", "Your credentials have been securely saved.", null);
                        }
                    } else {
                        com.example.userprototype.db.DataStore.Student existingStudent = com.example.userprototype.db.DataStore.getStudentByMobile(mobileText);
                        if (existingStudent == null || existingStudent.isDeleted) {
                            com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(com.example.userprototype.components.CustomAlert.Type.ERROR, "Account Not Found", "User account has been deleted or not found. Please contact admin support."); alert.showAndWait();
                        } else {
                            com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(com.example.userprototype.components.CustomAlert.Type.ERROR, "Login Failed", "Incorrect password. Please try again."); alert.showAndWait();
                        }
                    }
                });
            });
            st.play();
        });
        VBox.setMargin(loginBtn, new Insets(0, 0, 10, 0));

        // Bottom structural anchoring layout spacer
        Region bottomSpacer = new Region();
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        // Assemble central structural components inside flow hierarchy
        cardContent.getChildren().addAll(
                topSpacer, headerGroup, mobileBlock,
                pwBlock, remRow, loginBtn, bottomSpacer
        );
        // Layer structural panels into standard canvas card wrapper frame
        cardContainer.getChildren().addAll(cardContent, canvasOverlay);

        // ── Scene View Transition Animation ──────────────────────────────
        cardContainer.setOpacity(0.0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(350), cardContainer);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        outerCanvas.getChildren().add(cardContainer);

        double width = primaryStage.getScene() != null ? primaryStage.getScene().getWidth() : 1280;
        double height = primaryStage.getScene() != null ? primaryStage.getScene().getHeight() : 800;
        Scene scene = new Scene(outerCanvas, width, height);
        primaryStage.setScene(scene);
        com.example.userprototype.components.AppConfig.applyWindowSettings(primaryStage);
        primaryStage.setTitle("Sprout — Login");
        fadeIn.play();
    }

    private void togglePassword(Label eyeBtn) {
        passwordVisible = !passwordVisible;
        if (passwordVisible) {
            passwordVisible_field.setText(passwordField.getText());
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            passwordVisible_field.setVisible(true);
            passwordVisible_field.setManaged(true);
            eyeBtn.setStyle("-fx-font-size: 18px; -fx-cursor: hand; -fx-text-fill: " + GREEN_TEXT + ";");
            passwordVisible_field.requestFocus();
            passwordVisible_field.positionCaret(passwordVisible_field.getText().length());
        } else {
            passwordField.setText(passwordVisible_field.getText());
            passwordVisible_field.setVisible(false);
            passwordVisible_field.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            eyeBtn.setStyle("-fx-font-size: 18px; -fx-cursor: hand; -fx-text-fill: " + ICON_GRAY + ";");
            passwordField.requestFocus();
            passwordField.positionCaret(passwordField.getText().length());
        }
    }

    // =========================================================================
    //  ACCOUNT DELETED SCREEN — Shown after login if account is soft-deleted
    // =========================================================================
    private void showAccountDeletedScreen(javafx.scene.layout.StackPane cardContainer) {
        // Overlay the existing card with the deleted screen
        javafx.scene.layout.StackPane overlay = new javafx.scene.layout.StackPane();
        overlay.setStyle("-fx-background-color: #FFFFFF;");

        javafx.scene.layout.VBox content = new javafx.scene.layout.VBox(24);
        content.setAlignment(javafx.geometry.Pos.CENTER);
        content.setPadding(new javafx.geometry.Insets(60));

        // Red warning icon circle
        javafx.scene.layout.StackPane iconCircle = new javafx.scene.layout.StackPane();
        iconCircle.setPrefSize(100, 100);
        iconCircle.setMaxSize(100, 100);
        iconCircle.setStyle("-fx-background-color: #FFF0F0; -fx-background-radius: 50;");
        javafx.scene.control.Label iconLbl = new javafx.scene.control.Label("⚠");
        iconLbl.setStyle("-fx-font-size: 48px; -fx-text-fill: #B05050;");
        iconCircle.getChildren().add(iconLbl);

        javafx.scene.control.Label title = new javafx.scene.control.Label("Account Suspended");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #B05050;");

        javafx.scene.control.Label sub = new javafx.scene.control.Label("Your account has been deactivated by the administrator.");
        sub.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 16px; -fx-text-fill: #363636;");
        sub.setWrapText(true);
        sub.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        sub.setMaxWidth(480);

        // Info card
        javafx.scene.layout.VBox infoCard = new javafx.scene.layout.VBox(10);
        infoCard.setAlignment(javafx.geometry.Pos.CENTER);
        infoCard.setPadding(new javafx.geometry.Insets(24, 40, 24, 40));
        infoCard.setMaxWidth(520);
        infoCard.setStyle("-fx-background-color: #FAF9F9; -fx-background-radius: 16; -fx-border-color: #F0E0E0; -fx-border-radius: 16; -fx-border-width: 1;");

        javafx.scene.control.Label infoTitle = new javafx.scene.control.Label("What does this mean?");
        infoTitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #363636;");

        javafx.scene.control.Label infoMsg = new javafx.scene.control.Label(
            "This account has been restricted by a Sprout administrator.\n" +
            "You cannot access your account until it is reactivated.\n\n" +
            "If you believe this is a mistake or need further assistance,\n" +
            "please contact the Sprout Admin Office with your Mobile Number.\n" +
            "Admin contact: (+63)981 406 1534 or email to sproutadmin@gmail.com"
        );
        infoMsg.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #555555; -fx-line-spacing: 2;");
        infoMsg.setWrapText(true);
        infoMsg.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        infoMsg.setMaxWidth(460);

        infoCard.getChildren().addAll(infoTitle, infoMsg);

        // Go back button
        javafx.scene.control.Button backBtn = new javafx.scene.control.Button("Back to Login");
        backBtn.setPrefSize(220, 46);
        backBtn.setCursor(javafx.scene.Cursor.HAND);
        String base  = "-fx-background-color: #363636; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: white;";
        String hover = "-fx-background-color: #555555; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: white;";
        backBtn.setStyle(base);
        backBtn.setOnMouseEntered(e -> backBtn.setStyle(hover));
        backBtn.setOnMouseExited(e -> backBtn.setStyle(base));
        backBtn.setOnAction(e -> cardContainer.getChildren().remove(overlay));

        content.getChildren().addAll(iconCircle, title, sub, infoCard, backBtn);
        overlay.getChildren().add(content);

        // Fade in
        overlay.setOpacity(0);
        javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(300), overlay);
        ft.setFromValue(0); ft.setToValue(1);
        cardContainer.getChildren().add(overlay);
        ft.play();
    }

    public static void main(String[] args) { launch(args); }
}
