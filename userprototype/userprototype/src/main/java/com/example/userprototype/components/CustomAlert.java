package com.example.userprototype.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class CustomAlert {
    
    public enum Type {
        INFORMATION, ERROR, WARNING, CONFIRMATION
    }

    private Stage stage;
    private boolean confirmed = false;

    public CustomAlert(Type type, String title, String message) {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initStyle(StageStyle.TRANSPARENT);

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: transparent;");
        root.setPadding(new Insets(30)); // Increased padding to fit the larger glow

        VBox card = new VBox(20);
        card.setPadding(new Insets(35, 40, 35, 40));
        card.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 28; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 40, 0, 0, 0);");
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(420);

        StackPane iconPane = new StackPane();
        iconPane.setPrefSize(70, 70);
        iconPane.setMinSize(70, 70);
        iconPane.setMaxSize(70, 70);

        javafx.scene.shape.Circle iconBg = new javafx.scene.shape.Circle(35);
        Label iconLabel = new Label();
        iconLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        String baseColor = "#60915c";
        String hoverColor = "#70a26c";
        
        switch (type) {
            case INFORMATION:
                iconLabel.setText("i");
                baseColor = "#60915c"; hoverColor = "#70a26c";
                break;
            case ERROR:
                iconLabel.setText("!");
                baseColor = "#60915c"; hoverColor = "#70a26c";
                break;
            case WARNING:
                iconLabel.setText("!");
                baseColor = "#60915c"; hoverColor = "#70a26c";
                break;
            case CONFIRMATION:
                iconLabel.setText("?");
                baseColor = "#60915c"; hoverColor = "#70a26c";
                break;
        }
        
        iconBg.setFill(Color.web(baseColor));
        iconPane.getChildren().addAll(iconBg, iconLabel);

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #363636;");

        Label msgLbl = new Label(message);
        msgLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: #777777; -fx-line-spacing: 1.3;");
        msgLbl.setWrapText(true);
        msgLbl.setAlignment(Pos.CENTER);
        msgLbl.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        HBox btnRow = new HBox(15);
        btnRow.setAlignment(Pos.CENTER);
        btnRow.setPadding(new Insets(15, 0, 0, 0));

        if (type == Type.CONFIRMATION) {
            Button cancelBtn = new Button("Cancel");
            cancelBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #D2D2D6; -fx-border-radius: 20; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #777777;");
            cancelBtn.setPrefSize(130, 44);
            cancelBtn.setCursor(javafx.scene.Cursor.HAND);
            cancelBtn.setOnMouseEntered(e -> cancelBtn.setStyle("-fx-background-color: #F2F2F4; -fx-border-color: #D2D2D6; -fx-border-radius: 20; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #363636;"));
            cancelBtn.setOnMouseExited(e -> cancelBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #D2D2D6; -fx-border-radius: 20; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #777777;"));
            cancelBtn.setOnAction(e -> { confirmed = false; stage.close(); });
            
            Button okBtn = new Button("Confirm");
            String okStyle = "-fx-background-color: " + baseColor + "; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #FFFFFF; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);";
            String okHover = "-fx-background-color: " + hoverColor + "; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #FFFFFF; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 3);";
            okBtn.setStyle(okStyle);
            okBtn.setPrefSize(130, 44);
            okBtn.setCursor(javafx.scene.Cursor.HAND);
            okBtn.setOnMouseEntered(e -> okBtn.setStyle(okHover));
            okBtn.setOnMouseExited(e -> okBtn.setStyle(okStyle));
            okBtn.setOnAction(e -> { confirmed = true; stage.close(); });

            btnRow.getChildren().addAll(cancelBtn, okBtn);
        } else {
            Button okBtn = new Button("Okay");
            String okStyle = "-fx-background-color: " + baseColor + "; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #FFFFFF; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);";
            String okHover = "-fx-background-color: " + hoverColor + "; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #FFFFFF; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 3);";
            okBtn.setStyle(okStyle);
            okBtn.setPrefSize(140, 44);
            okBtn.setCursor(javafx.scene.Cursor.HAND);
            okBtn.setOnMouseEntered(e -> okBtn.setStyle(okHover));
            okBtn.setOnMouseExited(e -> okBtn.setStyle(okStyle));
            okBtn.setOnAction(e -> { confirmed = true; stage.close(); });
            btnRow.getChildren().add(okBtn);
        }

        card.getChildren().addAll(iconPane, titleLbl, msgLbl, btnRow);
        root.getChildren().add(card);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);
    }

    public boolean showAndWait() {
        stage.showAndWait();
        return confirmed;
    }
}
