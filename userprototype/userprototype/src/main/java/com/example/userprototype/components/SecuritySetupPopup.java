package com.example.userprototype.components;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.util.Duration;

public class SecuritySetupPopup extends StackPane {

    public SecuritySetupPopup(String studentId, Runnable onComplete, Runnable onSkip) {
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox dialogBox = new VBox(20);
        dialogBox.setStyle("-fx-background-color: white; -fx-background-radius: 20px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);");
        dialogBox.setPadding(new Insets(40, 40, 30, 40));
        dialogBox.setMaxWidth(450);
        dialogBox.setMinWidth(450);
        dialogBox.setMaxHeight(Region.USE_PREF_SIZE);
        dialogBox.setAlignment(Pos.TOP_CENTER);

        Label titleLabel = new Label("Set Up Security Questions");
        titleLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: 900; -fx-font-size: 24px; -fx-text-fill: #363636;");
        
        Label descLabel = new Label("Secure your account in case you forget your password. You can also do this later in Settings.");
        descLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #5a5a5a;");
        descLabel.setWrapText(true);
        descLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        VBox form = new VBox(15);
        form.setAlignment(Pos.TOP_LEFT);

        Label q1Lbl = new Label("What is your lucky number?");
        q1Lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: #363636;");
        TextField a1Field = new TextField();
        a1Field.setPromptText("e.g. 7");
        a1Field.setStyle("-fx-font-family: 'Poppins'; -fx-background-color: #f0f0f0; -fx-background-radius: 8px; -fx-padding: 8 12;");
        a1Field.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                a1Field.setText(newVal.replaceAll("[^\\d]", ""));
            }
        });

        Label q2Lbl = new Label("What city were you born in?");
        q2Lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: #363636;");
        TextField a2Field = new TextField();
        a2Field.setPromptText("e.g. Calamba");
        a2Field.setStyle("-fx-font-family: 'Poppins'; -fx-background-color: #f0f0f0; -fx-background-radius: 8px; -fx-padding: 8 12;");

        Label q3Lbl = new Label("What was your childhood nickname?");
        q3Lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: #363636;");
        TextField a3Field = new TextField();
        a3Field.setPromptText("e.g. Fred");
        a3Field.setStyle("-fx-font-family: 'Poppins'; -fx-background-color: #f0f0f0; -fx-background-radius: 8px; -fx-padding: 8 12;");

        form.getChildren().addAll(q1Lbl, a1Field, q2Lbl, a2Field, q3Lbl, a3Field);

        HBox btnRow = new HBox(15);
        btnRow.setAlignment(Pos.CENTER);
        btnRow.setPadding(new Insets(20, 0, 0, 0));

        StackPane skipBtn = new StackPane();
        skipBtn.setCursor(Cursor.HAND);
        skipBtn.setStyle("-fx-background-color: #f0f0f0; -fx-background-radius: 8px;");
        skipBtn.setPrefSize(140, 40);
        Label skipLbl = new Label("Set Up Later");
        skipLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: #5a5a5a;");
        skipBtn.getChildren().add(skipLbl);
        skipBtn.setOnMouseClicked(e -> closeWithAnimation(onSkip));

        StackPane saveBtn = new StackPane();
        saveBtn.setCursor(Cursor.HAND);
        saveBtn.setStyle("-fx-background-color: #60915c; -fx-background-radius: 8px;");
        saveBtn.setPrefSize(140, 40);
        Label saveLbl = new Label("Save & Finish");
        saveLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: white;");
        saveBtn.getChildren().add(saveLbl);
        
        saveBtn.setOnMouseClicked(e -> {
            if (a1Field.getText().trim().isEmpty() ||
                a2Field.getText().trim().isEmpty() ||
                a3Field.getText().trim().isEmpty()) {
                com.example.userprototype.components.AlertPopup.showWarning((javafx.stage.Stage) getScene().getWindow(), "Please answer all security questions.");
                return;
            }
            com.example.userprototype.db.DataStore.setStudentSecurityQuestions(
                studentId,
                a1Field.getText().trim(),
                a2Field.getText().trim(),
                a3Field.getText().trim()
            );
            closeWithAnimation(onComplete);
        });

        btnRow.getChildren().addAll(skipBtn, saveBtn);

        dialogBox.getChildren().addAll(titleLabel, descLabel, form, btnRow);
        
        getChildren().add(dialogBox);
        
        // Initial animation
        dialogBox.setOpacity(0);
        dialogBox.setTranslateY(30);
        FadeTransition ft = new FadeTransition(Duration.millis(300), dialogBox);
        ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(300), dialogBox);
        tt.setToY(0);
        tt.setInterpolator(Interpolator.EASE_OUT);
        new ParallelTransition(ft, tt).play();
    }

    private void closeWithAnimation(Runnable onClosed) {
        Node dialogBox = getChildren().get(0);
        FadeTransition ft = new FadeTransition(Duration.millis(200), dialogBox);
        ft.setToValue(0);
        TranslateTransition tt = new TranslateTransition(Duration.millis(200), dialogBox);
        tt.setToY(30);
        ParallelTransition pt = new ParallelTransition(ft, tt);
        
        FadeTransition bgFade = new FadeTransition(Duration.millis(200), this);
        bgFade.setToValue(0);
        
        ParallelTransition allPt = new ParallelTransition(pt, bgFade);
        allPt.setOnFinished(e -> {
            if (onClosed != null) onClosed.run();
        });
        allPt.play();
    }
}
