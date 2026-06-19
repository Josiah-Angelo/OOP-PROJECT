package com.example.userprototype.components;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;

public class ArchivedStudentsPopup extends StackPane {

    private VBox tableContent;
    private Runnable onUpdate;

    public ArchivedStudentsPopup(Runnable onUpdate) {
        this.onUpdate = onUpdate;
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox dialogBox = new VBox(20);
        dialogBox.setStyle("-fx-background-color: white; -fx-background-radius: 20px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);");
        dialogBox.setPadding(new Insets(30, 30, 30, 30));
        dialogBox.setMaxWidth(800);
        dialogBox.setMinWidth(800);
        dialogBox.setMaxHeight(600);
        dialogBox.setMinHeight(600);
        dialogBox.setAlignment(Pos.TOP_LEFT);

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label titleLabel = new Label("Archived Accounts");
        titleLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: 900; -fx-font-size: 24px; -fx-text-fill: #363636;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button closeBtn = new Button("Close");
        closeBtn.setStyle("-fx-background-color: #E0E0E0; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: #363636; -fx-background-radius: 8px; -fx-padding: 8 16;");
        closeBtn.setCursor(Cursor.HAND);
        closeBtn.setOnAction(e -> closeWithAnimation());

        header.getChildren().addAll(titleLabel, spacer, closeBtn);

        tableContent = new VBox(0);
        
        ScrollPane scrollPane = new ScrollPane(tableContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-vbar-policy: as-needed;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        dialogBox.getChildren().addAll(header, scrollPane);
        getChildren().add(dialogBox);
        
        refreshTable();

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

    private void refreshTable() {
        tableContent.getChildren().clear();

        HBox header = new HBox(0);
        header.setPadding(new Insets(12, 20, 12, 20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #FAF9F9; -fx-background-radius: 12 12 0 0; -fx-border-color: transparent transparent #E8E8E8 transparent; -fx-border-width: 0 0 1 0;");

        header.getChildren().addAll(
            colHeader("Student", 300),
            colHeader("Course", 150),
            colHeader("Status", 100),
            colHeader("Actions", 150)
        );

        tableContent.getChildren().add(header);

        List<com.example.userprototype.db.DataStore.Student> allStudents = com.example.userprototype.db.DataStore.getAllStudentsIncludingDeleted();
        List<com.example.userprototype.db.DataStore.Student> archivedStudents = allStudents.stream().filter(s -> s.isDeleted).toList();

        if (archivedStudents.isEmpty()) {
            Label empty = new Label("No archived accounts found.");
            empty.setStyle("-fx-font-family: 'Poppins'; -fx-padding: 20; -fx-text-fill: #777777;");
            tableContent.getChildren().add(empty);
        } else {
            for (int i = 0; i < archivedStudents.size(); i++) {
                com.example.userprototype.db.DataStore.Student s = archivedStudents.get(i);
                boolean isLast = (i == archivedStudents.size() - 1);
                tableContent.getChildren().add(dataRow(s, isLast));
            }
        }
    }

    private Label colHeader(String text, double width) {
        Label l = new Label(text);
        l.setPrefWidth(width);
        l.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #363636;");
        return l;
    }

    private HBox dataRow(com.example.userprototype.db.DataStore.Student s, boolean last) {
        HBox row = new HBox(0);
        row.setPadding(new Insets(12, 20, 12, 20));
        row.setAlignment(Pos.CENTER_LEFT);

        String borderStyle = last
                ? "-fx-background-color: transparent;"
                : "-fx-background-color: transparent; -fx-border-color: transparent transparent #E8E8E8 transparent; -fx-border-width: 0 0 1 0;";
        row.setStyle(borderStyle);

        HBox studentCol = new HBox(12);
        studentCol.setPrefWidth(300);
        studentCol.setAlignment(Pos.CENTER_LEFT);

        Circle avatar = new Circle(16, Color.web("#F0F0F3"));
        VBox nameBlock = new VBox(2);
        Label nameLbl = new Label(s.name);
        nameLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #363636;");
        Label idLbl = new Label(s.id);
        idLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #777777;");
        nameBlock.getChildren().addAll(nameLbl, idLbl);
        studentCol.getChildren().addAll(avatar, nameBlock);

        Label courseLbl = new Label(s.course != null ? s.course : "N/A");
        courseLbl.setPrefWidth(150);
        courseLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-text-fill: #777777;");

        Label statusLbl = new Label("Archived");
        statusLbl.setPrefWidth(100);
        statusLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-text-fill: #B05050; -fx-font-weight: bold;");

        HBox actions = new HBox(10);
        actions.setPrefWidth(150);
        actions.setAlignment(Pos.CENTER_LEFT);

        Button reactivateBtn = new Button("Reactivate");
        reactivateBtn.setStyle("-fx-background-color: #60915c; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-background-radius: 6; -fx-font-weight: bold; -fx-cursor: hand;");
        reactivateBtn.setOnAction(e -> {
            CustomAlert alert = new CustomAlert(CustomAlert.Type.CONFIRMATION, "Reactivate Account", "Are you sure you want to reactivate " + s.name + "?");
            if (alert.showAndWait()) {
                com.example.userprototype.db.DataStore.reactivateStudent(s.id);
                refreshTable();
                if (onUpdate != null) onUpdate.run();
            }
        });

        actions.getChildren().add(reactivateBtn);
        row.getChildren().addAll(studentCol, courseLbl, statusLbl, actions);
        return row;
    }

    public void show(Stage owner) {
        if (owner.getScene().getRoot() instanceof Pane) {
            Pane root = (Pane) owner.getScene().getRoot();
            root.getChildren().add(this);
        }
    }

    private void closeWithAnimation() {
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
            if (getParent() instanceof Pane p) {
                p.getChildren().remove(this);
            }
        });
        allPt.play();
    }
}
