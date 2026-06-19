package com.example.userprototype.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.function.Consumer;

public class ImageCropperPopup {

    public ImageCropperPopup(Image originalImage, Consumer<String> onCroppedBase64) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initStyle(StageStyle.UNDECORATED);

        VBox root = new VBox(20);
        root.setStyle("-fx-background-color: white; -fx-background-radius: 20px; -fx-border-color: #cccccc; -fx-border-radius: 20px; -fx-border-width: 2px;");
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        Label title = new Label("Crop Profile Picture");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 24px; -fx-text-fill: #363636;");

        Label subtitle = new Label("Drag to pan. Use slider to zoom.");
        subtitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #808080;");

        VBox header = new VBox(5, title, subtitle);
        header.setAlignment(Pos.CENTER);

        // ScrollPane for cropping
        ImageView imageView = new ImageView(originalImage);
        imageView.setPreserveRatio(true);
        if (originalImage.getWidth() < 260 || originalImage.getHeight() < 260) {
             imageView.setFitWidth(Math.max(originalImage.getWidth(), 260));
             imageView.setFitHeight(Math.max(originalImage.getHeight(), 260));
        }

        ScrollPane scrollPane = new ScrollPane(new StackPane(imageView));
        scrollPane.setPannable(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPrefSize(260, 260);
        scrollPane.setMaxSize(260, 260);
        scrollPane.setMinSize(260, 260);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        
        // Ensure image starts centered
        scrollPane.setHvalue(0.5);
        scrollPane.setVvalue(0.5);

        // Circular/Rounded clip for preview (snapshot will take exactly the bounds)
        Rectangle clip = new Rectangle(260, 260);
        clip.setArcWidth(40);
        clip.setArcHeight(40);
        scrollPane.setClip(clip);

        // Zoom Slider
        HBox zoomBox = new HBox(10);
        zoomBox.setAlignment(Pos.CENTER);
        Label minus = new Label("-");
        minus.setStyle("-fx-font-weight: bold; -fx-font-size: 20px;");
        Label plus = new Label("+");
        plus.setStyle("-fx-font-weight: bold; -fx-font-size: 20px;");
        
        Slider zoomSlider = new Slider(0.1, 3.0, 1.0); // min, max, value
        zoomSlider.setPrefWidth(200);
        imageView.scaleXProperty().bind(zoomSlider.valueProperty());
        imageView.scaleYProperty().bind(zoomSlider.valueProperty());
        
        zoomBox.getChildren().addAll(minus, zoomSlider, plus);

        // Buttons
        HBox btnBox = new HBox(20);
        btnBox.setAlignment(Pos.CENTER);
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #e0e0e0; -fx-text-fill: #363636; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-padding: 10 30; -fx-background-radius: 8px;");
        cancelBtn.setCursor(Cursor.HAND);
        cancelBtn.setOnAction(e -> stage.close());

        Button saveBtn = new Button("Crop & Save");
        saveBtn.setStyle("-fx-background-color: #6a9e59; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-padding: 10 30; -fx-background-radius: 8px;");
        saveBtn.setCursor(Cursor.HAND);
        saveBtn.setOnAction(e -> {
            // Take snapshot of the ScrollPane exactly as it appears
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            WritableImage snapshot = scrollPane.snapshot(params, null);
            
            try {
                java.awt.image.BufferedImage bImage = javafx.embed.swing.SwingFXUtils.fromFXImage(snapshot, null);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(bImage, "png", baos);
                byte[] bytes = baos.toByteArray();
                String base64 = Base64.getEncoder().encodeToString(bytes);
                onCroppedBase64.accept(base64);
                stage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        btnBox.getChildren().addAll(cancelBtn, saveBtn);

        root.getChildren().addAll(header, scrollPane, zoomBox, btnBox);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);
        stage.showAndWait();
    }
}
