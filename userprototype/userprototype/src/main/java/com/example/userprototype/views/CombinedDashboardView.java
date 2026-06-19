package com.example.userprototype.views;

import com.example.userprototype.MainController;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class CombinedDashboardView {

    private MainController mainController;
    private ScrollPane scrollPane;

    public CombinedDashboardView(MainController mainController) {
        this.mainController = mainController;
        buildView();
    }

    private void buildView() {
        scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox contentBox = new VBox(20);
        contentBox.setStyle("-fx-background-color: transparent;");

        HeroDashboardView heroView = new HeroDashboardView(mainController);
        PersonalDashboardView personalView = new PersonalDashboardView(mainController);

        // Bind minimum heights so each dashboard dynamically fills exactly one full viewport screen
        ((javafx.scene.layout.Region) heroView.getView()).minHeightProperty().bind(scrollPane.viewportBoundsProperty().map(b -> b.getHeight()));
        ((javafx.scene.layout.Region) personalView.getView()).minHeightProperty().bind(scrollPane.viewportBoundsProperty().map(b -> b.getHeight()));

        // Smooth scroll callbacks for the chevrons
        heroView.setOnChevronClick(() -> {
            Timeline tl = new Timeline(new KeyFrame(Duration.millis(600),
                new KeyValue(scrollPane.vvalueProperty(), scrollPane.getVmax(), Interpolator.EASE_BOTH)));
            tl.play();
        });

        personalView.setOnChevronClick(() -> {
            Timeline tl = new Timeline(new KeyFrame(Duration.millis(600),
                new KeyValue(scrollPane.vvalueProperty(), scrollPane.getVmin(), Interpolator.EASE_BOTH)));
            tl.play();
        });

        contentBox.getChildren().addAll(heroView.getView(), personalView.getView());
        scrollPane.setContent(contentBox);
        
        StackPane root = new StackPane(scrollPane);
        
        
        // Tour logic moved to MainController
        
        // Keep a reference to root so we can return it
        this.scrollPane = scrollPane; // not ideal, let's keep a member variable for root
        this.rootNode = root;
    }

    private StackPane rootNode;

    public Node getView() {
        return rootNode;
    }
}
