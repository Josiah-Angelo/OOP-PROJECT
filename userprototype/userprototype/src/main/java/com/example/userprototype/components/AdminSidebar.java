package com.example.userprototype.components;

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
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

public class AdminSidebar extends VBox {

    private static final String SIDEBAR_COLOR = "#363636";
    private static final String WHITE = "#FFFFFF";

    private Stage primaryStage;
    private List<NavButton> navButtons = new ArrayList<>();
    private boolean isExpanded = false;
    private String activeTabId;
    private com.example.userprototype.MainController.UnsavedChangesProvider unsavedGuard;

    public void setUnsavedGuard(com.example.userprototype.MainController.UnsavedChangesProvider guard) {
        this.unsavedGuard = guard;
    }

    public AdminSidebar(Stage stage, String activeTabId) {
        this.primaryStage = stage;
        this.activeTabId = activeTabId;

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

        // Nav Items (Admin specific)
        addNavButton(new NavButton("homeNavItem", "Dashboard", "home.png", "home_dark.png", () -> new com.example.userprototype.views.AdminDashboard(primaryStage).show()));
        addNavButton(new NavButton("personNavItem", "Manage Students", "students.png", "students_dark.png", () -> new com.example.userprototype.views.ManageStudents(primaryStage).show()));
        addNavButton(new NavButton("rewardsNavItem", "Manage Rewards", "rewards.png", "rewards_dark.png", () -> new com.example.userprototype.views.ManageRewards(primaryStage).show()));
        addNavButton(new NavButton("reportsNavItem", "Reports", "reports.png", "reports_dark.png", () -> new com.example.userprototype.views.ViewReports(primaryStage).show()));
        addNavButton(new NavButton("settingsNavItem", "Settings", "settings.png", "settings_dark.png", () -> new com.example.userprototype.views.AdminSettings(primaryStage).show()));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        getChildren().add(spacer);

        // Logout
        addNavButton(new NavButton("logoutNavItem", "Logout", "logout.png", "logout_dark.png", () -> {
            javafx.scene.Scene scene = primaryStage.getScene();
            if (scene != null) {
                javafx.scene.Parent originalRoot = scene.getRoot();
                if (!(originalRoot instanceof StackPane)) {
                    StackPane newRoot = new StackPane();
                    scene.setRoot(newRoot);
                    newRoot.getChildren().add(originalRoot);
                }
                
                StackPane currentRoot = (StackPane) scene.getRoot();
                Node[] modalNode = new Node[1];
                com.example.userprototype.views.LogoutModal modal = new com.example.userprototype.views.LogoutModal(
                    () -> {
                        try { new com.example.userprototype.views.LoginScreen().start(primaryStage); } catch (Exception ex) {}
                    },
                    () -> {
                        if (modalNode[0] != null) currentRoot.getChildren().remove(modalNode[0]);
                    }
                );
                modalNode[0] = modal.getView();
                currentRoot.getChildren().add(modalNode[0]);
            }
        }));
        
        // Initial setup for the active tab
        selectTab(activeTabId);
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
            }
        });
        tl.play();
    }

    private void addNavButton(NavButton btn) {
        navButtons.add(btn);
        getChildren().add(btn);
        
        btn.setOnMouseClicked(e -> {
            if (btn.id.equals(activeTabId)) return;
            if (unsavedGuard != null && unsavedGuard.hasUnsavedChanges()) {
                com.example.userprototype.components.CustomAlert confirm = new com.example.userprototype.components.CustomAlert(
                    com.example.userprototype.components.CustomAlert.Type.CONFIRMATION, 
                    "Unsaved Changes", 
                    "You have unsaved changes. Are you sure you want to leave?");
                if (!confirm.showAndWait()) {
                    return;
                }
            }
            javafx.application.Platform.runLater(() -> {
                btn.action.run();
            });
        });
    }

    public void selectTab(String id) {
        for (NavButton btn : navButtons) {
            btn.setActive(btn.id.equals(id));
        }
    }

    private Node getIcon(String name, double size) {
        try {
            String path = getClass().getResource("/com/example/userprototype/icons/" + name).toExternalForm();
            Image img = new Image(path);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(size);
            iv.setFitHeight(size);
            iv.setPreserveRatio(true);
            iv.setSmooth(true);
            return iv;
        } catch (Exception e) {
            return new Label();
        }
    }

    private class NavButton extends StackPane {
        String id;
        String name;
        String whiteIcon;
        String darkIcon;
        Runnable action;
        boolean isActive = false;
        
        ImageView iconView;
        Label label;
        StackPane iconWrapper;
        
        javafx.scene.shape.SVGPath topBridge;
        javafx.scene.shape.SVGPath botBridge;
        HBox contentBox;

        public NavButton(String id, String name, String whiteIcon, String darkIcon, Runnable action) {
            this.id = id;
            this.name = name;
            this.whiteIcon = whiteIcon;
            this.darkIcon = darkIcon;
            this.action = action;

            setPrefHeight(60);
            setMinHeight(60);
            setCursor(Cursor.HAND);

            contentBox = new HBox();
            contentBox.setAlignment(Pos.CENTER_LEFT);
            contentBox.setPadding(new Insets(0, 0, 0, 22));

            iconView = (ImageView) getIcon(whiteIcon, 30);
            
            iconWrapper = new StackPane(iconView);
            iconWrapper.setMinSize(40, 40);
            iconWrapper.setMaxSize(40, 40);
            iconWrapper.setStyle("-fx-background-color: transparent; -fx-background-radius: 20;");
            
            label = new Label(name);
            label.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: white;");
            label.setOpacity(0);
            label.setManaged(false);
            label.setVisible(false);
            
            HBox.setMargin(label, new Insets(0, 0, 0, 20));

            contentBox.getChildren().addAll(iconWrapper, label);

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
                    if (id.equals("settingsNavItem")) {
                        iconWrapper.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 20px;");
                    } else {
                        contentBox.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 12px;");
                    }
                }
            });
            setOnMouseExited(e -> {
                if (!isActive) {
                    if (id.equals("settingsNavItem")) {
                        iconWrapper.setStyle("-fx-background-color: transparent; -fx-background-radius: 20px;");
                    } else {
                        contentBox.setStyle("-fx-background-color: transparent;");
                    }
                }
            });
        }

        public void setActive(boolean active) {
            this.isActive = active;
            
            minWidthProperty().unbind();
            prefWidthProperty().unbind();
            maxWidthProperty().unbind();
            
            if (active) {
                if (id.equals("settingsNavItem")) {
                    contentBox.setStyle("-fx-background-color: transparent;");
                    topBridge.setVisible(false);
                    botBridge.setVisible(false);
                    iconWrapper.setStyle("-fx-background-color: white; -fx-background-radius: 20px;");
                    label.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: white;");
                    
                    try {
                        String path = getClass().getResource("/com/example/userprototype/icons/" + darkIcon).toExternalForm();
                        iconView.setImage(new Image(path));
                    } catch (Exception e) {}
                    
                    javafx.scene.effect.Lighting lighting = new javafx.scene.effect.Lighting();
                    lighting.setDiffuseConstant(1.5);
                    lighting.setSpecularConstant(0.0);
                    lighting.setSpecularExponent(0.0);
                    lighting.setSurfaceScale(0.0);
                    lighting.setLight(new javafx.scene.effect.Light.Distant(45, 45, javafx.scene.paint.Color.web("#60915c")));
                    iconView.setEffect(lighting);
                } else {
                    minWidthProperty().bind(AdminSidebar.this.widthProperty().add(14));
                    prefWidthProperty().bind(AdminSidebar.this.widthProperty().add(14));
                    maxWidthProperty().bind(AdminSidebar.this.widthProperty().add(14));
                    
                    contentBox.setStyle("-fx-background-color: " + WHITE + "; -fx-background-radius: 24px 0 0 24px;");
                    topBridge.setVisible(true);
                    botBridge.setVisible(true);
                    iconWrapper.setStyle("-fx-background-color: transparent;");
                    try {
                        iconView.setImage(new Image(getClass().getResource("/com/example/userprototype/icons/" + darkIcon).toExternalForm()));
                    } catch(Exception ignored){}
                    label.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #363636;");
                    
                    javafx.scene.effect.Lighting lighting = new javafx.scene.effect.Lighting();
                    lighting.setDiffuseConstant(1.5);
                    lighting.setSpecularConstant(0.0);
                    lighting.setSpecularExponent(0.0);
                    lighting.setSurfaceScale(0.0);
                    lighting.setLight(new javafx.scene.effect.Light.Distant(45, 45, javafx.scene.paint.Color.web("#60915c")));
                    iconView.setEffect(lighting);
                }
            } else {
                minWidthProperty().unbind();
                prefWidthProperty().unbind();
                maxWidthProperty().unbind();
                setMinWidth(USE_PREF_SIZE);
                setPrefWidth(USE_COMPUTED_SIZE);
                setMaxWidth(Double.MAX_VALUE);

                setStyle("-fx-background-color: transparent;");
                iconWrapper.setStyle("-fx-background-color: transparent; -fx-background-radius: 20px;");
                try {
                    iconView.setImage(new Image(getClass().getResource("/com/example/userprototype/icons/" + whiteIcon).toExternalForm()));
                } catch(Exception ignored){}
                label.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: white;");
            }
        }

        public void showLabel(boolean show) {
            label.setManaged(show);
            label.setVisible(show);
            if (show) {
                Timeline tl = new Timeline(new KeyFrame(Duration.millis(150), new KeyValue(label.opacityProperty(), 1)));
                tl.play();
            } else {
                label.setOpacity(0);
            }
        }
    }
}