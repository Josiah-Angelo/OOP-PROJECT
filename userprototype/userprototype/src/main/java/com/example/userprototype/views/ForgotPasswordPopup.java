package com.example.userprototype.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import com.example.userprototype.db.DataStore;

public class ForgotPasswordPopup {

    private StackPane modalOverlay;
    private Runnable onClose;
    
    // Internal state
    private int step = 1;
    private DataStore.Student matchedStudent = null;
    private DataStore.Admin matchedAdmin = null;

    private VBox dialog;

    public ForgotPasswordPopup(Runnable onClose) {
        this.onClose = onClose;
        buildView();
    }

    public Node getView() {
        return modalOverlay;
    }

    private void buildView() {
        modalOverlay = new StackPane();
        modalOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        dialog = new VBox(20);
        dialog.setStyle("-fx-background-color: white; -fx-background-radius: 24px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 20, 0, 0, 10);");
        dialog.setPadding(new Insets(40));
        dialog.setMaxWidth(400);
        dialog.setMaxHeight(Region.USE_PREF_SIZE);
        dialog.setAlignment(Pos.CENTER);

        // Close on clicking outside
        modalOverlay.setOnMouseClicked(e -> {
            if (e.getTarget() == modalOverlay && onClose != null) {
                onClose.run();
            }
        });

        renderStep1();
        
        modalOverlay.getChildren().add(dialog);
    }

    private void renderStep1() {
        dialog.getChildren().clear();

        Label title = new Label("Forgot Password");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 24px; -fx-text-fill: #363636;");

        Label sub = new Label("Please enter your Full Name to continue.");
        sub.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #363636;");
        sub.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        VBox nameBox = createTextField("Full Name", "e.g. Juan Dela Cruz", false);
        TextField nameField = (TextField) nameBox.getChildren().get(1);

        StackPane nextBtn = createButton("Next");
        nextBtn.setOnMouseClicked(e -> {
            String name = nameField.getText();
            if (name == null || name.trim().isEmpty()) {
                showError("Please enter your name.");
                return;
            }
            
            matchedStudent = DataStore.getStudentByName(name.trim());
            if (matchedStudent == null) {
                matchedAdmin = DataStore.getAdminByName(name.trim());
            }

            if (matchedStudent == null && matchedAdmin == null) {
                showError("Account not found. Please check your spelling.");
                return;
            }

            // Ensure they have security questions set up
            boolean hasQuestions = false;
            if (matchedStudent != null) {
                hasQuestions = (matchedStudent.luckyNumber != null && !matchedStudent.luckyNumber.isEmpty());
            } else {
                hasQuestions = (matchedAdmin.luckyNumber != null && !matchedAdmin.luckyNumber.isEmpty());
            }

            if (!hasQuestions) {
                showError("You have not set up security questions. Please contact support.");
                return;
            }

            step = 2;
            renderStep2();
        });

        StackPane cancelBtn = createCancelButton();

        HBox btnRow = new HBox(15);
        btnRow.setAlignment(Pos.CENTER);
        btnRow.setPadding(new Insets(20, 0, 0, 0));
        btnRow.getChildren().addAll(cancelBtn, nextBtn);

        dialog.getChildren().addAll(title, sub, nameBox, btnRow);
    }

    private void renderStep2() {
        dialog.getChildren().clear();

        Label title = new Label("Security Questions");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 24px; -fx-text-fill: #363636;");

        Label sub = new Label("Answer your security questions to reset.");
        sub.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #363636;");

        VBox luckyBox = createTextField("What is your lucky number?", "e.g. 7", true);
        VBox cityBox = createTextField("What city were you born in?", "e.g. Calamba", false);
        VBox nickBox = createTextField("What was your childhood nickname?", "e.g. Fred", false);

        StackPane verifyBtn = createButton("Verify");
        verifyBtn.setOnMouseClicked(e -> {
            String ans1 = ((TextField)luckyBox.getChildren().get(1)).getText();
            String ans2 = ((TextField)cityBox.getChildren().get(1)).getText();
            String ans3 = ((TextField)nickBox.getChildren().get(1)).getText();

            String real1, real2, real3;
            if (matchedStudent != null) {
                real1 = matchedStudent.luckyNumber;
                real2 = matchedStudent.birthCity;
                real3 = matchedStudent.childhoodNickname;
            } else {
                real1 = matchedAdmin.luckyNumber;
                real2 = matchedAdmin.birthCity;
                real3 = matchedAdmin.childhoodNickname;
            }

            if (ans1.equals(real1) && ans2.equalsIgnoreCase(real2) && ans3.equalsIgnoreCase(real3)) {
                step = 3;
                renderStep3();
            } else {
                showError("Incorrect answers. Please try again.");
            }
        });

        StackPane cancelBtn = createCancelButton();

        HBox btnRow = new HBox(15);
        btnRow.setAlignment(Pos.CENTER);
        btnRow.setPadding(new Insets(20, 0, 0, 0));
        btnRow.getChildren().addAll(cancelBtn, verifyBtn);

        dialog.getChildren().addAll(title, sub, luckyBox, cityBox, nickBox, btnRow);
    }

    private void renderStep3() {
        dialog.getChildren().clear();

        Label title = new Label("Reset Password");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 24px; -fx-text-fill: #363636;");

        VBox newPwdBox = createPasswordField("New Password", "Enter new password");
        VBox confirmPwdBox = createPasswordField("Confirm Password", "Confirm new password");

        StackPane saveBtn = createButton("Reset");
        saveBtn.setOnMouseClicked(e -> {
            StackPane sp1 = (StackPane) newPwdBox.getChildren().get(1);
            StackPane sp2 = (StackPane) confirmPwdBox.getChildren().get(1);
            String p1 = ((PasswordField) sp1.getChildren().get(0)).getText();
            String p2 = ((PasswordField) sp2.getChildren().get(0)).getText();

            if (p1 == null || p1.trim().isEmpty()) {
                showError("Password cannot be empty.");
                return;
            }

            if (!p1.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[\\W_]).{8,}$")) {
                showError("Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one symbol.");
                return;
            }

            if (!p1.equals(p2)) {
                showError("Passwords do not match.");
                return;
            }

            if (matchedStudent != null) {
                DataStore.updateStudentPassword(matchedStudent.id, p1);
            } else {
                DataStore.updateAdminPassword(matchedAdmin.id, p1);
            }

            com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(com.example.userprototype.components.CustomAlert.Type.INFORMATION, "Password Reset", "Your password has been reset successfully. Please log in.");
            alert.showAndWait();

            if (onClose != null) onClose.run();
        });

        StackPane cancelBtn = createCancelButton();

        HBox btnRow = new HBox(15);
        btnRow.setAlignment(Pos.CENTER);
        btnRow.setPadding(new Insets(20, 0, 0, 0));
        btnRow.getChildren().addAll(cancelBtn, saveBtn);

        dialog.getChildren().addAll(title, newPwdBox, confirmPwdBox, btnRow);
    }

    private void showError(String msg) {
        com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(com.example.userprototype.components.CustomAlert.Type.ERROR, "Error", msg);
        alert.showAndWait();
    }

    private VBox createTextField(String label, String prompt, boolean numberOnly) {
        VBox box = new VBox(5);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #60905c;");
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: #f9f9f9; -fx-border-color: #e0e0e0; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-font-family: 'Poppins'; -fx-padding: 10 12;");
        tf.setMaxWidth(300);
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

    private VBox createPasswordField(String label, String prompt) {
        VBox box = new VBox(5);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #60905c;");
        
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.setStyle("-fx-background-color: transparent; -fx-font-family: 'Poppins'; -fx-padding: 0;");
        
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: transparent; -fx-font-family: 'Poppins'; -fx-padding: 0;");
        tf.setVisible(false);
        tf.setManaged(false);
        
        tf.textProperty().bindBidirectional(pf.textProperty());

        Label eyeBtn = new Label("👁");
        eyeBtn.setStyle("-fx-font-size: 14px; -fx-cursor: hand; -fx-text-fill: #cccccc;");
        eyeBtn.setPadding(new Insets(0, 5, 0, 0));
        
        StackPane.setAlignment(eyeBtn, Pos.CENTER_RIGHT);
        
        eyeBtn.setOnMouseClicked(e -> {
            boolean isVisible = tf.isVisible();
            if (isVisible) {
                tf.setVisible(false);
                tf.setManaged(false);
                pf.setVisible(true);
                pf.setManaged(true);
                eyeBtn.setStyle("-fx-font-size: 14px; -fx-cursor: hand; -fx-text-fill: #cccccc;");
            } else {
                pf.setVisible(false);
                pf.setManaged(false);
                tf.setVisible(true);
                tf.setManaged(true);
                eyeBtn.setStyle("-fx-font-size: 14px; -fx-cursor: hand; -fx-text-fill: #60905c;");
            }
        });

        StackPane fieldContainer = new StackPane(pf, tf, eyeBtn);
        fieldContainer.setStyle("-fx-background-color: #f9f9f9; -fx-border-color: #e0e0e0; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 10 12;");
        fieldContainer.setMaxWidth(300);

        box.getChildren().addAll(lbl, fieldContainer);
        return box;
    }

    private StackPane createButton(String text) {
        StackPane btn = new StackPane();
        btn.setStyle("-fx-background-color: #60905c; -fx-background-radius: 8px; -fx-padding: 10 20;");
        btn.setCursor(Cursor.HAND);
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
        btn.getChildren().add(lbl);
        return btn;
    }

    private StackPane createCancelButton() {
        StackPane btn = new StackPane();
        btn.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 10 20;");
        btn.setCursor(Cursor.HAND);
        Label lbl = new Label("Cancel");
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #363636;");
        btn.getChildren().add(lbl);
        btn.setOnMouseClicked(e -> {
            if (onClose != null) onClose.run();
        });
        return btn;
    }
}
