package com.example.userprototype.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class VerifyTransactionsPopup {

    private String studentId;

    public VerifyTransactionsPopup(String studentId) {
        this.studentId = studentId;
    }

    public void show(Stage owner) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(owner);
        stage.setTitle("Verify Transactions");

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: white;");

        Label title = new Label("Pending Transactions");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 24px;");

        VBox listContainer = new VBox(10);
        
        List<com.example.userprototype.db.DataStore.Transaction> txs = com.example.userprototype.db.DataStore.getTransactions(studentId)
                .stream().filter(t -> "Pending".equalsIgnoreCase(t.status) || "PENDING".equalsIgnoreCase(t.status)).collect(Collectors.toList());

        List<CheckBox> checkBoxes = new ArrayList<>();
        List<Integer> txIds = new ArrayList<>();

        if (txs.isEmpty()) {
            Label noTx = new Label("No pending transactions for this student.");
            noTx.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 16px; -fx-text-fill: gray;");
            listContainer.getChildren().add(noTx);
        } else {
            HBox selectAllRow = new HBox(10);
            selectAllRow.setAlignment(Pos.CENTER_LEFT);
            CheckBox selectAllCb = new CheckBox("Select All");
            selectAllCb.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #363636;");
            selectAllCb.setOnAction(e -> {
                for (CheckBox cb : checkBoxes) {
                    cb.setSelected(selectAllCb.isSelected());
                }
            });
            selectAllRow.getChildren().add(selectAllCb);
            listContainer.getChildren().add(selectAllRow);

            for (com.example.userprototype.db.DataStore.Transaction tx : txs) {
                HBox row = new HBox(15);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-border-color: #E0E0E0; -fx-border-radius: 8px; -fx-padding: 15px; -fx-background-color: #F8F9FA; -fx-background-radius: 8px;");

                CheckBox cb = new CheckBox();
                cb.setStyle("-fx-cursor: hand;");
                checkBoxes.add(cb);
                txIds.add(tx.id);

                VBox details = new VBox(5);
                Label actLabel = new Label(tx.activityName);
                actLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #363636;");
                
                String dateStr = tx.date;
                try {
                    java.time.LocalDateTime dt = java.time.LocalDateTime.parse(tx.date.replace(" ", "T"));
                    dateStr = dt.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy h:mm a"));
                } catch (Exception ignored) {
                    try { dateStr = tx.date.split(" ")[0]; } catch (Exception ignored2) {}
                }
                
                Label infoLabel = new Label(tx.bottles + " bottles • " + String.format("%.1f pts", tx.points) + " • " + dateStr);
                infoLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: #777777;");
                details.getChildren().addAll(actLabel, infoLabel);

                row.getChildren().addAll(cb, details);
                listContainer.getChildren().add(row);
            }
        }
        
        ScrollPane scroll = new ScrollPane(listContainer);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        HBox actionBtns = new HBox(15);
        actionBtns.setAlignment(Pos.CENTER_RIGHT);

        Button acceptBtn = new Button("Accept Selected");
        acceptBtn.setCursor(javafx.scene.Cursor.HAND);
        acceptBtn.setStyle("-fx-background-color: #60915c; -fx-background-radius: 8px; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-padding: 10 20;");
        acceptBtn.setOnAction(e -> {
            boolean processed = false;
            for (int i = 0; i < checkBoxes.size(); i++) {
                if (checkBoxes.get(i).isSelected()) {
                    com.example.userprototype.db.DataStore.updateTransactionStatus(txIds.get(i), "ACCEPTED");
                    com.example.userprototype.db.DataStore.Transaction tx = txs.get(i);
                    com.example.userprototype.db.DataStore.addNotification(studentId, "Your submission of " + tx.bottles + " bottles (" + tx.activityName + ") was accepted.");
                    processed = true;
                }
            }
            if (processed) {
                stage.close();
                new VerifyTransactionsPopup(studentId).show(owner);
            }
        });

        Button rejectBtn = new Button("Reject Selected");
        rejectBtn.setCursor(javafx.scene.Cursor.HAND);
        rejectBtn.setStyle("-fx-background-color: #B05050; -fx-background-radius: 8px; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-padding: 10 20;");
        rejectBtn.setOnAction(e -> {
            boolean processed = false;
            for (int i = 0; i < checkBoxes.size(); i++) {
                if (checkBoxes.get(i).isSelected()) {
                    com.example.userprototype.db.DataStore.updateTransactionStatus(txIds.get(i), "REJECTED");
                    com.example.userprototype.db.DataStore.Transaction tx = txs.get(i);
                    com.example.userprototype.db.DataStore.addNotification(studentId, "Your submission of " + tx.bottles + " bottles (" + tx.activityName + ") was rejected.");
                    processed = true;
                }
            }
            if (processed) {
                stage.close();
                new VerifyTransactionsPopup(studentId).show(owner);
            }
        });

        Button closeBtn = new Button("Close");
        closeBtn.setCursor(javafx.scene.Cursor.HAND);
        closeBtn.setStyle("-fx-background-color: #E0E0E0; -fx-background-radius: 8px; -fx-text-fill: #363636; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-padding: 10 20;");
        closeBtn.setOnAction(e -> {
            stage.close();
            // Optional: Auto refresh the main table behind by re-showing the view
            if (owner != null && owner.getScene() != null) {
                new com.example.userprototype.views.ManageStudents(owner).show();
            }
        });

        if (!txs.isEmpty()) {
            actionBtns.getChildren().addAll(rejectBtn, acceptBtn);
        }

        HBox bottomRow = new HBox(15);
        bottomRow.setAlignment(Pos.CENTER_RIGHT);
        bottomRow.setPadding(new Insets(10, 0, 0, 0));
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        bottomRow.getChildren().addAll(closeBtn, sp, actionBtns);

        layout.getChildren().addAll(title, scroll, bottomRow);

        Scene scene = new Scene(layout, 650, 500);
        stage.setScene(scene);
        stage.show();
    }
}