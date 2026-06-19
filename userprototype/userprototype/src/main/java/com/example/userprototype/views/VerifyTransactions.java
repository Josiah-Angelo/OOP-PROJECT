package com.example.userprototype.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.cell.CheckBoxTableCell;

public class VerifyTransactions {

    private final Stage primaryStage;
    private TableView<TransactionModel> table;

    public VerifyTransactions(Stage stage) {
        this.primaryStage = stage;
    }

    private VBox root;

    public void show() {
        root = new VBox(20);
        root.setStyle("-fx-background-color: #f4f6f9;");
        root.setPadding(new Insets(30));

        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane backBtn = new StackPane();
        backBtn.setStyle("-fx-background-color: #363636; -fx-background-radius: 8px; -fx-padding: 8 15;");
        backBtn.setCursor(Cursor.HAND);
        Label bLbl = new Label("< Back");
        bLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: white;");
        backBtn.getChildren().add(bLbl);
        backBtn.setOnMouseClicked(e -> new AdminDashboard(primaryStage).show());

        Label title = new Label("Verify Transactions");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #363636;");

        header.getChildren().addAll(backBtn, title);

        table = new TableView<>();
        table.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px;");

        TableColumn<TransactionModel, Boolean> selectCol = new TableColumn<>("Select");
        selectCol.setCellValueFactory(f -> f.getValue().selected);
        selectCol.setCellFactory(CheckBoxTableCell.forTableColumn(selectCol));
        selectCol.setPrefWidth(80);

        CheckBox selectAllCb = new CheckBox();
        selectAllCb.setOnAction(e -> {
            for (TransactionModel tm : table.getItems()) {
                tm.selected.set(selectAllCb.isSelected());
            }
        });
        selectCol.setGraphic(selectAllCb);

        TableColumn<TransactionModel, String> idCol = new TableColumn<>("Txn ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(80);

        TableColumn<TransactionModel, String> studentCol = new TableColumn<>("Student ID");
        studentCol.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        studentCol.setPrefWidth(120);

        TableColumn<TransactionModel, String> activityCol = new TableColumn<>("Activity");
        activityCol.setCellValueFactory(new PropertyValueFactory<>("activityName"));
        activityCol.setPrefWidth(200);

        TableColumn<TransactionModel, Integer> bottlesCol = new TableColumn<>("Bottles");
        bottlesCol.setCellValueFactory(new PropertyValueFactory<>("bottles"));
        bottlesCol.setPrefWidth(80);

        TableColumn<TransactionModel, Double> pointsCol = new TableColumn<>("Points");
        pointsCol.setCellValueFactory(new PropertyValueFactory<>("points"));
        pointsCol.setPrefWidth(80);

        TableColumn<TransactionModel, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(180);

        table.getColumns().addAll(selectCol, idCol, studentCol, activityCol, bottlesCol, pointsCol, dateCol);
        table.setEditable(true);

        refreshTable();

        HBox actionRow = new HBox(15);
        actionRow.setAlignment(Pos.CENTER_RIGHT);

        Button acceptBtn = new Button("Accept Selected");
        acceptBtn.setStyle("-fx-background-color: #60915c; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-padding: 10 20;");
        acceptBtn.setCursor(Cursor.HAND);
        acceptBtn.setOnAction(e -> {
            processSelected("ACCEPTED");
        });

        Button rejectBtn = new Button("Reject Selected");
        rejectBtn.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-padding: 10 20;");
        rejectBtn.setCursor(Cursor.HAND);
        rejectBtn.setOnAction(e -> {
            processSelected("REJECTED");
        });

        actionRow.getChildren().addAll(rejectBtn, acceptBtn);

        VBox.setVgrow(table, Priority.ALWAYS);
        root.getChildren().addAll(header, table, actionRow);

        double width = primaryStage.getScene() != null ? primaryStage.getScene().getWidth() : 1280;
        double height = primaryStage.getScene() != null ? primaryStage.getScene().getHeight() : 800;
        Scene scene = new Scene(root, width, height);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void processSelected(String status) {
        boolean hasSelected = false;
        for (TransactionModel tm : table.getItems()) {
            if (tm.selected.get()) {
                hasSelected = true;
                break;
            }
        }
        if (!hasSelected) {
            com.example.userprototype.components.AlertPopup.showError(primaryStage, "Please select at least one transaction.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(status.equals("ACCEPTED") ? "Accept Transactions" : "Reject Transactions");
        dialog.setHeaderText("Please provide a reason or note for the user:");
        dialog.setContentText("Note:");
        
        java.util.Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String note = result.get();
            if (note.trim().isEmpty() && status.equals("REJECTED")) {
                com.example.userprototype.components.AlertPopup.showError(primaryStage, "A reason is required for rejection.");
                return;
            }
            for (TransactionModel tm : table.getItems()) {
                if (tm.selected.get()) {
                    com.example.userprototype.db.DataStore.updateTransactionStatus(tm.id, status);
                    String actionWord = status.equals("ACCEPTED") ? "accepted" : "rejected";
                    String message = "Your submission of " + tm.bottles + " bottles (" + tm.activityName + ") was " + actionWord + ".";
                    if (!note.trim().isEmpty()) {
                        message += " Note: " + note;
                    }
                    com.example.userprototype.db.DataStore.addNotification(tm.studentId, message);
                }
            }
            refreshTable();
            com.example.userprototype.components.NotificationToast.show(root, com.example.userprototype.components.NotificationToast.Type.BOTTOM_RIGHT, "Transactions Verified", "Transactions " + status + " and users notified.", "badge_icon.png");
        }
    }

    private void refreshTable() {
        table.getItems().clear();
        List<com.example.userprototype.db.DataStore.Transaction> allTxns = com.example.userprototype.db.DataStore.getAllTransactions();
        for (com.example.userprototype.db.DataStore.Transaction t : allTxns) {
            if ("Pending".equals(t.status)) {
                table.getItems().add(new TransactionModel(t));
            }
        }
    }

    public static class TransactionModel {
        public SimpleBooleanProperty selected = new SimpleBooleanProperty(false);
        public int id;
        public String studentId;
        public int bottles;
        public double points;
        public String activityName;
        public String date;

        public TransactionModel(com.example.userprototype.db.DataStore.Transaction t) {
            this.id = t.id;
            this.studentId = t.studentId;
            this.bottles = t.bottles;
            this.points = t.points;
            this.activityName = t.activityName;
            this.date = t.date;
        }

        public boolean isSelected() { return selected.get(); }
        public SimpleBooleanProperty selectedProperty() { return selected; }
        public void setSelected(boolean sel) { this.selected.set(sel); }
        public int getId() { return id; }
        public String getStudentId() { return studentId; }
        public int getBottles() { return bottles; }
        public double getPoints() { return points; }
        public String getActivityName() { return activityName; }
        public String getDate() { return date; }
    }
}
