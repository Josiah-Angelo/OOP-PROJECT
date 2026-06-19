package com.example.userprototype.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class LogoutModal {

    private StackPane modalOverlay;
    private Runnable onConfirm;
    private Runnable onCancel;

    public LogoutModal(Runnable onConfirm, Runnable onCancel) {
        this.onConfirm = onConfirm;
        this.onCancel = onCancel;
        buildView();
    }

    public Node getView() {
        return modalOverlay;
    }

    private void buildView() {
        modalOverlay = new StackPane();
        modalOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");
        
        VBox dialog = new VBox(20);
        dialog.setStyle("-fx-background-color: white; -fx-background-radius: 24px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 20, 0, 0, 10);");
        dialog.setPadding(new Insets(40));
        dialog.setMaxSize(400, 300);
        dialog.setAlignment(Pos.CENTER);
        
        // Icon
        StackPane iconCircle = new StackPane();
        iconCircle.setStyle("-fx-border-color: #60905c; -fx-border-width: 4px; -fx-border-radius: 50%; -fx-background-radius: 50%;");
        iconCircle.setPrefSize(80, 80);
        iconCircle.setMaxSize(80, 80);
        Label qMark = new Label("?");
        qMark.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 40px; -fx-text-fill: #60905c;");
        iconCircle.getChildren().add(qMark);
        
        // Texts
        Label title = new Label("Confirm Logout?");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 24px; -fx-text-fill: #363636;");
        
        Label sub = new Label("Are you sure you want to log out\nof your account?");
        sub.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #363636;");
        sub.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        
        // Buttons
        HBox btnRow = new HBox(15);
        btnRow.setAlignment(Pos.CENTER);
        btnRow.setPadding(new Insets(20, 0, 0, 0));
        
        StackPane cancelBtn = new StackPane();
        cancelBtn.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 10 30; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        cancelBtn.setCursor(Cursor.HAND);
        Label cLbl = new Label("Cancel");
        cLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #363636;");
        cancelBtn.getChildren().add(cLbl);
        cancelBtn.setOnMouseClicked(e -> {
            if(onCancel != null) onCancel.run();
        });
        
        StackPane confirmBtn = new StackPane();
        confirmBtn.setStyle("-fx-background-color: #60905c; -fx-background-radius: 8px; -fx-padding: 10 30; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        confirmBtn.setCursor(Cursor.HAND);
        Label coLbl = new Label("Yes, Logout");
        coLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
        confirmBtn.getChildren().add(coLbl);
        confirmBtn.setOnMouseClicked(e -> {
            com.example.userprototype.db.SessionManager.clearSession();
            if(onConfirm != null) onConfirm.run();
        });
        
        btnRow.getChildren().addAll(cancelBtn, confirmBtn);
        
        dialog.getChildren().addAll(iconCircle, title, sub, btnRow);
        modalOverlay.getChildren().add(dialog);
        
        // Close on clicking outside
        modalOverlay.setOnMouseClicked(e -> {
            if (e.getTarget() == modalOverlay && onCancel != null) {
                onCancel.run();
            }
        });
    }
}