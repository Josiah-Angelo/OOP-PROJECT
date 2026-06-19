package com.example.userprototype.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class VoucherListPopup {

    private String studentId;
    private boolean isAdmin;

    public VoucherListPopup(String studentId, boolean isAdmin) {
        this.studentId = studentId;
        this.isAdmin = isAdmin;
    }

    public void show(Stage owner) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(owner);
        stage.setTitle("Voucher Receipts");

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: white;");

        Label title = new Label(isAdmin ? "Manage Student Vouchers" : "My Voucher Receipts");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 24px; -fx-text-fill: #363636;");

        Label subtitle = new Label("Student ID: " + studentId);
        subtitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #777777;");

        VBox listContainer = new VBox(15);
        List<com.example.userprototype.db.DataStore.Transaction> txs = com.example.userprototype.db.DataStore.getTransactions(studentId)
                .stream().filter(t -> t.activityName.startsWith("Redeemed - ")).collect(Collectors.toList());

        List<CheckBox> checkBoxes = new ArrayList<>();
        List<Integer> txIds = new ArrayList<>();

        if (txs.isEmpty()) {
            Label noTx = new Label("No redeemed vouchers found.");
            noTx.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 16px; -fx-text-fill: gray;");
            listContainer.getChildren().add(noTx);
        } else {
            for (com.example.userprototype.db.DataStore.Transaction tx : txs) {
                String rewardName = tx.activityName.replace("Redeemed - ", "");
                String code = "ECO-" + String.format("%05d", tx.id);
                boolean isClaimed = "CLAIMED".equals(tx.status);
                
                HBox row = new HBox(15);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-border-color: #E0E0E0; -fx-border-radius: 8px; -fx-padding: 15px; -fx-background-color: #FDFDFD; -fx-background-radius: 8px;");

                if (isAdmin && !isClaimed) {
                    CheckBox cb = new CheckBox();
                    checkBoxes.add(cb);
                    txIds.add(tx.id);
                    row.getChildren().add(cb);
                }

                VBox details = new VBox(5);
                HBox actRow = new HBox(10);
                actRow.setAlignment(Pos.CENTER_LEFT);
                Label actLabel = new Label(rewardName);
                actLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #363636;");
                
                Label statusBadge = new Label(isClaimed ? "CLAIMED" : "UNCLAIMED");
                statusBadge.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 10px; -fx-padding: 2 8; -fx-background-radius: 12px; -fx-text-fill: white; -fx-background-color: " + (isClaimed ? "#9ebf63" : "#E67E22") + ";");
                actRow.getChildren().addAll(actLabel, statusBadge);
                
                String dateStr = tx.date;
                try {
                    java.time.LocalDateTime dt = java.time.LocalDateTime.parse(tx.date.replace(" ", "T"));
                    dateStr = dt.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy h:mm a"));
                } catch (Exception ignored) {
                    try { dateStr = tx.date.split(" ")[0]; } catch (Exception ignored2) {}
                }
                
                Label infoLabel = new Label("Redeemed on: " + dateStr);
                infoLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: #777777;");
                
                Label pointsLabel = new Label("Points used: " + Math.abs(tx.points));
                pointsLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: #777777;");

                details.getChildren().addAll(actRow, infoLabel, pointsLabel);

                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);
                
                VBox codeBox = new VBox(2);
                codeBox.setAlignment(Pos.CENTER);
                Label codeTitle = new Label("Voucher Code");
                codeTitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #8cc152; -fx-font-weight: bold;");
                
                Label codeLbl = new Label(code);
                codeLbl.setStyle("-fx-font-family: 'Courier New'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #363636; -fx-background-color: #f4f4f4; -fx-padding: 5 10; -fx-background-radius: 4px; -fx-border-color: #e0e0e0; -fx-border-radius: 4px;");
                
                codeBox.getChildren().addAll(codeTitle, codeLbl);

                row.getChildren().addAll(details, sp, codeBox);
                listContainer.getChildren().add(row);
            }
        }
        
        ScrollPane scroll = new ScrollPane(listContainer);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button closeBtn = new Button("Close");
        closeBtn.setCursor(Cursor.HAND);
        closeBtn.setStyle("-fx-background-color: #E0E0E0; -fx-background-radius: 8px; -fx-text-fill: #363636; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-padding: 10 20;");
        closeBtn.setOnAction(e -> stage.close());

        HBox bottomRow = new HBox(15);
        bottomRow.setAlignment(Pos.CENTER_RIGHT);
        bottomRow.setPadding(new Insets(10, 0, 0, 0));
        
        if (isAdmin && !checkBoxes.isEmpty()) {
            Button claimBtn = new Button("Confirm Claimed");
            claimBtn.setCursor(Cursor.HAND);
            claimBtn.setStyle("-fx-background-color: #60915c; -fx-background-radius: 8px; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-padding: 10 20;");
            claimBtn.setOnAction(e -> {
                boolean processed = false;
                for (int i = 0; i < checkBoxes.size(); i++) {
                    if (checkBoxes.get(i).isSelected()) {
                        com.example.userprototype.db.DataStore.updateTransactionStatus(txIds.get(i), "CLAIMED");
                        com.example.userprototype.db.DataStore.addNotification(studentId, "Your voucher (Code: ECO-" + String.format("%05d", txIds.get(i)) + ") has been claimed.");
                        processed = true;
                    }
                }
                if (processed) {
                    stage.close();
                    new VoucherListPopup(studentId, isAdmin).show(owner);
                }
            });
            bottomRow.getChildren().addAll(claimBtn, closeBtn);
        } else {
            bottomRow.getChildren().add(closeBtn);
        }

        layout.getChildren().addAll(title, subtitle, scroll, bottomRow);

        Scene scene = new Scene(layout, 550, 600);
        stage.setScene(scene);
        stage.show();
    }
}
