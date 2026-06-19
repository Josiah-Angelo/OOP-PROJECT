package com.example.userprototype;

import com.example.userprototype.components.Sidebar;
import com.example.userprototype.views.*;
import com.example.userprototype.db.DataStore;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MainController {

    public interface UnsavedChangesProvider {
        boolean hasUnsavedChanges();
    }
    
    private UnsavedChangesProvider currentViewProvider = null;

    private double xOffset = 0;
    private double yOffset = 0;
    private boolean isTourActive = false;

    private Stage stage;
    private StackPane rootPane;
    private Sidebar sidebar;
    private StackPane contentArea;
    private boolean tourPlayedThisSession = false;

    public MainController(Stage stage) {
        this.stage = stage;
        DataStore.initialize();
        initUI();
    }

    public Stage getStage() {
        return stage;
    }

    public StackPane getRootPane() {
        return rootPane;
    }

    private void initUI() {
        rootPane = new StackPane();
        rootPane.setStyle("-fx-background-color: #EAEAEA; -fx-font-family: 'Poppins';");
        
        // Hide scrollbars globally
        rootPane.getStylesheets().add(createGlobalCss());

        sidebar = new Sidebar(this);
        StackPane.setAlignment(sidebar, javafx.geometry.Pos.TOP_LEFT);
        
        // Content Area
        contentArea = new StackPane();
        
        contentArea.paddingProperty().bind(
            javafx.beans.binding.Bindings.createObjectBinding(
                () -> {
                    double p = 14;
                    double leftInset = rootPane.getChildren().contains(sidebar) ? sidebar.getWidth() + p : p;
                    return new Insets(p, p, p, leftInset);
                },
                sidebar.widthProperty(),
                rootPane.getChildren()
            )
        );
        
        StackPane.setAlignment(contentArea, javafx.geometry.Pos.CENTER);
        
        rootPane.getChildren().addAll(contentArea, sidebar);

        double width = stage.getScene() != null ? stage.getScene().getWidth() : 1280;
        double height = stage.getScene() != null ? stage.getScene().getHeight() : 800;
        Scene scene = new Scene(rootPane, width, height);
        com.example.userprototype.components.AppConfig.applyWindowSettings(stage);
        stage.setTitle("Sprout — Application");
        try {
            stage.getIcons().add(new javafx.scene.image.Image(getClass().getResourceAsStream("/com/example/userprototype/icons/logo.png")));
        } catch (Exception ignored) {}
        stage.setScene(scene);
        com.example.userprototype.components.AppConfig.applyWindowSettings(stage);
        stage.show();

        // Default view removed from here to prevent loops when transitioning to dashboard.
        // navigateToLoadingView();
    }
    
    private String createGlobalCss() {
        String css = ".scroll-pane { -fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0; }\n" +
                     ".scroll-pane .viewport { -fx-background-color: transparent; }\n" +
                     ".scroll-bar:vertical { -fx-pref-width: 0; -fx-opacity: 0; -fx-padding: 0; }\n" +
                     ".scroll-bar:horizontal { -fx-pref-height: 0; -fx-opacity: 0; -fx-padding: 0; }";
        try {
            java.io.File temp = java.io.File.createTempFile("global", ".css");
            temp.deleteOnExit();
            java.nio.file.Files.write(temp.toPath(), css.getBytes());
            return temp.toURI().toURL().toExternalForm();
        } catch (Exception e) {
            return "";
        }
    }

    public void setCenterView(Node view, boolean showSidebar) {
        if (showSidebar) {
            if (!rootPane.getChildren().contains(sidebar)) {
                rootPane.getChildren().add(sidebar);
            }
        } else {
            rootPane.getChildren().remove(sidebar);
        }
        contentArea.getChildren().clear();
        view.setStyle(view.getStyle() + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");
        
        contentArea.getChildren().add(view);
    }

    private void showUnsavedChangesModal(Runnable onConfirm) {
        StackPane modal = new StackPane();
        modal.setStyle("-fx-background-color: rgba(0,0,0,0.5);");
        
        javafx.scene.layout.VBox box = new javafx.scene.layout.VBox(25);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 12px; -fx-padding: 40; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 0);");
        box.setMaxSize(500, 250);
        box.setAlignment(javafx.geometry.Pos.CENTER);
        
        Label lbl = new Label("You have unsaved changes. Are you sure you want to leave?");
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 18px; -fx-text-fill: #363636;");
        lbl.setWrapText(true);
        lbl.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        
        javafx.scene.layout.HBox btns = new javafx.scene.layout.HBox(15);
        btns.setAlignment(javafx.geometry.Pos.CENTER);
        
        StackPane yesBtn = new StackPane();
        yesBtn.setStyle("-fx-background-color: #c62828; -fx-background-radius: 8px; -fx-padding: 10 20;");
        yesBtn.setCursor(javafx.scene.Cursor.HAND);
        Label yLbl = new Label("Leave without saving");
        yLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: white;");
        yesBtn.getChildren().add(yLbl);
        
        StackPane noBtn = new StackPane();
        noBtn.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 8px; -fx-padding: 10 20;");
        noBtn.setCursor(javafx.scene.Cursor.HAND);
        Label nLbl = new Label("Cancel");
        nLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: #363636;");
        noBtn.getChildren().add(nLbl);
        
        yesBtn.setOnMouseClicked(e -> {
            contentArea.getChildren().remove(modal);
            onConfirm.run();
        });
        
        noBtn.setOnMouseClicked(e -> contentArea.getChildren().remove(modal));
        
        btns.getChildren().addAll(noBtn, yesBtn);
        box.getChildren().addAll(lbl, btns);
        modal.getChildren().add(box);
        contentArea.getChildren().add(modal);
    }

    private void performNavigation(Runnable navAction) {
        if (currentViewProvider != null && currentViewProvider.hasUnsavedChanges()) {
            showUnsavedChangesModal(() -> {
                currentViewProvider = null;
                navAction.run();
            });
        } else {
            currentViewProvider = null;
            navAction.run();
        }
    }

    public void setCenterViewAnimated(Node newView, boolean showSidebar) {
        if (showSidebar) {
            if (!rootPane.getChildren().contains(sidebar)) {
                rootPane.getChildren().add(sidebar);
            }
        } else {
            rootPane.getChildren().remove(sidebar);
        }
        
        newView.setStyle(newView.getStyle() + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 5);");
        
        if (contentArea.getChildren().isEmpty()) {
            contentArea.getChildren().add(newView);
        } else {
            java.util.List<Node> oldViews = new java.util.ArrayList<>(contentArea.getChildren());
            
            newView.setOpacity(0);
            contentArea.getChildren().add(newView);
            
            javafx.animation.ParallelTransition pt = new javafx.animation.ParallelTransition();
            
            for (Node oldView : oldViews) {
                javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(javafx.util.Duration.millis(250), oldView);
                fadeOut.setFromValue(oldView.getOpacity());
                fadeOut.setToValue(0.0);
                pt.getChildren().add(fadeOut);
            }
            
            javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(javafx.util.Duration.millis(250), newView);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            pt.getChildren().add(fadeIn);
            
            pt.setOnFinished(e -> contentArea.getChildren().removeAll(oldViews));
            pt.play();
        }
    }

    public void navigateWithSplitRevealToInstructions() {
        if (contentArea.getChildren().isEmpty()) return;
        Node currentView = contentArea.getChildren().get(0);
        Node newView = new InstructionsView(this).getView();
        
        javafx.scene.image.WritableImage snapshot = currentView.snapshot(new javafx.scene.SnapshotParameters(), null);
        
        javafx.scene.image.ImageView topHalf = new javafx.scene.image.ImageView(snapshot);
        topHalf.setViewport(new javafx.geometry.Rectangle2D(0, 0, snapshot.getWidth(), snapshot.getHeight() / 2));
        
        javafx.scene.image.ImageView bottomHalf = new javafx.scene.image.ImageView(snapshot);
        bottomHalf.setViewport(new javafx.geometry.Rectangle2D(0, snapshot.getHeight() / 2, snapshot.getWidth(), snapshot.getHeight() / 2));
        bottomHalf.setTranslateY(snapshot.getHeight() / 2);
        
        StackPane transitionPane = new StackPane(newView, topHalf, bottomHalf);
        StackPane.setAlignment(topHalf, javafx.geometry.Pos.TOP_CENTER);
        StackPane.setAlignment(bottomHalf, javafx.geometry.Pos.TOP_CENTER);
        
        contentArea.getChildren().clear();
        contentArea.getChildren().add(transitionPane);
        
        javafx.animation.Timeline tl = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(javafx.util.Duration.millis(300),
                new javafx.animation.KeyValue(topHalf.translateYProperty(), -snapshot.getHeight() / 2),
                new javafx.animation.KeyValue(bottomHalf.translateYProperty(), snapshot.getHeight())
            )
        );
        tl.setOnFinished(e -> setCenterView(newView, false));
        tl.play();
    }

    public void navigateWithSlideRightToWelcome() {
        if (contentArea.getChildren().isEmpty()) return;
        Node currentView = contentArea.getChildren().get(0);
        Node newView = new WelcomeView(this).getView();
        
        newView.setTranslateX(-1280);
        
        StackPane transitionPane = new StackPane(currentView, newView);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(transitionPane);
        
        javafx.animation.Timeline tl = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(javafx.util.Duration.millis(500),
                new javafx.animation.KeyValue(currentView.translateXProperty(), 1280),
                new javafx.animation.KeyValue(newView.translateXProperty(), 0)
            )
        );
        tl.setOnFinished(e -> {
            currentView.setTranslateX(0);
            setCenterView(newView, false);
        });
        tl.play();
    }

    public void navigateWithSlideLeftToHeroDashboard() {
        if (contentArea.getChildren().isEmpty()) return;
        Node currentView = contentArea.getChildren().get(0);
        Node newView = new CombinedDashboardView(this).getView();
        
        if (!rootPane.getChildren().contains(sidebar)) {
            rootPane.getChildren().add(sidebar);
        }
        sidebar.selectDashboard();
        
        newView.setTranslateX(1280);
        
        StackPane transitionPane = new StackPane(currentView, newView);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(transitionPane);
        
        javafx.animation.Timeline tl = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(javafx.util.Duration.millis(500),
                new javafx.animation.KeyValue(currentView.translateXProperty(), -1280),
                new javafx.animation.KeyValue(newView.translateXProperty(), 0)
            )
        );
        tl.setOnFinished(e -> {
            currentView.setTranslateX(0);
            setCenterView(newView, true);
            
            // Trigger tour immediately after slide if needed
            javafx.application.Platform.runLater(() -> {
                String studentId = com.example.userprototype.db.SessionManager.getCurrentStudentId();
                if (studentId != null && !com.example.userprototype.db.SessionManager.hasSeenTour(studentId) && !tourPlayedThisSession) {
                    tourPlayedThisSession = true;
                    startUserTour();
                }
            });
        });
        tl.play();
    }

    public void navigateWithSlideRightToInstructions() {
        if (contentArea.getChildren().isEmpty()) return;
        Node currentView = contentArea.getChildren().get(0);
        Node newView = new InstructionsView(this).getView();
        
        // Hide sidebar
        rootPane.getChildren().remove(sidebar);
        
        newView.setTranslateX(-1280);
        
        StackPane transitionPane = new StackPane(currentView, newView);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(transitionPane);
        
        javafx.animation.Timeline tl = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(javafx.util.Duration.millis(500),
                new javafx.animation.KeyValue(currentView.translateXProperty(), 1280),
                new javafx.animation.KeyValue(newView.translateXProperty(), 0)
            )
        );
        tl.setOnFinished(e -> {
            currentView.setTranslateX(0);
            setCenterView(newView, false);
        });
        tl.play();
    }

    public void navigateWithSlideUpToPersonalDashboard() {
        if (contentArea.getChildren().isEmpty()) return;
        Node currentView = contentArea.getChildren().get(0);
        Node newView = new PersonalDashboardView(this).getView();
        
        newView.setTranslateY(800);
        
        StackPane transitionPane = new StackPane(currentView, newView);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(transitionPane);
        
        javafx.animation.Timeline tl = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(javafx.util.Duration.millis(500),
                new javafx.animation.KeyValue(currentView.translateYProperty(), -800),
                new javafx.animation.KeyValue(newView.translateYProperty(), 0)
            )
        );
        tl.setOnFinished(e -> {
            currentView.setTranslateY(0);
            setCenterView(newView, true);
        });
        tl.play();
    }

    public void navigateWithSlideDownToHeroDashboard() {
        if (contentArea.getChildren().isEmpty()) return;
        Node currentView = contentArea.getChildren().get(0);
        Node newView = new HeroDashboardView(this).getView();
        
        sidebar.selectDashboard();
        
        newView.setTranslateY(-800);
        
        StackPane transitionPane = new StackPane(currentView, newView);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(transitionPane);
        
        javafx.animation.Timeline tl = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(javafx.util.Duration.millis(500),
                new javafx.animation.KeyValue(currentView.translateYProperty(), 800),
                new javafx.animation.KeyValue(newView.translateYProperty(), 0)
            )
        );
        tl.setOnFinished(e -> {
            currentView.setTranslateY(0);
            setCenterView(newView, true);
        });
        tl.play();
    }

    public void navigateToLoadingView() {
        setCenterView(new LoadingView(this).getView(), false);
    }

    public void navigateToWelcomeView() {
        setCenterView(new WelcomeView(this).getView(), false);
    }

    public void navigateToHeroView() {
        performNavigation(() -> setCenterViewAnimated(new CombinedDashboardView(this).getView(), true));
    }

    public void navigateToDashboard() {
        performNavigation(() -> {
            setCenterViewAnimated(new CombinedDashboardView(this).getView(), true);
            
            // Trigger tour if needed
            javafx.application.Platform.runLater(() -> {
                String studentId = com.example.userprototype.db.SessionManager.getCurrentStudentId();
                if (studentId != null && !com.example.userprototype.db.SessionManager.hasSeenTour(studentId)) {
                    startUserTour();
                }
            });
        });
    }

    public void navigateToSubmitBottles() {
        performNavigation(() -> {
            if (sidebar != null) sidebar.selectTab("Submit Bottles");
            setCenterViewAnimated(new SubmitBottlesView(this).getView(), true);
        });
    }

    public void navigateToRewards() {
        performNavigation(() -> {
            if (sidebar != null) sidebar.selectTab("Rewards");
            setCenterViewAnimated(new AvailableRewardsView(this).getView(), true);
        });
    }

    public void navigateToLeaderboard() {
        performNavigation(() -> setCenterViewAnimated(new LeaderboardView(this).getView(), true));
    }

    public void navigateToReports() {
        performNavigation(() -> setCenterViewAnimated(new ReportsView(this).getView(), true));
    }

    public void navigateToProfile() {
        performNavigation(() -> {
            ProfileView pv = new ProfileView(this);
            currentViewProvider = pv;
            setCenterViewAnimated(pv.getView(), true);
        });
    }

    public void navigateToSettings() {
        performNavigation(() -> {
            SettingsView sv = new SettingsView(this);
            currentViewProvider = sv;
            setCenterViewAnimated(sv.getView(), true);
        });
    }

    public void startUserTour() {
        String studentId = com.example.userprototype.db.SessionManager.getCurrentStudentId();
        if (studentId == null || isTourActive) return;
        isTourActive = true;
        
        java.util.List<com.example.userprototype.components.QuickGuideOverlay.GuideStep> steps = new java.util.ArrayList<>();
        
        // 1. Dashboard Tab
        steps.add(new com.example.userprototype.components.QuickGuideOverlay.GuideStep(
            () -> sidebar.lookup("#nav_dashboard"),
            "Dashboard",
            "Welcome to Sprout! Here you can see a summary of your points, recent activity, and your eco-progress.",
            () -> navigateToDashboard()
        ));
        
        // 2. Submit Bottles Tab
        steps.add(new com.example.userprototype.components.QuickGuideOverlay.GuideStep(
            () -> contentArea.lookup("#submit_btn"),
            "Submit Bottles",
            "Ready to recycle? Once you've entered the number of bottles, click this to submit and wait for admin approval.",
            () -> navigateToSubmitBottles()
        ));
        
        // 3. Rewards Tab
        steps.add(new com.example.userprototype.components.QuickGuideOverlay.GuideStep(
            () -> contentArea.lookup("#vouchers_btn"),
            "Redeem Rewards",
            "Click here to view your claimed vouchers, or scroll down to redeem your points for new awesome rewards!",
            () -> navigateToRewards()
        ));
        
        // 4. Leaderboard Tab
        steps.add(new com.example.userprototype.components.QuickGuideOverlay.GuideStep(
            () -> contentArea.lookup("#leaderboard_filter"),
            "Leaderboard",
            "Compete with other students! You can filter the top recyclers by month, week, or all-time here.",
            () -> navigateToLeaderboard()
        ));
        
        // 5. Reports Tab
        steps.add(new com.example.userprototype.components.QuickGuideOverlay.GuideStep(
            () -> sidebar.lookup("#nav_reports"),
            "Reports",
            "View detailed analytics and your submission history.",
            () -> navigateToReports()
        ));
        
        // 6. Profile Tab
        steps.add(new com.example.userprototype.components.QuickGuideOverlay.GuideStep(
            () -> sidebar.lookup("#nav_profile"),
            "Profile",
            "Keep your personal information up to date here.",
            () -> navigateToProfile()
        ));
        
        // 7. Settings Tab
        steps.add(new com.example.userprototype.components.QuickGuideOverlay.GuideStep(
            () -> sidebar.lookup("#nav_settings"),
            "Settings",
            "Manage your security questions, and app preferences here.",
            () -> navigateToSettings()
        ));
        
        com.example.userprototype.components.QuickGuideOverlay guide = new com.example.userprototype.components.QuickGuideOverlay(steps, (dontShowAgain) -> {
            if (dontShowAgain != null && dontShowAgain) {
                com.example.userprototype.db.SessionManager.markTourSeen(studentId);
            }
            isTourActive = false;
        });
        
        rootPane.getChildren().add(guide);
    }

    private Node currentLogoutModal;

    public void showLogoutModal() {
        LogoutModal modal = new LogoutModal(
            () -> performLogout(),
            () -> closeLogoutModal()
        );
        currentLogoutModal = modal.getView();
        contentArea.getChildren().add(currentLogoutModal);
    }
    
    public void closeLogoutModal() {
        if (currentLogoutModal != null) {
            contentArea.getChildren().remove(currentLogoutModal);
            currentLogoutModal = null;
        }
    }

    public void performLogout() {
        com.example.userprototype.db.SessionManager.clearSession();
        navigateToLoadingView();
    }

    public void showNotificationsPanel() {
        com.example.userprototype.db.DataStore.markNotificationsAsRead(com.example.userprototype.db.SessionManager.getCurrentStudentId());
        
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");
        
        javafx.scene.layout.BorderPane panel = new javafx.scene.layout.BorderPane();
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 16px; -fx-padding: 25; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 20, 0, 0, 5);");
        panel.setMaxSize(450, 550);
        panel.setPrefSize(450, 550);
        
        Label title = new Label("Notifications");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #363636;");
        javafx.scene.layout.BorderPane.setMargin(title, new javafx.geometry.Insets(0, 0, 20, 0));
        panel.setTop(title);
        
        javafx.scene.layout.VBox notifList = new javafx.scene.layout.VBox(15);
        java.util.List<com.example.userprototype.db.DataStore.Notification> notifs = com.example.userprototype.db.DataStore.getNotifications(com.example.userprototype.db.SessionManager.getCurrentStudentId());
        
        if (notifs.isEmpty()) {
            Label empty = new Label("No notifications yet.");
            empty.setStyle("-fx-font-family: 'Poppins'; -fx-text-fill: #999999; -fx-font-size: 14px;");
            notifList.getChildren().add(empty);
            notifList.setAlignment(javafx.geometry.Pos.CENTER);
        } else {
            for (com.example.userprototype.db.DataStore.Notification n : notifs) {
                String lowerMsg = n.message.toLowerCase();
                String borderColor = "#EAEAEA";
                String bgColor = "#FDFDFD";
                
                if (lowerMsg.contains("accepted")) {
                    borderColor = "#9ebf63";
                    bgColor = "#f7faf3";
                } else if (lowerMsg.contains("rejected")) {
                    borderColor = "#B05050";
                    bgColor = "#fdf2f2";
                } else if (lowerMsg.contains("pending")) {
                    borderColor = "#E67E22";
                    bgColor = "#fdf8f4";
                }

                javafx.scene.layout.VBox itemBox = new javafx.scene.layout.VBox(8);
                itemBox.setStyle("-fx-background-color: " + bgColor + "; -fx-padding: 15; -fx-background-radius: 12px; -fx-border-color: " + borderColor + "; -fx-border-radius: 12px; -fx-border-width: 1.5;");
                
                Label msg = new Label(n.message);
                msg.setWrapText(true);
                msg.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #363636;");
                
                String dateStr = n.date;
                try {
                    dateStr = java.time.LocalDateTime.parse(n.date).format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a"));
                } catch (Exception ignored) {}
                
                Label dateLbl = new Label(dateStr);
                dateLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #999999;");
                
                itemBox.getChildren().addAll(msg, dateLbl);
                notifList.getChildren().add(itemBox);
            }
        }
        
        javafx.scene.control.ScrollPane sp = new javafx.scene.control.ScrollPane(notifList);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        // Remove scrollpane borders
        sp.getStylesheets().add(createGlobalCss()); 
        
        panel.setCenter(sp);
        
        StackPane closeBtn = new StackPane();
        closeBtn.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 8px; -fx-padding: 12 15;");
        closeBtn.setCursor(javafx.scene.Cursor.HAND);
        Label closeLbl = new Label("Close");
        closeLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: #363636; -fx-font-size: 14px;");
        closeBtn.getChildren().add(closeLbl);
        
        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle("-fx-background-color: #d0d0d0; -fx-background-radius: 8px; -fx-padding: 12 15;"));
        closeBtn.setOnMouseExited(e -> closeBtn.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 8px; -fx-padding: 12 15;"));
        
        closeBtn.setOnMouseClicked(e -> {
            rootPane.getChildren().remove(overlay);
            if (contentArea.getChildren().size() > 0 && contentArea.getChildren().get(0) instanceof javafx.scene.control.ScrollPane) {
                navigateToDashboard();
            }
        });
        
        javafx.scene.layout.BorderPane.setMargin(closeBtn, new javafx.geometry.Insets(20, 0, 0, 0));
        panel.setBottom(closeBtn);
        
        overlay.getChildren().add(panel);
        rootPane.getChildren().add(overlay);
    }
}
