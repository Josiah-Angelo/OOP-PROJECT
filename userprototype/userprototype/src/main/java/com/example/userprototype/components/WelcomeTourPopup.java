package com.example.userprototype.components;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class WelcomeTourPopup extends StackPane {

    private static class TourSlide {
        String title;
        String description;
        String iconPath;

        public TourSlide(String title, String description, String iconPath) {
            this.title = title;
            this.description = description;
            this.iconPath = iconPath;
        }
    }

    private List<TourSlide> slides = new ArrayList<>();
    private int currentSlide = 0;

    private Label titleLabel;
    private Label descLabel;
    private StackPane iconContainer;
    private HBox dotContainer;
    private Label nextBtnLabel;

    public WelcomeTourPopup(Runnable onClose) {
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        slides.add(new TourSlide("Welcome to Sprout!", "Your journey to recycling and earning rewards starts here. Let us show you around!", "leaflogo.png"));
        slides.add(new TourSlide("Dashboard", "Check your points balance, track your progress, and view your ranking among other students.", "trend_up.png"));
        slides.add(new TourSlide("Submit Bottles", "Enter your bottle size and quantity to earn points instantly! The more you recycle, the more you earn.", "bottle.png"));
        slides.add(new TourSlide("Rewards", "Exchange your hard-earned points for amazing eco-friendly prizes, snacks, or school supplies.", "gift.png"));
        slides.add(new TourSlide("Settings", "Customize your profile, set up security questions, and manage your account.", "profile.png"));

        VBox dialogBox = new VBox(20);
        dialogBox.setStyle("-fx-background-color: white; -fx-background-radius: 20px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);");
        dialogBox.setPadding(new Insets(40, 40, 30, 40));
        dialogBox.setMaxSize(450, 480);
        dialogBox.setMinSize(450, 480);
        dialogBox.setAlignment(Pos.CENTER);

        iconContainer = new StackPane();
        iconContainer.setMinSize(120, 120);
        iconContainer.setMaxSize(120, 120);

        titleLabel = new Label();
        titleLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: 900; -fx-font-size: 26px; -fx-text-fill: #363636;");
        titleLabel.setWrapText(true);
        titleLabel.setAlignment(Pos.CENTER);

        descLabel = new Label();
        descLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #5a5a5a; -fx-line-spacing: 5px;");
        descLabel.setWrapText(true);
        descLabel.setAlignment(Pos.CENTER);
        descLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        descLabel.setMinHeight(80);

        dotContainer = new HBox(8);
        dotContainer.setAlignment(Pos.CENTER);
        
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        HBox btnRow = new HBox(15);
        btnRow.setAlignment(Pos.CENTER);

        StackPane skipBtn = new StackPane();
        skipBtn.setCursor(Cursor.HAND);
        skipBtn.setStyle("-fx-background-color: #f0f0f0; -fx-background-radius: 8px;");
        skipBtn.setPrefSize(100, 40);
        Label skipLbl = new Label("Skip");
        skipLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: #5a5a5a;");
        skipBtn.getChildren().add(skipLbl);
        skipBtn.setOnMouseClicked(e -> closeWithAnimation(onClose));

        StackPane nextBtn = new StackPane();
        nextBtn.setCursor(Cursor.HAND);
        nextBtn.setStyle("-fx-background-color: #60915c; -fx-background-radius: 8px;");
        nextBtn.setPrefSize(180, 40);
        nextBtnLabel = new Label("Next");
        nextBtnLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: white;");
        nextBtn.getChildren().add(nextBtnLabel);
        
        nextBtn.setOnMouseClicked(e -> {
            if (currentSlide < slides.size() - 1) {
                currentSlide++;
                updateSlide();
            } else {
                closeWithAnimation(onClose);
            }
        });

        btnRow.getChildren().addAll(skipBtn, nextBtn);

        dialogBox.getChildren().addAll(iconContainer, titleLabel, descLabel, dotContainer, spacer, btnRow);
        
        getChildren().add(dialogBox);
        
        updateSlide();
        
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

    private void updateSlide() {
        TourSlide slide = slides.get(currentSlide);
        
        // Fade out/in effect for content
        FadeTransition fadeOut = new FadeTransition(Duration.millis(150), iconContainer);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            titleLabel.setText(slide.title);
            descLabel.setText(slide.description);
            iconContainer.getChildren().clear();
            Node icon = getIcon(slide.iconPath, 90);
            iconContainer.getChildren().add(icon);
            
            FadeTransition fadeIn = new FadeTransition(Duration.millis(150), iconContainer);
            fadeIn.setToValue(1);
            fadeIn.play();
        });
        fadeOut.play();

        updateDots();
        
        if (currentSlide == slides.size() - 1) {
            nextBtnLabel.setText("Get Started");
        } else {
            nextBtnLabel.setText("Next");
        }
    }

    private void updateDots() {
        dotContainer.getChildren().clear();
        for (int i = 0; i < slides.size(); i++) {
            javafx.scene.shape.Circle dot = new javafx.scene.shape.Circle(4);
            if (i == currentSlide) {
                dot.setFill(javafx.scene.paint.Color.web("#60915c"));
                dot.setRadius(5);
            } else {
                dot.setFill(javafx.scene.paint.Color.web("#d9d9d9"));
            }
            dotContainer.getChildren().add(dot);
        }
    }

    private void closeWithAnimation(Runnable onClose) {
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
            if (onClose != null) onClose.run();
        });
        allPt.play();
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
