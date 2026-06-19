package com.example.userprototype.views;

import com.example.userprototype.MainController;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.util.Duration;

import java.io.InputStream;

public class LoadingView {

    private MainController mainController;
    private StackPane view;

    public LoadingView(MainController mainController) {
        this.mainController = mainController;
        buildView();
    }

    public Node getView() {
        return view;
    }

    private void buildView() {
        view = new StackPane();
        view.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        view.setStyle("-fx-background-color: white; -fx-background-radius: 24px;");

        // Sub-pane to hold the image so the clip doesn't cut off the master drop shadow
        StackPane bgPane = new StackPane();
        try {
            String bgUrl = getClass().getResource("/com/example/userprototype/icons/LOADINGbggg.png").toExternalForm();
            bgPane.setStyle("-fx-background-color: white; " +
                            "-fx-background-image: url('" + bgUrl + "'); " +
                            "-fx-background-size: cover; " +
                            "-fx-background-position: center; " +
                            "-fx-background-repeat: no-repeat; " +
                            "-fx-background-radius: 24px;");
            
            // Frosted fade overlay to lower the background opacity so the logo pops
            javafx.scene.layout.Region fadeOverlay = new javafx.scene.layout.Region();
            fadeOverlay.setStyle("-fx-background-color: rgba(255, 255, 255, 0.65);");
            bgPane.getChildren().add(fadeOverlay);
            
            // Force crop the background image to 24px radius
            javafx.scene.shape.Rectangle viewClip = new javafx.scene.shape.Rectangle();
            viewClip.setArcWidth(48);
            viewClip.setArcHeight(48);
            viewClip.widthProperty().bind(view.widthProperty());
            viewClip.heightProperty().bind(view.heightProperty());
            bgPane.setClip(viewClip);
            
            view.getChildren().add(bgPane);
        } catch (Exception ignored) {}

        ImageView logoView = null;
        try {
            InputStream stream = getClass().getResourceAsStream("/com/example/userprototype/icons/LOADINGLOGO_transparent.png");
            if (stream != null) {
                logoView = new ImageView(new Image(stream));
                logoView.setPreserveRatio(true);
                logoView.setFitWidth(120);
                logoView.setFitHeight(120); // Forces vertical bounds to strictly fit inside mask container
            }
        } catch (Exception ignored) {}

        if (logoView != null) {
            StackPane logoContainer = new StackPane(logoView);
            logoContainer.setPrefSize(120, 120);
            logoContainer.setMaxSize(120, 120);

            // A radial sweep wipe clip
            Arc clip = new Arc();
            clip.setCenterX(60);  // Center horizontally inside the 120x120 strict container
            clip.setCenterY(60);  // Center vertically
            clip.setRadiusX(120); // Large enough radius
            clip.setRadiusY(120);
            clip.setStartAngle(90); // Start at 12 o'clock
            clip.setLength(0); // Initially hidden (0 degrees)
            clip.setType(ArcType.ROUND);

            logoContainer.setClip(clip);
            view.getChildren().add(logoContainer);

            logoContainer.setOpacity(0);
            logoContainer.setScaleX(0.85);
            logoContainer.setScaleY(0.85);

            // Clockwise reveal animation with elegant fade and scale
            Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, 
                    new KeyValue(clip.lengthProperty(), 0),
                    new KeyValue(logoContainer.opacityProperty(), 0),
                    new KeyValue(logoContainer.scaleXProperty(), 0.85),
                    new KeyValue(logoContainer.scaleYProperty(), 0.85)
                ),
                new KeyFrame(Duration.millis(400),
                    new KeyValue(logoContainer.opacityProperty(), 1.0)
                ),
                new KeyFrame(Duration.seconds(2.0), 
                    new KeyValue(clip.lengthProperty(), -360, javafx.animation.Interpolator.EASE_BOTH),
                    new KeyValue(logoContainer.scaleXProperty(), 1.0, javafx.animation.Interpolator.EASE_OUT),
                    new KeyValue(logoContainer.scaleYProperty(), 1.0, javafx.animation.Interpolator.EASE_OUT)
                )
            );
            
            timeline.setOnFinished(e -> {
                PauseTransition pause = new PauseTransition(Duration.seconds(0.5));
                pause.setOnFinished(ev -> {
                    checkAndNavigate();
                });
                pause.play();
            });
            
            javafx.application.Platform.runLater(timeline::play);
        } else {
            PauseTransition pause = new PauseTransition(Duration.seconds(2.0));
            pause.setOnFinished(ev -> {
                checkAndNavigate();
            });
            pause.play();
        }
    }

    private void checkAndNavigate() {
        try {
            String[] session = com.example.userprototype.db.SessionManager.getRememberedSession();
            if (session != null && session.length == 2) {
                String type = session[0];
                String id = session[1];
                if ("admin".equals(type)) {
                    new AdminDashboard(mainController.getStage()).show();
                    return;
                } else if ("student".equals(type)) {
                    com.example.userprototype.db.SessionManager.setCurrentStudentId(id);
                    mainController.setCenterViewAnimated(new CombinedDashboardView(mainController).getView(), true);
                    return;
                }
            }
            new LoginScreen().start(mainController.getStage());
        } catch (Throwable ex) {
            try { new LoginScreen().start(mainController.getStage()); } catch (Exception ignored) {}
        }
    }
}
