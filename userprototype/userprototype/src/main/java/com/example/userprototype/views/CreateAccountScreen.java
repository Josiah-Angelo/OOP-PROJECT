package com.example.userprototype.views;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.control.CheckBox;

import java.io.InputStream;

public class CreateAccountScreen {

    private static final String MUTED_GRAY = "#888888";
    private static final String GREEN_TEXT = "#60915c";
    private static final String GREEN_HOVER = "#71A86C";
    private static final String BORDER_STROKE = "#D1D1D1";
    private static final String FIELD_BG = "#FAFAFA";

    // Reusable UI Nodes
    private TextField fullNameField, studentIdField, courseField, emailField, mobileField;
    private PasswordField passwordField;
    private javafx.scene.shape.SVGPath togglePwIcon;
    private TextField visiblePwField;
    private Stage primaryStage;

    public CreateAccountScreen() {}

    public CreateAccountScreen(Stage stage) {
        this.primaryStage = stage;
    }

    public void show() {
        if (primaryStage != null) {
            start(primaryStage);
        }
    }

    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        // ── Main Scene Layer Architecture ────────────────────────────────────
        StackPane outerCanvas = new StackPane();
        outerCanvas.setStyle("-fx-background-color: transparent;");

        // Unified Registration Surface Card
        VBox card = new VBox(0);
        card.setMaxSize(960, 680); // Strict dimensional limits
        card.setMinSize(960, 680);
        card.setPadding(new Insets(20, 60, 40, 60)); // Inner structural padding
        card.setStyle(
                "-fx-background-color: white; " +
                "-fx-background-radius: 20px; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 30, 0, 0, 15);"
        );
        card.setAlignment(Pos.TOP_CENTER);

        // Top layout anchoring spacer
        Region topSpacer = new Region();
        VBox.setVgrow(topSpacer, Priority.ALWAYS);

        // -- Textual Header Setup ---------------------------------------------
        // Font: Poppins, Size: 42px, Bold
        Label title = new Label("Let's Create an Account");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 42px; -fx-font-weight: bold; -fx-text-fill: #363636;");
        VBox.setMargin(title, new Insets(0, 0, -4, 0)); // Tighten leading space below title

        // Font: Poppins, Size: 18px
        Label sub = new Label("Sign up to join our eco-community!");
        sub.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 18px; -fx-text-fill: " + GREEN_TEXT + ";");
        VBox.setMargin(sub, new Insets(0, 0, 30, 0));

        // ── Data Entry Grid Layout Engine ────────────────────────────────────
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(32); // Horizontal column gutters
        grid.setVgap(2);  // Keep zero vertical gap to strictly control label-to-input flow
        
        // Define exact grid column geometries for 2-col layout
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col1, col2);

        int row = 0;

        // Row 1: Labels
        grid.add(fieldLabel("Full Name"),  0, row);
        grid.add(fieldLabel("Student ID"), 1, row);
        row++;

        // Row 2: Inputs
        fullNameField  = pillField("Juan Dela Cruz");
        studentIdField = pillField("e.g. 2023-00000-SR-0");
        grid.add(fullNameField,  0, row);
        grid.add(studentIdField, 1, row);
        GridPane.setMargin(fullNameField, new Insets(6, 0, 20, 0)); // Downward bottom margin spacing block
        GridPane.setMargin(studentIdField, new Insets(6, 0, 20, 0));
        row++;

        // Row 3: Labels
        grid.add(fieldLabel("Course / Section"), 0, row);
        grid.add(fieldLabel("Email"),          1, row);
        row++;

        // Row 4: Inputs
        courseField = pillField("e.g. BSCS-1A");
        emailField  = pillField("e.g. juandelacruz@gmail.com");
        grid.add(courseField, 0, row);
        grid.add(emailField,  1, row);
        GridPane.setMargin(courseField, new Insets(6, 0, 20, 0));
        GridPane.setMargin(emailField, new Insets(6, 0, 20, 0));
        row++;

        // Row 5: Labels
        grid.add(fieldLabel("Password"),      0, row);
        grid.add(fieldLabel("Mobile Number"), 1, row);
        row++;

        // Row 6: Inputs
        HBox pwBox = buildPasswordRow();
        mobileField = pillField("Enter Mobile Number");
        mobileField.textProperty().addListener((obs, oldV, newV) -> {
            if (!newV.matches("\\d*")) {
                mobileField.setText(newV.replaceAll("[^\\d]", ""));
            }
        });
        grid.add(pwBox,        0, row);
        grid.add(mobileField,  1, row);
        GridPane.setMargin(pwBox, new Insets(6, 0, 36, 0));
        GridPane.setMargin(mobileField, new Insets(6, 0, 36, 0));

        // ── Data Privacy Setup ────────────────────────
        CheckBox privacyCb = new CheckBox();
        privacyCb.setCursor(Cursor.HAND);
        
        Label privacyPrefix = new Label("I acknowledge the ");
        privacyPrefix.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: " + MUTED_GRAY + ";");
        
        Label privacyLink = new Label("Data Privacy Policy");
        privacyLink.setCursor(Cursor.HAND);
        String pLinkS = "-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_TEXT + ";";
        String pLinkH = "-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_TEXT + "; -fx-underline: true;";
        privacyLink.setStyle(pLinkS);
        privacyLink.setOnMouseEntered(e -> privacyLink.setStyle(pLinkH));
        privacyLink.setOnMouseExited(e -> privacyLink.setStyle(pLinkS));
        privacyLink.setOnMouseClicked(e -> {
            com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(
                com.example.userprototype.components.CustomAlert.Type.INFORMATION,
                "Privacy Policy",
                "We are committed to protecting your personal data. By using this application, you acknowledge that we may collect and use your data for analytical and functional purposes as outlined in our privacy policy."
            );
            alert.showAndWait();
        });
        
        HBox privacyBox = new HBox(5);
        privacyBox.setAlignment(Pos.CENTER);
        privacyBox.getChildren().addAll(privacyCb, privacyPrefix, privacyLink);
        VBox.setMargin(privacyBox, new Insets(0, 0, 20, 0));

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
                String studentId = studentIdField.getText();
                String course = courseField.getText();
                String password = passwordField.getText();

                boolean valid = true;
                
                StringBuilder errorMsg = new StringBuilder();

                // Student ID validation format: e.g. 2023-00000-SR-0
                if (!studentId.matches("^\\d{4}-\\d{5}-SR-\\d$")) {
                    studentIdField.setStyle(studentIdField.getStyle() + "-fx-border-color: red; -fx-border-radius: 14;");
                    valid = false;
                    errorMsg.append("- Student ID must follow the format 'YYYY-NNNNN-SR-0'.\n");
                } else {
                    studentIdField.setStyle(studentIdField.getStyle().replace("-fx-border-color: red; -fx-border-radius: 14;", ""));
                }

                // Full Name validation
                if (fullNameField.getText().trim().isEmpty() || !fullNameField.getText().matches("^[A-Za-z\\s\\.\\-]+$")) {
                    fullNameField.setStyle(fullNameField.getStyle() + "-fx-border-color: red; -fx-border-radius: 14;");
                    valid = false;
                    errorMsg.append("- Full Name must only contain letters, spaces, and standard name characters.\n");
                } else {
                    fullNameField.setStyle(fullNameField.getStyle().replace("-fx-border-color: red; -fx-border-radius: 14;", ""));
                }

                // Course validation (e.g. BSIT 3-2)
                if (!course.matches("^[A-Za-z]+\\s\\d-\\d$")) {
                    courseField.setStyle(courseField.getStyle() + "-fx-border-color: red; -fx-border-radius: 14;");
                    valid = false;
                    errorMsg.append("- Course/Section must follow the format 'COURSE Y-S' (e.g. BSIT 3-2).\n");
                } else {
                    courseField.setStyle(courseField.getStyle().replace("-fx-border-color: red; -fx-border-radius: 14;", ""));
                }

                // Email validation (e.g. juandelacruz@gmail.com)
                if (!emailField.getText().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    emailField.setStyle(emailField.getStyle() + "-fx-border-color: red; -fx-border-radius: 14;");
                    valid = false;
                    errorMsg.append("- A valid Email address is required.\n");
                } else {
                    emailField.setStyle(emailField.getStyle().replace("-fx-border-color: red; -fx-border-radius: 14;", ""));
                }

                // Mobile validation (e.g. 09xxxxxxxxx)
                if (!mobileField.getText().matches("^09\\d{9}$")) {
                    mobileField.setStyle(mobileField.getStyle() + "-fx-border-color: red; -fx-border-radius: 14;");
                    valid = false;
                    errorMsg.append("- Mobile Number must be an 11-digit number starting with 09.\n");
                } else {
                    mobileField.setStyle(mobileField.getStyle().replace("-fx-border-color: red; -fx-border-radius: 14;", ""));
                }

                // Password validation: 8 chars, 1 lower, 1 upper, 1 number, 1 symbol
                if (!password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[\\W_]).{8,}$")) {
                    pwBox.setStyle(pwBox.getStyle() + "-fx-border-color: red; -fx-border-radius: 14;");
                    valid = false;
                    errorMsg.append("- Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one symbol.\n");
                } else {
                    pwBox.setStyle(pwBox.getStyle().replace("-fx-border-color: red; -fx-border-radius: 14;", ""));
                }

                if (!privacyCb.isSelected()) {
                    valid = false;
                    errorMsg.append("- You must acknowledge the Data Privacy Policy to register.\n");
                }

                if (!valid) {
                    com.example.userprototype.components.AlertPopup.showWarning(primaryStage, errorMsg.toString());
                    return; // Stop processing if validation fails
                }

                ScaleTransition p = new ScaleTransition(Duration.millis(100), signUpBtn);
                p.setToX(0.96); p.setToY(0.96);
                p.setAutoReverse(true); p.setCycleCount(2);
                p.setOnFinished(ev -> {
                    // Clear previous conflict red borders
                    studentIdField.setStyle(studentIdField.getStyle().replace("-fx-border-color: red; -fx-border-radius: 14;", ""));
                    mobileField.setStyle(mobileField.getStyle().replace("-fx-border-color: red; -fx-border-radius: 14;", ""));
                    fullNameField.setStyle(fullNameField.getStyle().replace("-fx-border-color: red; -fx-border-radius: 14;", ""));
                    emailField.setStyle(emailField.getStyle().replace("-fx-border-color: red; -fx-border-radius: 14;", ""));

                    boolean conflict = false;
                    StringBuilder conflictMsg = new StringBuilder();

                    com.example.userprototype.db.DataStore.Student existingStudent = com.example.userprototype.db.DataStore.getStudent(studentId);
                    if (existingStudent != null) {
                        studentIdField.setStyle(studentIdField.getStyle() + "-fx-border-color: red; -fx-border-radius: 14;");
                        conflict = true;
                        conflictMsg.append("- Student ID is already registered").append(existingStudent.isDeleted ? " (Suspended account)" : "").append(".\n");
                    }

                    com.example.userprototype.db.DataStore.Student existingMobile = com.example.userprototype.db.DataStore.getStudentByMobile(mobileField.getText());
                    if (existingMobile != null) {
                        mobileField.setStyle(mobileField.getStyle() + "-fx-border-color: red; -fx-border-radius: 14;");
                        conflict = true;
                        conflictMsg.append("- Mobile Number is already registered").append(existingMobile.isDeleted ? " (Suspended account)" : "").append(".\n");
                    }

                    com.example.userprototype.db.DataStore.Student existingName = com.example.userprototype.db.DataStore.getStudentByName(fullNameField.getText());
                    if (existingName != null) {
                        fullNameField.setStyle(fullNameField.getStyle() + "-fx-border-color: red; -fx-border-radius: 14;");
                        conflict = true;
                        conflictMsg.append("- Full Name is already registered").append(existingName.isDeleted ? " (Suspended account)" : "").append(".\n");
                    }

                    com.example.userprototype.db.DataStore.Student existingEmail = com.example.userprototype.db.DataStore.getStudentByEmail(emailField.getText());
                    if (existingEmail != null && !emailField.getText().trim().isEmpty()) {
                        emailField.setStyle(emailField.getStyle() + "-fx-border-color: red; -fx-border-radius: 14;");
                        conflict = true;
                        conflictMsg.append("- Email is already registered").append(existingEmail.isDeleted ? " (Suspended account)" : "").append(".\n");
                    }

                    if (conflict) {
                        com.example.userprototype.components.AlertPopup.showError(primaryStage, "Registration Failed:\n" + conflictMsg.toString());
                        return;
                    }

                    boolean success = com.example.userprototype.db.DataStore.addStudent(studentId, fullNameField.getText(), course, emailField.getText(), mobileField.getText(), password);
                    if (!success) {
                        com.example.userprototype.components.AlertPopup.showError(primaryStage, "Registration Failed: A database error occurred or credentials are in use.");
                        return;
                    }
                    
                    System.out.println("Sign Up Processed ? Name: " + fullNameField.getText());
                    com.example.userprototype.components.AlertPopup.showSuccess(primaryStage, "Created an account successfully!");
                    
                    com.example.userprototype.components.SecuritySetupPopup secPopup = new com.example.userprototype.components.SecuritySetupPopup(studentId, 
                        () -> {
                            // On Complete
                            try { new LoginScreen().start(primaryStage); } catch (Exception ex) {}
                        }, 
                        () -> {
                            // On Skip
                            try { new LoginScreen().start(primaryStage); } catch (Exception ex) {}
                        }
                    );
                    
                    // Show over the main card
                    outerCanvas.getChildren().add(secPopup);
                });
                p.play();
            }
        });

        // -- Redirect Interface Hyperlink Setup ------------------------------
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
        card.getChildren().addAll(topSpacer, title, sub, grid, privacyBox, signUpBtn, bottomRow, bottomSpacer);

        // ── Base Scene View Transition Setup ─────────────────────────────────
        card.setOpacity(0.0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(350), card);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        outerCanvas.getChildren().add(card);

        double width = primaryStage.getScene() != null ? primaryStage.getScene().getWidth() : 1280;
        double height = primaryStage.getScene() != null ? primaryStage.getScene().getHeight() : 800;
        Scene scene = new Scene(outerCanvas, width, height);
        primaryStage.setScene(scene);
        com.example.userprototype.components.AppConfig.applyWindowSettings(primaryStage);
        primaryStage.setTitle("Sprout — Create Account");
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
                "-fx-border-color: " + BORDER_STROKE + ";" +
                "-fx-border-radius: 14; -fx-background-radius: 14;" +
                "-fx-padding: 0 16; -fx-font-family: 'Poppins'; -fx-font-size: 16px;"
        );
        return tf;
    }

    private Label fieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #363636;");
        return lbl;
    }

    // =========================================================================
    //  Password Toggle Architecture Builder
    // =========================================================================
    private HBox buildPasswordRow() {
        HBox box = new HBox();
        box.setAlignment(Pos.CENTER_RIGHT);
        box.setStyle(
            "-fx-background-color: " + FIELD_BG + ";" +
            "-fx-border-color: " + BORDER_STROKE + ";" +
            "-fx-border-radius: 14; -fx-background-radius: 14;"
        );
        box.setPrefHeight(48);

        StackPane inputStack = new StackPane();
        HBox.setHgrow(inputStack, Priority.ALWAYS);

        passwordField = new PasswordField();
        passwordField.setPromptText("Enter Password");
        // No borders on internal inputs
        passwordField.setStyle("-fx-background-color: transparent; -fx-padding: 0 16; -fx-font-family: 'Poppins'; -fx-font-size: 16px;");

        visiblePwField = new TextField();
        visiblePwField.setPromptText("Enter Password");
        visiblePwField.setStyle("-fx-background-color: transparent; -fx-padding: 0 16; -fx-font-family: 'Poppins'; -fx-font-size: 16px;");
        visiblePwField.setVisible(false);

        passwordField.textProperty().bindBidirectional(visiblePwField.textProperty());

        inputStack.getChildren().addAll(passwordField, visiblePwField);

        togglePwIcon = new javafx.scene.shape.SVGPath();
        togglePwIcon.setContent("M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.43-4.75-1.73-4.39-6-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z");
        togglePwIcon.setFill(Color.web(MUTED_GRAY));

        StackPane iconPane = new StackPane(togglePwIcon);
        iconPane.setPrefSize(40, 40);
        iconPane.setPadding(new Insets(0, 16, 0, 10));
        iconPane.setCursor(Cursor.HAND);
        iconPane.setOnMouseClicked(e -> togglePassword());

        box.getChildren().addAll(inputStack, iconPane);
        return box;
    }

    private void togglePassword() {
        boolean isHidden = passwordField.isVisible();
        if (isHidden) {
            passwordField.setVisible(false);
            visiblePwField.setVisible(true);
            togglePwIcon.setContent("M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z");
        } else {
            passwordField.setVisible(true);
            visiblePwField.setVisible(false);
            togglePwIcon.setContent("M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.43-4.75-1.73-4.39-6-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z");
        }
    }

    private Image loadIcon(String filename) {
        try {
            InputStream is = getClass().getResourceAsStream("/com/example/userprototype/icons/" + filename);
            if (is != null) { return new Image(is); }
        } catch (Exception e) {}
        // Fallback transparent 1x1 image
        return new Image("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=");
    }
}
