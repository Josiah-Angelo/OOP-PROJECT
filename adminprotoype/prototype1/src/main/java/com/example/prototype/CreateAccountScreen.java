package com.example.prototype;

import javafx.animation.*;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CreateAccountScreen extends Application {

    // ── Palette Configuration Harmonized with Project Standards ──────────
    private static final String CANVAS_BG  = "#232323";
    private static final String INNER_CARD = "#FFFFFF";
    private static final String DARK_TEXT  = "#363636"; // Custom Black Color
    private static final String GREEN_TEXT = "#60915c"; // Custom Green Color
    private static final String GREEN_HOVER= "#4b7348"; // Balanced darker green for hover effects
    private static final String MUTED_GRAY = "#777777";
    private static final String FIELD_BG   = "#F4F4F4";

    private Stage         primaryStage;
    private boolean       passwordVisible = false;
    private PasswordField passwordField;
    private TextField     passwordVisibleField;

    public CreateAccountScreen() {}
    public CreateAccountScreen(Stage stage) { this.primaryStage = stage; }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setResizable(false);
        show();
    }

    public void show() {
        // ── Outer Canvas Frame Dimensions ───────────────────────────────────
        StackPane outerCanvas = new StackPane();
        outerCanvas.setPadding(new Insets(10, 14, 14, 14));
        outerCanvas.setStyle("-fx-background-color: " + CANVAS_BG + ";");

        // ── Card Core Shell Layout ───────────────────────────────────────────
        VBox card = new VBox(0);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30, 50, 30, 50));
        card.setStyle("-fx-background-color: " + INNER_CARD + "; -fx-background-radius: 32;");

        // Top structural anchoring layout spacer
        Region topSpacer = new Region();
        VBox.setVgrow(topSpacer, Priority.ALWAYS);

        // ── Title Header Layout Component ─────────────────────────────────────
        // Font: Poppins, Size: 70px
        Label title = new Label("Create Your Account");
        title.setStyle(
                "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 70px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK_TEXT + ";"
        );
        title.setAlignment(Pos.CENTER);

        // Font: Poppins, Size: 21px
        Label sub = new Label("Fill up the following:");
        sub.setStyle(
                "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 21px;" +
                        "-fx-text-fill: " + DARK_TEXT + ";"
        );
        sub.setAlignment(Pos.CENTER);
        VBox.setMargin(sub, new Insets(6, 0, 32, 0));

        // ── 2-Column Balanced Form Grid ──────────────────────────────────────
        GridPane grid = new GridPane();
        grid.setHgap(32);
        grid.setAlignment(Pos.CENTER);
        grid.setMaxWidth(752); // Exactly matches two 360px columns + 32px gap

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPrefWidth(360); c1.setMinWidth(360);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPrefWidth(360); c2.setMinWidth(360);
        grid.getColumnConstraints().addAll(c1, c2);

        int row = 0;

        // Row 1: Labels (Font: Poppins, Size: 16px via factory)
        grid.add(fieldLabel("Full Name"),  0, row);
        grid.add(fieldLabel("Student ID"), 1, row);
        row++;

        // Row 2: Inputs (Font: Poppins, Size: 16px via factory)
        TextField fullNameField  = pillField("Enter Full Name");
        TextField studentIdField = pillField("Enter your Student ID");
        grid.add(fullNameField,  0, row);
        grid.add(studentIdField, 1, row);
        GridPane.setMargin(fullNameField, new Insets(6, 0, 16, 0));
        GridPane.setMargin(studentIdField, new Insets(6, 0, 16, 0));
        row++;

        // Row 3: Labels
        grid.add(fieldLabel("Course / Section"), 0, row);
        grid.add(fieldLabel("Email"),            1, row);
        row++;

        // Row 4: Inputs
        ComboBox<String> courseBox = buildCourseBox();
        TextField emailField = pillField("Enter Email");
        grid.add(courseBox,  0, row);
        grid.add(emailField, 1, row);
        GridPane.setMargin(courseBox, new Insets(6, 0, 16, 0));
        GridPane.setMargin(emailField, new Insets(6, 0, 16, 0));
        row++;

        // Row 5: Labels
        grid.add(fieldLabel("Password"),      0, row);
        grid.add(fieldLabel("Mobile Number"), 1, row);
        row++;

        // Row 6: Inputs
        HBox pwBox = buildPasswordRow();
        TextField mobileField = pillField("Enter Mobile Number");
        grid.add(pwBox,        0, row);
        grid.add(mobileField,  1, row);
        GridPane.setMargin(pwBox, new Insets(6, 0, 36, 0));
        GridPane.setMargin(mobileField, new Insets(6, 0, 36, 0));

        // ── Sign Up Interactive Action Control Button ────────────────────────
        Button signUpBtn = new Button("Sign Up");
        signUpBtn.setPrefSize(250, 46);
        signUpBtn.setCursor(Cursor.HAND);

        // Font: Poppins, Size: 22px
        String btnBase  = "-fx-background-color: " + GREEN_TEXT + "; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;";
        String btnHover = "-fx-background-color: " + GREEN_HOVER + "; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;";

        signUpBtn.setStyle(btnBase);
        signUpBtn.setOnMouseEntered(e -> signUpBtn.setStyle(btnHover));
        signUpBtn.setOnMouseExited(e  -> signUpBtn.setStyle(btnBase));
        signUpBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override public void handle(ActionEvent e) {
                ScaleTransition p = new ScaleTransition(Duration.millis(100), signUpBtn);
                p.setToX(0.96); p.setToY(0.96);
                p.setAutoReverse(true); p.setCycleCount(2);
                p.setOnFinished(ev -> System.out.println("Sign Up Processed → Name: " + fullNameField.getText()));
                p.play();
            }
        });

        // ── Redirect Interface Hyperlink Setup ──────────────────────────────
        HBox bottomRow = new HBox(4);
        bottomRow.setAlignment(Pos.CENTER);
        VBox.setMargin(bottomRow, new Insets(14, 0, 0, 0));

        // Font: Poppins, Size: 15px
        Label alreadyLbl = new Label("Already have an account?");
        alreadyLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: " + MUTED_GRAY + ";");

        // Font: Poppins, Size: 15px
        Label loginLink = new Label("Login");
        loginLink.setCursor(Cursor.HAND);
        String ls = "-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_TEXT + ";";
        String lh = "-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_TEXT + "; -fx-underline: true;";
        loginLink.setStyle(ls);
        loginLink.setOnMouseEntered(e -> loginLink.setStyle(lh));
        loginLink.setOnMouseExited(e  -> loginLink.setStyle(ls));
        loginLink.setOnMouseClicked(e -> {
            try {
                LoginScreen login = new LoginScreen();
                login.start(primaryStage);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        bottomRow.getChildren().addAll(alreadyLbl, loginLink);

        // Bottom structural anchoring layout spacer
        Region bottomSpacer = new Region();
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        // Assemble all structural layouts inside unified central card
        card.getChildren().addAll(topSpacer, title, sub, grid, signUpBtn, bottomRow, bottomSpacer);

        // ── Base Scene View Transition Setup ─────────────────────────────────
        card.setOpacity(0.0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(350), card);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        outerCanvas.getChildren().add(card);

        Scene scene = new Scene(outerCanvas, 1020, 700);
        primaryStage.setScene(scene);
        primaryStage.setTitle("EcoBottle — Create Account");
        fadeIn.play();
    }

    // =========================================================================
    //  Clean Rounded Form Inputs Factory Builders (Font Restructured to 16px)
    // =========================================================================
    private TextField pillField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefHeight(48);
        tf.setStyle(
                "-fx-background-color: " + FIELD_BG + ";" +
                        "-fx-background-radius: 14;" +
                        "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 16px;" +
                        "-fx-text-fill: " + DARK_TEXT + ";" +
                        "-fx-prompt-text-fill: " + MUTED_GRAY + ";" +
                        "-fx-padding: 0 18 0 18;"
        );
        return tf;
    }

    private ComboBox<String> buildCourseBox() {
        ComboBox<String> box = new ComboBox<>();
        box.getItems().addAll("BSIT - 1A", "BSIT - 1B", "BSIT - 2A", "BSIT - 2B", "BSCS - 1A", "BSCS - 2A");
        box.setPromptText("Select Course/Section");
        box.setMaxWidth(Double.MAX_VALUE);
        box.setPrefHeight(48);
        box.setStyle(
                "-fx-background-color: " + FIELD_BG + ";" +
                        "-fx-background-radius: 14;" +
                        "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 16px;" +
                        "-fx-text-fill: " + DARK_TEXT + ";" +
                        "-fx-prompt-text-fill: " + MUTED_GRAY + ";" +
                        "-fx-padding: 0 10 0 10;"
        );
        return box;
    }

    private HBox buildPasswordRow() {
        HBox box = new HBox(0);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPrefHeight(48);
        box.setPadding(new Insets(0, 16, 0, 18));
        box.setStyle("-fx-background-color: " + FIELD_BG + "; -fx-background-radius: 14;");

        passwordField = new PasswordField();
        passwordField.setPromptText("Enter Password");
        passwordField.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 16px;" +
                        "-fx-text-fill: " + DARK_TEXT + ";" +
                        "-fx-prompt-text-fill: " + MUTED_GRAY + ";" +
                        "-fx-padding: 0;"
        );
        HBox.setHgrow(passwordField, Priority.ALWAYS);

        passwordVisibleField = new TextField();
        passwordVisibleField.setPromptText("Enter Password");
        passwordVisibleField.setStyle(passwordField.getStyle());
        passwordVisibleField.setVisible(false);
        passwordVisibleField.setManaged(false);
        HBox.setHgrow(passwordVisibleField, Priority.ALWAYS);

        passwordField.textProperty().addListener((obs, o, n) -> {
            if (!passwordVisibleField.isFocused()) passwordVisibleField.setText(n);
        });
        passwordVisibleField.textProperty().addListener((obs, o, n) -> {
            if (!passwordField.isFocused()) passwordField.setText(n);
        });

        Label eyeBtn = new Label("👁");
        eyeBtn.setStyle("-fx-font-size: 16px; -fx-cursor: hand; -fx-text-fill: " + MUTED_GRAY + ";");
        eyeBtn.setOnMouseClicked(e -> {
            passwordVisible = !passwordVisible;
            if (passwordVisible) {
                passwordVisibleField.setText(passwordField.getText());
                passwordField.setVisible(false); passwordField.setManaged(false);
                passwordVisibleField.setVisible(true); passwordVisibleField.setManaged(true);
                eyeBtn.setStyle("-fx-font-size: 16px; -fx-cursor: hand; -fx-text-fill: " + GREEN_TEXT + ";");
            } else {
                passwordField.setText(passwordVisibleField.getText());
                passwordVisibleField.setVisible(false); passwordVisibleField.setManaged(false);
                passwordField.setVisible(true); passwordField.setManaged(true);
                eyeBtn.setStyle("-fx-font-size: 16px; -fx-cursor: hand; -fx-text-fill: " + MUTED_GRAY + ";");
            }
        });

        box.getChildren().addAll(passwordField, passwordVisibleField, eyeBtn);
        return box;
    }

    private Label fieldLabel(String text) {
        Label l = new Label(text);
        l.setStyle(
                "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + DARK_TEXT + ";"
        );
        return l;
    }

    public static void main(String[] args) { launch(args); }
}