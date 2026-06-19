package com.example.userprototype.components;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.util.Duration;

import java.util.List;

public class QuickGuideOverlay extends StackPane {

    public static class GuideStep {
        public java.util.function.Supplier<Node> targetNodeSupplier;
        public String title;
        public String description;
        public Runnable onBeforeShow;

        public GuideStep(java.util.function.Supplier<Node> targetNodeSupplier, String title, String description, Runnable onBeforeShow) {
            this.targetNodeSupplier = targetNodeSupplier;
            this.title = title;
            this.description = description;
            this.onBeforeShow = onBeforeShow;
        }
        
        public GuideStep(java.util.function.Supplier<Node> targetNodeSupplier, String title, String description) {
            this(targetNodeSupplier, title, description, null);
        }
    }

    private List<GuideStep> steps;
    private int currentStepIndex = 0;
    private java.util.function.Consumer<Boolean> onComplete;
    private Pane overlayPane;
    private VBox tooltipBox;
    private Polygon tooltipPointer;
    
    private AnimationTimer trackerTimer;
    private Bounds lastBounds;
    private double lastSceneWidth = -1;
    private double lastSceneHeight = -1;
    private double lastBoxHeight = -1;
    private Shape clippedOverlay;

    public QuickGuideOverlay(List<GuideStep> steps, java.util.function.Consumer<Boolean> onComplete) {
        this.steps = steps;
        this.onComplete = onComplete;
        
        setStyle("-fx-background-color: transparent;");
        setPickOnBounds(false);
        
        // Ensure this renders on top of everything, including Sidebar (-1.0)
        setViewOrder(-100.0);

        overlayPane = new Pane();
        overlayPane.setStyle("-fx-background-color: transparent;");
        // Consume clicks outside the tooltip to prevent interaction with the app
        overlayPane.setOnMouseClicked(e -> e.consume());
        
        tooltipBox = new VBox(10);
        tooltipBox.setStyle("-fx-background-color: white; -fx-background-radius: 16px; -fx-padding: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 5);");
        tooltipBox.setMinWidth(300);
        tooltipBox.setPrefWidth(300);
        tooltipBox.setMaxWidth(300);
        
        tooltipPointer = new Polygon(0, 0, 20, 0, 10, -15);
        tooltipPointer.setFill(Color.WHITE);

        // Make the overlay fill the entire StackPane
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        StackPane.setAlignment(overlayPane, javafx.geometry.Pos.TOP_LEFT);
        
        getChildren().add(overlayPane);
        
        // Bind overlayPane to match the size of this StackPane
        overlayPane.prefWidthProperty().bind(widthProperty());
        overlayPane.prefHeightProperty().bind(heightProperty());
        
        // Wait for layout pass before showing first step
        Platform.runLater(this::showCurrentStep);

        trackerTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updatePositionIfChanged();
            }
        };
    }

    private void updatePositionIfChanged() {
        if (currentStepIndex >= steps.size()) return;
        GuideStep step = steps.get(currentStepIndex);
        Node targetNode = step.targetNodeSupplier.get();
        if (targetNode == null || targetNode.getScene() == null) return;

        Bounds currentBounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        double currentSceneWidth = getScene() != null ? getScene().getWidth() : overlayPane.getWidth();
        double currentSceneHeight = getScene() != null ? getScene().getHeight() : overlayPane.getHeight();
        double currentBoxHeight = tooltipBox.getHeight();

        if (lastBounds == null || !lastBounds.equals(currentBounds) || 
            currentSceneWidth != lastSceneWidth || currentSceneHeight != lastSceneHeight ||
            currentBoxHeight != lastBoxHeight) {
            
            lastBounds = currentBounds;
            lastSceneWidth = currentSceneWidth;
            lastSceneHeight = currentSceneHeight;
            lastBoxHeight = currentBoxHeight;
            
            updateOverlayLayout(currentBounds);
        }
    }

    private void showCurrentStep() {
        if (currentStepIndex >= steps.size()) {
            finishGuide(false);
            return;
        }

        GuideStep step = steps.get(currentStepIndex);
        
        // Hide tooltip and clear overlay immediately to prevent lag/lingering during transitions
        tooltipBox.setOpacity(0);
        tooltipPointer.setOpacity(0);
        overlayPane.getChildren().clear();
        
        if (step.onBeforeShow != null) {
            step.onBeforeShow.run();
        }

        // Wait a small delay to ensure any UI tab switching layout is complete
        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(350));
        pause.setOnFinished(e -> {
            Node targetNode = step.targetNodeSupplier.get();
            if (targetNode == null || targetNode.getScene() == null) {
                // Target is not visible/ready, skip step
                currentStepIndex++;
                showCurrentStep();
                return;
            }

            buildTooltipUI(step);
            
            // Calculate initial bounds and do first layout
            Bounds bounds = targetNode.localToScene(targetNode.getBoundsInLocal());
            lastBounds = bounds;
            lastSceneWidth = getScene() != null ? getScene().getWidth() : overlayPane.getWidth();
            lastSceneHeight = getScene() != null ? getScene().getHeight() : overlayPane.getHeight();
            
            updateOverlayLayout(bounds);
            
            // Make tooltip visible with animation
            tooltipBox.setOpacity(0);
            tooltipBox.setTranslateY(10);
            tooltipPointer.setOpacity(0);
            
            overlayPane.getChildren().setAll(clippedOverlay, tooltipPointer, tooltipBox);

            FadeTransition ft = new FadeTransition(Duration.millis(300), tooltipBox);
            ft.setToValue(1);
            TranslateTransition tt = new TranslateTransition(Duration.millis(300), tooltipBox);
            tt.setToY(0);
            
            FadeTransition ft2 = new FadeTransition(Duration.millis(300), tooltipPointer);
            ft2.setToValue(1);

            new ParallelTransition(ft, tt, ft2).play();
            
            trackerTimer.start();
        });
        pause.play();
    }

    private void buildTooltipUI(GuideStep step) {

        // Build tooltip
        tooltipBox.getChildren().clear();
        
        Label titleLbl = new Label(step.title);
        titleLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #363636;");
        
        Label descLbl = new Label(step.description);
        descLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #5a5a5a;");
        descLbl.setWrapText(true);

        HBox btnRow = new HBox(15);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Label skipLbl = new Label("Skip");
        skipLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #777777; -fx-cursor: hand;");
        skipLbl.setOnMouseClicked(event -> finishGuide(true));

        StackPane nextBtn = new StackPane();
        nextBtn.setStyle("-fx-background-color: #60915c; -fx-background-radius: 8px; -fx-cursor: hand; -fx-padding: 8 16;");
        Label nextLbl = new Label(currentStepIndex == steps.size() - 1 ? "Finish" : "Next");
        nextLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");
        nextBtn.getChildren().add(nextLbl);
        nextBtn.setOnMouseClicked(event -> {
            if (currentStepIndex == steps.size() - 1) {
                // Determine if we should not show again
                boolean dontShow = false;
                if (tooltipBox.getChildren().size() > 3 && tooltipBox.getChildren().get(3) instanceof javafx.scene.control.CheckBox) {
                    dontShow = ((javafx.scene.control.CheckBox)tooltipBox.getChildren().get(3)).isSelected();
                }
                finishGuide(dontShow);
            } else {
                currentStepIndex++;
                showCurrentStep();
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        btnRow.getChildren().addAll(skipLbl, spacer, nextBtn);
        
        javafx.scene.control.CheckBox dontShowBox = new javafx.scene.control.CheckBox("Don't show again");
        dontShowBox.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-text-fill: #777777;");
        
        if (currentStepIndex == steps.size() - 1) {
            tooltipBox.getChildren().addAll(titleLbl, descLbl, btnRow, dontShowBox);
        } else {
            tooltipBox.getChildren().addAll(titleLbl, descLbl, btnRow);
        }

    }

    private void updateOverlayLayout(Bounds bounds) {
        // Update Hole
        Rectangle fullScreen = new Rectangle(10000, 10000); // larger fallback
        Rectangle hole = new Rectangle(bounds.getMinX() - 10, bounds.getMinY() - 10, bounds.getWidth() + 20, bounds.getHeight() + 20);
        hole.setArcWidth(20);
        hole.setArcHeight(20);
        
        clippedOverlay = Shape.subtract(fullScreen, hole);
        clippedOverlay.setFill(Color.rgb(0, 0, 0, 0.65));
        
        if (overlayPane.getChildren().size() > 0) {
            overlayPane.getChildren().set(0, clippedOverlay);
        }

        // Position tooltip horizontally
        double gap = 15;
        double tooltipX = bounds.getMaxX() + gap;
        boolean pointRight = false;
        
        double sceneWidth = getScene() != null ? getScene().getWidth() : overlayPane.getWidth();
        double sceneHeight = getScene() != null ? getScene().getHeight() : overlayPane.getHeight();

        // Ensure tooltip stays on screen horizontally
        if (tooltipX + 300 > sceneWidth) {
            // Place on the left
            tooltipX = bounds.getMinX() - 300 - gap;
            pointRight = true;
        }

        tooltipBox.autosize(); // force accurate dimension calculation
        double actualHeight = tooltipBox.getHeight();
        if (actualHeight <= 0) actualHeight = tooltipBox.prefHeight(300);
        if (actualHeight < 50) actualHeight = 250; // Fallback

        // Position tooltip vertically
        double tooltipY = bounds.getMinY() + (bounds.getHeight() / 2) - (actualHeight / 2);
        
        // Ensure tooltip stays on screen vertically
        if (tooltipY + actualHeight > sceneHeight - 20) {
            tooltipY = sceneHeight - actualHeight - 20;
        }
        if (tooltipY < 20) {
            tooltipY = 20;
        }

        tooltipBox.setLayoutX(tooltipX);
        tooltipBox.setLayoutY(tooltipY);
        
        // Setup pointer
        tooltipPointer.getPoints().clear();
        double pointerY = bounds.getMinY() + (bounds.getHeight() / 2);
        
        // Clamp pointerY to be within the tooltipBox so it doesn't float outside
        if (pointerY < tooltipY + 20) pointerY = tooltipY + 20;
        if (pointerY > tooltipY + actualHeight - 20) pointerY = tooltipY + actualHeight - 20;

        if (pointRight) {
            // Box is on the left, point right
            tooltipPointer.getPoints().addAll(0.0, -10.0, 0.0, 10.0, 15.0, 0.0);
            tooltipPointer.setLayoutX(tooltipX + 300 - 1); // overlap slightly by 1px
            tooltipPointer.setLayoutY(pointerY);
        } else {
            // Box is on the right, point left
            tooltipPointer.getPoints().addAll(15.0, -10.0, 15.0, 10.0, 0.0, 0.0);
            tooltipPointer.setLayoutX(tooltipX - 15 + 1); // overlap slightly by 1px
            tooltipPointer.setLayoutY(pointerY);
        }
    }

    private void finishGuide(boolean dontShowAgain) {
        if (trackerTimer != null) trackerTimer.stop();
        FadeTransition ft = new FadeTransition(Duration.millis(300), this);
        ft.setToValue(0);
        ft.setOnFinished(e -> {
            if (getParent() instanceof Pane p) {
                p.getChildren().remove(this);
            }
            if (onComplete != null) onComplete.accept(dontShowAgain);
        });
        ft.play();
    }
}
