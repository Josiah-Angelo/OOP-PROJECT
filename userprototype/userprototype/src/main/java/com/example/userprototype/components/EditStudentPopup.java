package com.example.userprototype.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class EditStudentPopup {

    private String id, name, course, email;

    public EditStudentPopup(String id, String name, String course, String email) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.email = email;
    }

    public void show(Stage owner) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(owner);
        stage.setTitle("Edit Student");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: white;");

        Label title = new Label("Edit Student Details");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 24px;");

        TextField idField = new TextField(id);
        idField.setPromptText("Student ID");
        idField.setStyle("-fx-font-family: 'Poppins'; -fx-padding: 10px; -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-border-color: #E0E0E0;");
        idField.setDisable(true); // Don't let them change ID since it's PK, or at least be careful. But we'll leave it disabled for safety.

        TextField nameField = new TextField(name);
        nameField.setPromptText("Full Name");
        nameField.setStyle("-fx-font-family: 'Poppins'; -fx-padding: 10px; -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-border-color: #E0E0E0;");

        TextField courseField = new TextField("N/A".equals(course) ? "" : course);
        courseField.setPromptText("Course & Section");
        courseField.setStyle("-fx-font-family: 'Poppins'; -fx-padding: 10px; -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-border-color: #E0E0E0;");

        TextField emailField = new TextField("N/A".equals(email) ? "" : email);
        emailField.setPromptText("Email Address");
        emailField.setStyle("-fx-font-family: 'Poppins'; -fx-padding: 10px; -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-border-color: #E0E0E0;");

        HBox btns = new HBox(15);
        btns.setAlignment(Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Discard");
        cancelBtn.setStyle("-fx-background-color: #E0E0E0; -fx-text-fill: black; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-cursor: hand;");
        cancelBtn.setOnAction(e -> stage.close());

        Button saveBtn = new Button("Save");
        saveBtn.setStyle("-fx-background-color: #60915c; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-cursor: hand;");
        saveBtn.setOnAction(e -> {
            com.example.userprototype.db.DataStore.updateStudentDetails(
                id, nameField.getText(), idField.getText(), courseField.getText(), emailField.getText()
            );
            stage.close();
            if (owner.getScene().getRoot() instanceof HBox) {
                new com.example.userprototype.views.ManageStudents(owner).show();
            }
        });

        btns.getChildren().addAll(cancelBtn, saveBtn);

        layout.getChildren().addAll(
            title, 
            new Label("Student ID"), idField, 
            new Label("Name"), nameField, 
            new Label("Course & Section"), courseField, 
            new Label("Email"), emailField, 
            btns
        );

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: white;");

        Scene scene = new Scene(scrollPane, 400, 480);
        stage.setScene(scene);
        stage.show();
    }
}