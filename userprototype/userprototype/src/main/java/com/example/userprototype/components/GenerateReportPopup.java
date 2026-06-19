package com.example.userprototype.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.function.Consumer;

public class GenerateReportPopup {

    private String reportTitle;
    private Consumer<String> onGenerate;

    public GenerateReportPopup(String reportTitle, Consumer<String> onGenerate) {
        this.reportTitle = reportTitle;
        this.onGenerate = onGenerate;
    }

    public void show(Stage parentStage) {
        Stage stage = new Stage();
        stage.initOwner(parentStage);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initStyle(StageStyle.TRANSPARENT);

        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 20, 0, 0, 0); -fx-border-color: #E0E0E0; -fx-border-radius: 16; -fx-border-width: 1;");
        root.setAlignment(Pos.CENTER_LEFT);
        root.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);

        Label title = new Label("Generate " + reportTitle);
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 20px; -fx-text-fill: #363636;");

        VBox inputBox = new VBox(8);
        Label inputLbl = new Label("Select Timeline Filter");
        inputLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #777777;");

        ComboBox<String> timeFilter = new ComboBox<>();
        timeFilter.getItems().addAll("Today", "This Week", "This Month", "All Time");
        timeFilter.setValue("All Time");
        timeFilter.setPrefWidth(300);
        timeFilter.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-background-color: #F2F2F4; -fx-background-radius: 8; -fx-padding: 5;");

        inputBox.getChildren().addAll(inputLbl, timeFilter);

        HBox btnRow = new HBox(15);
        btnRow.setAlignment(Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setCursor(Cursor.HAND);
        cancelBtn.setPrefSize(110, 44);
        cancelBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #E0E0E0; -fx-border-radius: 8; -fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: #777777;");
        cancelBtn.setOnAction(e -> stage.close());

        Button genBtn = new Button("Generate");
        genBtn.setCursor(Cursor.HAND);
        genBtn.setPrefSize(140, 44);
        genBtn.setStyle("-fx-background-color: #60915c; -fx-background-radius: 8; -fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        genBtn.setOnAction(e -> {
            stage.close();
            if (onGenerate != null) {
                onGenerate.accept(timeFilter.getValue());
            }
        });

        btnRow.getChildren().addAll(cancelBtn, genBtn);
        root.getChildren().addAll(title, inputBox, btnRow);

        StackPane overlay = new StackPane(root);
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");
        
        Scene scene = new Scene(overlay, parentStage.getWidth(), parentStage.getHeight());
        scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
        stage.setScene(scene);

        parentStage.xProperty().addListener((obs, oldVal, newVal) -> stage.setX(newVal.doubleValue()));
        parentStage.yProperty().addListener((obs, oldVal, newVal) -> stage.setY(newVal.doubleValue()));
        parentStage.widthProperty().addListener((obs, oldVal, newVal) -> stage.setWidth(newVal.doubleValue()));
        parentStage.heightProperty().addListener((obs, oldVal, newVal) -> stage.setHeight(newVal.doubleValue()));

        stage.setX(parentStage.getX());
        stage.setY(parentStage.getY());
        stage.show();
    }
}
