package com.example.userprototype.components;

import com.example.userprototype.MainController;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class Sidebar extends VBox {

    private static final String SIDEBAR_COLOR = "#363636";
    private static final String WHITE = "#FFFFFF";

    private MainController mainController;
    private List<NavButton> navButtons = new ArrayList<>();
    private boolean isExpanded = false;

    public Sidebar(MainController mainController) {
        this.mainController = mainController;

        setPrefWidth(84);
        setMinWidth(84);
        setMaxWidth(84);
        setStyle("-fx-background-color: " + SIDEBAR_COLOR + "; -fx-background-radius: 24px;");
        setAlignment(Pos.TOP_LEFT);
        setPadding(new Insets(14, 0, 14, 0));
        setViewOrder(-1.0); // Render on top of adjacent containers
        
        // Logo
        HBox logoContainer = new HBox(15);
        logoContainer.setPadding(new Insets(20, 0, 30, 17));
        logoContainer.setAlignment(Pos.CENTER_LEFT);
        Node logoIcon = getIcon("logo.png", 50);
        Label logoLabel = new Label("Sprout");
        logoLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: 900; -fx-font-size: 30px; -fx-text-fill: white;");
        logoLabel.setOpacity(0);
        logoLabel.setManaged(false);
        logoLabel.setVisible(false);
        logoContainer.getChildren().addAll(logoIcon, logoLabel);
        getChildren().add(logoContainer);

        // Hover expansion logic
        setOnMouseEntered(e -> expandSidebar(logoLabel));
        setOnMouseExited(e -> collapseSidebar(logoLabel));

        // Nav Items
        addNavButton(new NavButton("nav_dashboard", "Dashboard", "home.png", "home.png", () -> mainController.navigateToDashboard()));
        addNavButton(new NavButton("nav_submit_bottles", "Submit Bottles", "bottle.png", "bottle.png", () -> mainController.navigateToSubmitBottles()));
        addNavButton(new NavButton("nav_rewards", "Rewards", "rewards.png", "rewards.png", () -> mainController.navigateToRewards()));
        addNavButton(new NavButton("nav_leaderboard", "Leaderboard", "chart.png", "chart.png", () -> mainController.navigateToLeaderboard()));
        addNavButton(new NavButton("nav_reports", "Reports", "reports.png", "reports.png", () -> mainController.navigateToReports()));
        addNavButton(new NavButton("nav_profile", "Profile", "students.png", "students.png", () -> mainController.navigateToProfile()));
        addNavButton(new NavButton("nav_settings", "Settings", "settings.png", "settings.png", () -> mainController.navigateToSettings()));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        getChildren().add(spacer);

        // Logout
        addNavButton(new NavButton("nav_logout", "Logout", "logout.png", "logout.png", () -> mainController.showLogoutModal()));
    }

    private void expandSidebar(Label logoLabel) {
        if (isExpanded) return;
        isExpanded = true;
        logoLabel.setManaged(true);
        logoLabel.setVisible(true);
        
        Timeline tl = new Timeline(
            new KeyFrame(Duration.millis(200), 
                new KeyValue(minWidthProperty(), 300),
                new KeyValue(prefWidthProperty(), 300),
                new KeyValue(maxWidthProperty(), 300),
                new KeyValue(logoLabel.opacityProperty(), 1)
            )
        );
        for (NavButton btn : navButtons) {
            btn.showLabel(true);
            btn.setActive(btn.isActive);
        }
        tl.play();
    }

    private void collapseSidebar(Label logoLabel) {
        if (!isExpanded) return;
        isExpanded = false;
        
        Timeline tl = new Timeline(
            new KeyFrame(Duration.millis(200), 
                new KeyValue(minWidthProperty(), 84),
                new KeyValue(prefWidthProperty(), 84),
                new KeyValue(maxWidthProperty(), 84),
                new KeyValue(logoLabel.opacityProperty(), 0)
            )
        );
        tl.setOnFinished(e -> {
            logoLabel.setManaged(false);
            logoLabel.setVisible(false);
            for (NavButton btn : navButtons) {
                btn.showLabel(false);
                btn.setActive(btn.isActive);
            }
        });
        tl.play();
    }

    private void addNavButton(NavButton btn) {
        navButtons.add(btn);
        getChildren().add(btn);
        
        btn.setOnMouseClicked(e -> {
            // Set active visually BEFORE navigating to avoid UI delay
            setActive(btn);
            javafx.application.Platform.runLater(() -> {
                btn.action.run();
            });
        });
    }

    public void setActive(NavButton activeBtn) {
        if (activeBtn.name.equals("Logout")) return;
        
        for (NavButton btn : navButtons) {
            btn.setActive(btn == activeBtn);
        }
    }

    public void selectDashboard() {
        if (!navButtons.isEmpty()) {
            setActive(navButtons.get(0));
        }
    }

    public void selectTab(String name) {
        for (NavButton btn : navButtons) {
            if (btn.name.equals(name)) {
                setActive(btn);
                break;
            }
        }
    }

    private Node getIcon(String n, double s) {
        try {
            String path = "/com/example/userprototype/icons/" + n;
            InputStream stream = getClass().getResourceAsStream(path);
            if (stream == null) {
                if (n.equals("App_Logo.jpg")) stream = getClass().getResourceAsStream("/com/example/userprototype/icons/logo.png");
            }
            if (stream == null) throw new IllegalArgumentException("Resource not found");

            Image img = new Image(stream);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(s);
            iv.setFitHeight(s);
            iv.setPreserveRatio(true);
            return iv;
        } catch (Exception e) {
            Region placeholder = new Region();
            placeholder.setPrefSize(s, s);
            placeholder.setMinSize(s, s);
            placeholder.setMaxSize(s, s);
            placeholder.setStyle("-fx-background-color: #999999; -fx-background-radius: 4;");
            return placeholder;
        }
    }

    private class NavButton extends StackPane {
        String id;
        String name;
        String inactiveIconPath;
        String activeIconPath;
        Runnable action;
        ImageView iconView;
        Label textLabel;
        boolean isActive = false;
        StackPane iconWrapper;
        
        javafx.scene.shape.SVGPath topBridge;
        javafx.scene.shape.SVGPath botBridge;
        HBox contentBox;

        public NavButton(String id, String name, String inactiveIconPath, String activeIconPath, Runnable action) {
            this.id = id;
            this.name = name;
            this.inactiveIconPath = inactiveIconPath;
            this.activeIconPath = activeIconPath;
            this.action = action;
            setId(id);

            setPrefHeight(74);
            setMinHeight(74);
            setCursor(Cursor.HAND);

            contentBox = new HBox();
            contentBox.setAlignment(Pos.CENTER_LEFT);
            contentBox.setPadding(new Insets(0, 0, 0, 17));

            Node iconNode = getIcon(inactiveIconPath, 44);
            if (iconNode instanceof ImageView) {
                this.iconView = (ImageView) iconNode;
                javafx.scene.effect.ColorAdjust colorAdjust = new javafx.scene.effect.ColorAdjust();
                colorAdjust.setBrightness(1.0);
                this.iconView.setEffect(colorAdjust);
            }
            
            iconWrapper = new StackPane(iconNode);
            iconWrapper.setMinSize(50, 50);
            iconWrapper.setMaxSize(50, 50);
            iconWrapper.setStyle("-fx-background-color: transparent; -fx-background-radius: 25;");
            
            textLabel = new Label(name);
            textLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-text-fill: white; -fx-font-weight: bold;");
            textLabel.setOpacity(0);
            textLabel.setManaged(false);
            textLabel.setVisible(false);
            
            HBox.setMargin(textLabel, new Insets(0, 0, 0, 17));

            contentBox.getChildren().addAll(iconWrapper, textLabel);

            topBridge = new javafx.scene.shape.SVGPath();
            topBridge.setContent("M 0 24 A 24 24 0 0 0 24 0 L 24 24 Z");
            topBridge.setFill(Color.web(WHITE));
            topBridge.setTranslateY(-24);
            topBridge.setVisible(false);
            StackPane.setAlignment(topBridge, Pos.TOP_RIGHT);

            botBridge = new javafx.scene.shape.SVGPath();
            botBridge.setContent("M 0 0 A 24 24 0 0 1 24 24 L 24 0 Z");
            botBridge.setFill(Color.web(WHITE));
            botBridge.setTranslateY(24);
            botBridge.setVisible(false);
            StackPane.setAlignment(botBridge, Pos.BOTTOM_RIGHT);
        getChildren().addAll(topBridge, botBridge, contentBox);

            setOnMouseEntered(e -> {
                if (!isActive) {
                    if (id.equals("nav_settings")) {
                        iconWrapper.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 20px;");
                    } else {
                        contentBox.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 12px;");
                    }
                }
            });
            setOnMouseExited(e -> {
                if (!isActive) {
                    if (id.equals("nav_settings")) {
                        iconWrapper.setStyle("-fx-background-color: transparent; -fx-background-radius: 20px;");
                    } else {
                        contentBox.setStyle("-fx-background-color: transparent;");
                    }
                }
            });
            
            setOnMouseClicked(e -> {
                if (action != null) action.run();
            });
        }

        public void showLabel(boolean show) {
            if (show) {
                textLabel.setManaged(true);
                textLabel.setVisible(true);
                Timeline tl = new Timeline(new KeyFrame(Duration.millis(200), new KeyValue(textLabel.opacityProperty(), 1)));
                tl.play();
            } else {
                textLabel.setOpacity(0);
                textLabel.setManaged(false);
                textLabel.setVisible(false);
            }
        }

        public void setActive(boolean active) {
            this.isActive = active;
            
            minWidthProperty().unbind();
            prefWidthProperty().unbind();
            maxWidthProperty().unbind();
            
            if (active) {
                if (id.equals("nav_settings")) {
                    contentBox.setStyle("-fx-background-color: transparent;");
                    topBridge.setVisible(false);
                    botBridge.setVisible(false);
                    iconWrapper.setStyle("-fx-background-color: white; -fx-background-radius: 20px;");
                    textLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 22px; -fx-text-fill: white;");
                    
                    try {
                        java.io.InputStream stream = getClass().getResourceAsStream("/com/example/userprototype/icons/" + activeIconPath);
                        if (stream != null) iconView.setImage(new Image(stream));
                    } catch (Exception e) {}
                    
                    javafx.scene.effect.Lighting lighting = new javafx.scene.effect.Lighting();
                    lighting.setDiffuseConstant(1.5);
                    lighting.setSpecularConstant(0.0);
                    lighting.setSpecularExponent(0.0);
                    lighting.setSurfaceScale(0.0);
                    lighting.setLight(new javafx.scene.effect.Light.Distant(45, 45, javafx.scene.paint.Color.web("#60915c")));
                    iconView.setEffect(lighting);
                } else {
                    minWidthProperty().bind(Sidebar.this.widthProperty().add(14));
                    prefWidthProperty().bind(Sidebar.this.widthProperty().add(14));
                    maxWidthProperty().bind(Sidebar.this.widthProperty().add(14));
                    
                    contentBox.setStyle("-fx-background-color: white; -fx-background-radius: 24px 0 0 24px;");
                    topBridge.setVisible(true);
                    botBridge.setVisible(true);
                    iconWrapper.setStyle("-fx-background-color: transparent;");
                    try {
                        java.io.InputStream stream = getClass().getResourceAsStream("/com/example/userprototype/icons/" + activeIconPath);
                        if (stream != null) iconView.setImage(new Image(stream));
                    } catch (Exception ignored) {}
                    textLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 22px; -fx-text-fill: #60915c;");
                    
                    javafx.scene.effect.Lighting lighting = new javafx.scene.effect.Lighting();
                    lighting.setDiffuseConstant(1.5);
                    lighting.setSpecularConstant(0.0);
                    lighting.setSpecularExponent(0.0);
                    lighting.setSurfaceScale(0.0);
                    lighting.setLight(new javafx.scene.effect.Light.Distant(45, 45, javafx.scene.paint.Color.web("#60915c")));
                    iconView.setEffect(lighting);
                }
            } else {
                setMinWidth(USE_PREF_SIZE);
                setPrefWidth(USE_COMPUTED_SIZE);
                setMaxWidth(Double.MAX_VALUE);
                
                contentBox.setStyle("-fx-background-color: transparent;");
                topBridge.setVisible(false);
                botBridge.setVisible(false);
                textLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-text-fill: white; -fx-font-weight: bold;");
                iconWrapper.setStyle("-fx-background-color: transparent; -fx-background-radius: 25;");
                if (iconView != null) {
                    try {
                        InputStream stream = getClass().getResourceAsStream("/com/example/userprototype/icons/" + inactiveIconPath);
                        if (stream != null) iconView.setImage(new Image(stream));
                    } catch (Exception ignored) {}
                    javafx.scene.effect.ColorAdjust colorAdjust = new javafx.scene.effect.ColorAdjust();
                    colorAdjust.setBrightness(1.0);
                    iconView.setEffect(colorAdjust);
                }
            }
        }
    }
}
