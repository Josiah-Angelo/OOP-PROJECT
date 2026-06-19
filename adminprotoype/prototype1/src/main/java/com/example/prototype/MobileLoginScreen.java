package com.example.prototype;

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
        stage.setResizable(false);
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
        canvasOverlay.setMouseTransparent(false); // Keeps interaction tracking active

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
        forgotPw.setOnMouseClicked(e -> System.out.println("Forgot Password clicked"));

        remRow.getChildren().addAll(rememberMe, spacer, forgotPw);

        // ── Action Confirmation Submit Button ────────────────────────────────
        Button loginBtn = new Button("Login");
        loginBtn.setPrefSize(250, 46);
        loginBtn.setCursor(Cursor.HAND);

        // Font: Poppins, Size: 22px
        String btnBase  = "-fx-background-color: " + GREEN_TEXT + "; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;";
        String btnHover = "-fx-background-color: " + GREEN_HOVER + "; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;";

        loginBtn.setStyle(btnBase);
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(btnHover));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(btnBase));
        loginBtn.setOnAction(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), loginBtn);
            st.setToX(0.96); st.setToY(0.96); st.setAutoReverse(true); st.setCycleCount(2);
            st.play();
            System.out.println("Login submit → Mobile: " + mobileField.getText());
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

        Scene scene = new Scene(outerCanvas, 1020, 700);
        primaryStage.setScene(scene);
        primaryStage.setTitle("EcoBottle — Login");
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
        } else {
            passwordField.setText(passwordVisible_field.getText());
            passwordVisible_field.setVisible(false);
            passwordVisible_field.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            eyeBtn.setStyle("-fx-font-size: 18px; -fx-cursor: hand; -fx-text-fill: " + ICON_GRAY + ";");
        }
    }

    public static void main(String[] args) { launch(args); }
}