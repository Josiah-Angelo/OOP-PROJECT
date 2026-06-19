package com.example.userprototype.views;

import com.example.userprototype.MainController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.io.InputStream;

public class HeroDashboardView {

    private MainController mainController;
    private StackPane view;
    private Runnable onChevronClick;

    public HeroDashboardView(MainController mainController) {
        this.mainController = mainController;
        buildView();
    }

    public void setOnChevronClick(Runnable action) {
        this.onChevronClick = action;
    }

    public Node getView() {
        return view;
    }

    private void buildView() {
        view = new StackPane();
        view.setStyle("-fx-background-color: white; -fx-background-radius: 24px;");
        
        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(25, 60, 25, 60));
        
        // --- TOP AREA (Text and Image) ---
        HBox topArea = new HBox(40);
        topArea.setAlignment(Pos.CENTER_LEFT);
        
        // Left Text Area
        VBox textCol = new VBox(30);
        textCol.setPrefWidth(550);
        textCol.setMinWidth(Region.USE_PREF_SIZE); // Prevent text from wrapping when sidebar opens
        textCol.setAlignment(Pos.CENTER_LEFT);
        
        VBox titleBox = new VBox(-20);
        Label t1 = new Label("Recycle");
        t1.setStyle("-fx-font-family: 'Mochiy Pop One', 'Poppins'; -fx-font-size: 80px; -fx-text-fill: #363636;");
        
        Label t2 = new Label("Bottles,");
        t2.setStyle("-fx-font-family: 'Mochiy Pop One', 'Poppins'; -fx-font-size: 80px; -fx-text-fill: #363636;");
        
        Label t3 = new Label("Earn Rewards!");
        t3.setStyle("-fx-font-family: 'Mansalva', 'Poppins'; -fx-font-size: 64px; -fx-text-fill: #60905c;");
        
        titleBox.getChildren().addAll(t1, t2, t3);
        
        VBox subBox = new VBox(15);
        subBox.setPadding(new Insets(10, 0, 0, 0));
        
        HBox whyBox = new HBox(8);
        whyBox.setAlignment(Pos.CENTER_LEFT);
        Label w1 = new Label("Why it");
        w1.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 28px; -fx-text-fill: #363636;");
        
        StackPane pill = new StackPane();
        pill.setStyle("-fx-background-color: #60905c; -fx-background-radius: 12px; -fx-padding: 4 16; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3);");
        Label w2 = new Label("Matters?");
        w2.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 28px; -fx-text-fill: white;");
        pill.getChildren().add(w2);
        
        whyBox.getChildren().addAll(w1, pill);
        
        Label s1 = new Label("Small Action, Big Impact!");
        s1.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 18px; -fx-text-fill: #5a5a5a;");
        
        Label s2 = new Label("Together, small actions create lasting change. By caring for nature and supporting one another, we build a cleaner, greener, and more united community for the future.");
        s2.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #363636; -fx-line-spacing: 4px;");
        s2.setWrapText(true);
        s2.setMinHeight(Region.USE_PREF_SIZE);
        
        subBox.getChildren().addAll(whyBox, s1, s2);
        
        textCol.getChildren().addAll(titleBox, subBox);
        
        // Right Image Area (Dynamic Region with cover to perfectly fill gaps and slide on hover)
        Region imageBlock = new Region();
        imageBlock.setPrefSize(500, 460);
        imageBlock.setMinWidth(0); // Allow it to shrink seamlessly when sidebar opens
        HBox.setHgrow(imageBlock, Priority.ALWAYS);
        
        java.net.URL resourceUrl = getClass().getResource("/com/example/userprototype/icons/IMAGEDASH1.png");
        String imageUrl = resourceUrl != null ? resourceUrl.toExternalForm() : "";
        imageBlock.setStyle(
            "-fx-background-image: url('" + imageUrl + "');" +
            "-fx-background-size: auto 125%;" +
            "-fx-background-position: center;"
        );
        
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        clip.widthProperty().bind(imageBlock.widthProperty());
        clip.heightProperty().bind(imageBlock.heightProperty());
        clip.setArcWidth(100);
        clip.setArcHeight(100);
        imageBlock.setClip(clip);
        
        topArea.getChildren().addAll(textCol, imageBlock);
        
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        
        // --- BOTTOM STATS BAR ---
        HBox statsBar = new HBox(10);
        statsBar.setStyle("-fx-background-color: #60905c; -fx-background-radius: 40px; -fx-padding: 15 15;");
        statsBar.setAlignment(Pos.CENTER);
        
        String formattedBottles = String.format("%,d", com.example.userprototype.db.DataStore.getTotalBottlesRecycled());
        String formattedStudents = String.format("%,d", com.example.userprototype.db.DataStore.getTotalActiveStudents());
        String formattedPoints = String.format("%,.1f", com.example.userprototype.db.DataStore.getTotalPointsEarned());
        String formattedRewards = String.format("%,d", com.example.userprototype.db.DataStore.getTotalRewardsClaimed());

        statsBar.getChildren().addAll(
            createStatItem("logo.png", formattedBottles, "Bottles Recycled"),
            createDivider(),
            createStatItem("students.png", formattedStudents, "Active Students"),
            createDivider(),
            createStatItem("ranking.png", formattedPoints, "Points Earned"),
            createDivider(),
            createStatItem("gift.png", formattedRewards, "Rewards Claimed")
        );
        
        // --- BOTTOM CHEVRON ---
        StackPane arrowBox = new StackPane();
        arrowBox.setAlignment(Pos.CENTER);
        Node arrow = getIcon("chevron_down.png", 45);
        arrowBox.getChildren().add(arrow);
        arrowBox.setCursor(Cursor.HAND);
        
        arrowBox.setOnMouseEntered(e -> {
            arrow.setScaleX(1.1);
            arrow.setScaleY(1.1);
        });
        arrowBox.setOnMouseExited(e -> {
            arrow.setScaleX(1.0);
            arrow.setScaleY(1.0);
        });
        
        arrowBox.setOnMouseClicked(e -> {
            if (onChevronClick != null) onChevronClick.run();
        });
        
        mainLayout.getChildren().addAll(topArea, spacer, statsBar, arrowBox);
        
        // --- BACK BUTTON ---
        Node backLbl = getIcon("goback button.png", 45);
        backLbl.setCursor(Cursor.HAND);
        
        backLbl.setOnMouseEntered(e -> {
            backLbl.setScaleX(1.1);
            backLbl.setScaleY(1.1);
        });
        backLbl.setOnMouseExited(e -> {
            backLbl.setScaleX(1.0);
            backLbl.setScaleY(1.0);
        });
        
        backLbl.setOnMouseClicked(e -> mainController.navigateWithSlideRightToInstructions());
        
        view.getChildren().addAll(mainLayout, backLbl);
        StackPane.setAlignment(backLbl, Pos.TOP_LEFT);
        StackPane.setMargin(backLbl, new Insets(15, 0, 0, 35)); // Align just above 'Recycle'
        
        // Trigger double points notification (Commented out for admin side connection later)
        // javafx.application.Platform.runLater(() -> {
        //     com.example.userprototype.components.NotificationToast.show(view, com.example.userprototype.components.NotificationToast.Type.BOTTOM_RIGHT, "Double Points Active!", "You are earning double points for the next hour!", null);
        // });
    }
    
    private HBox createStatItem(String iconName, String val, String title) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        
        Node icon = getIcon(iconName, 70);
        
        // Force the icon to be fully white for the banner
        javafx.scene.effect.Lighting whiteLight = new javafx.scene.effect.Lighting();
        whiteLight.setDiffuseConstant(1.0);
        whiteLight.setSpecularConstant(0.0);
        whiteLight.setSpecularExponent(0.0);
        whiteLight.setSurfaceScale(0.0);
        whiteLight.setLight(new javafx.scene.effect.Light.Distant(45, 90, Color.WHITE));
        icon.setEffect(whiteLight);
        
        VBox text = new VBox(0);
        Label vLbl = new Label(val);
        vLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 22px; -fx-text-fill: white;");
        vLbl.setMinWidth(Region.USE_PREF_SIZE);
        Label tLbl = new Label(title);
        tLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: white;");
        tLbl.setMinWidth(Region.USE_PREF_SIZE);
        text.getChildren().addAll(vLbl, tLbl);
        
        box.getChildren().addAll(icon, text);
        return box;
    }
    
    private Node createDivider() {
        Region div = new Region();
        div.setPrefSize(2, 40);
        div.setStyle("-fx-background-color: rgba(255, 255, 255, 0.4);");
        return div;
    }

    private Node getIcon(String n, double s) {
        try {
            InputStream stream = getClass().getResourceAsStream("/com/example/userprototype/icons/" + n);
            if (stream == null) throw new IllegalArgumentException();
            Image img = new Image(stream);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(s);
            iv.setFitHeight(s);
            iv.setPreserveRatio(true);
            return iv;
        } catch (Exception e) {
            StackPane placeholder = new StackPane();
            placeholder.setPrefSize(s, s);
            return placeholder;
        }
    }
}
