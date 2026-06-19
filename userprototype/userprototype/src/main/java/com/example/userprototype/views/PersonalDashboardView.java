package com.example.userprototype.views;

import com.example.userprototype.MainController;
import com.example.userprototype.db.DataStore;
import com.example.userprototype.db.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.io.InputStream;

public class PersonalDashboardView {

    private MainController mainController;
    private StackPane view;
    private Runnable onChevronClick;

    public PersonalDashboardView(MainController mainController) {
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
        
        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 60, 30, 60));

        // Greeting
        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        
        DataStore.Student currentStudent = DataStore.getStudent(SessionManager.getCurrentStudentId());
        String firstName = (currentStudent != null && currentStudent.name != null) ? currentStudent.name.split(" ")[0] : "User";

        Label helloLbl = new Label("Hello, ");
        helloLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 50px; -fx-text-fill: #363636;");
        Label nameLbl = new Label(firstName + "!");
        nameLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: 900; -fx-font-size: 50px; -fx-text-fill: #363636;");
        
        HBox textRow = new HBox(helloLbl, nameLbl);
        textRow.setAlignment(Pos.CENTER_LEFT);
        textRow.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 10, 0, 0, 4);");
        
        Node leafIcon = getIcon("leaflogo.png", 70);
        leafIcon.setScaleX(1.5);
        leafIcon.setScaleY(1.5);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane notifBell = new StackPane();
        notifBell.setCursor(Cursor.HAND);
        Node bellIcon = getIcon("Notification_Icon.png", 40);
        notifBell.getChildren().add(bellIcon);

        int unreadCount = DataStore.getUnreadNotificationsCount(SessionManager.getCurrentStudentId());
        if (unreadCount > 0) {
            Label badge = new Label(String.valueOf(unreadCount));
            badge.setStyle("-fx-background-color: red; -fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 10px; -fx-padding: 2 6;");
            StackPane.setAlignment(badge, Pos.TOP_RIGHT);
            StackPane.setMargin(badge, new Insets(-5, -5, 0, 0));
            notifBell.getChildren().add(badge);
        }

        notifBell.setOnMouseClicked(e -> {
            if (mainController != null) {
                mainController.showNotificationsPanel();
                // Optionally update badge locally immediately
                if (notifBell.getChildren().size() > 1) {
                    notifBell.getChildren().remove(1);
                }
            }
        });

        topRow.getChildren().addAll(textRow, leafIcon, spacer, notifBell);
        
        Label subLbl = new Label("Welcome to your dashboard");
        subLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-style: italic; -fx-font-size: 18px; -fx-text-fill: gray;");

        VBox greetingBox = new VBox(-10, topRow, subLbl);

        // Middle Row: Points Box & Exchange Button
        HBox midRow = new HBox(40);
        midRow.setAlignment(Pos.CENTER_LEFT);
        
        VBox pointsContainer = new VBox(5);
        pointsContainer.setStyle("-fx-background-color: #363636; -fx-background-radius: 8px;");
        pointsContainer.setPadding(new Insets(10, 10, 10, 10));
        HBox.setHgrow(pointsContainer, Priority.ALWAYS); // Expand to fill width!
        
        Label ptsTitle = new Label("AVAILABLE POINTS BALANCE:");
        ptsTitle.setStyle("-fx-font-family: 'Poppins'; -fx-text-fill: white; -fx-font-size: 14px; -fx-letter-spacing: 2px;");
        
        double currentPoints = DataStore.getStudentPoints(SessionManager.getCurrentStudentId());
        
        StackPane ptsWhiteBox = new StackPane();
        ptsWhiteBox.setStyle("-fx-background-color: white; -fx-background-radius: 8px;");
        ptsWhiteBox.setPadding(new Insets(5, 10, 5, 10)); // Sleeker padding
        ptsWhiteBox.setMaxWidth(Double.MAX_VALUE); 
        ptsWhiteBox.setAlignment(Pos.CENTER);
        
        Label ptsValue = new Label(String.format("%.1f", currentPoints));
        ptsValue.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: 900; -fx-font-size: 110px; -fx-text-fill: #60905c;");
        ptsWhiteBox.getChildren().add(ptsValue);
        
        pointsContainer.getChildren().addAll(ptsTitle, ptsWhiteBox);
        
        // Removed spacerMid completely so the container grows right up to the exchange area minus HBox spacing

        // Exchange Button Area
        VBox exchangeArea = new VBox(0);
        exchangeArea.setAlignment(Pos.CENTER);
        
        Node threeBottles = getIcon("three_bottles.png", 170);
        
        StackPane exchangeBtn = new StackPane();
        exchangeBtn.setStyle("-fx-background-color: #91c354; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        exchangeBtn.setMinSize(250, 70); // BIG AND SAME SIZE AS SUBMIT
        exchangeBtn.setMaxSize(250, 70); // Force size
        exchangeBtn.setCursor(Cursor.HAND);
        Label exLbl = new Label("EXCHANGE");
        exLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 26px; -fx-text-fill: white;");
        exchangeBtn.getChildren().add(exLbl);
        exchangeBtn.setOnMouseEntered(e -> exchangeBtn.setStyle("-fx-background-color: #9cd64f; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 30, 0, 0, 0);"));
        exchangeBtn.setOnMouseExited(e -> exchangeBtn.setStyle("-fx-background-color: #91c354; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);"));
        exchangeBtn.setOnMouseClicked(e -> mainController.navigateToRewards());
        
        exchangeArea.getChildren().addAll(threeBottles, exchangeBtn);
        
        midRow.getChildren().addAll(pointsContainer, exchangeArea);

        // Stat Cards
        HBox statsRow = new HBox(15);
        statsRow.setAlignment(Pos.CENTER_LEFT);
        
        int totalBottles = DataStore.getStudentBottles(SessionManager.getCurrentStudentId());
        double totalPointsEarned = DataStore.getTransactions(SessionManager.getCurrentStudentId()).stream()
                .filter(t -> t.points > 0 && "ACCEPTED".equals(t.status))
                .mapToDouble(t -> t.points)
                .sum();
                
        java.util.List<DataStore.Student> students = DataStore.getStudents();
        students.sort((s1, s2) -> Double.compare(DataStore.getStudentPoints(s2.id), DataStore.getStudentPoints(s1.id)));
        int currentRank = 1;
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).id.equals(SessionManager.getCurrentStudentId())) {
                currentRank = i + 1;
                break;
            }
        }
        
        int bottlesToday = DataStore.getTransactions(SessionManager.getCurrentStudentId()).stream()
                .filter(t -> t.bottles > 0 && java.time.LocalDateTime.parse(t.date).toLocalDate().equals(java.time.LocalDate.now()))
                .mapToInt(t -> t.bottles)
                .sum();
                
        double pointsThisMonth = DataStore.getTransactions(SessionManager.getCurrentStudentId()).stream()
                .filter(t -> t.points > 0 && java.time.LocalDateTime.parse(t.date).getMonth() == java.time.LocalDate.now().getMonth() && java.time.LocalDateTime.parse(t.date).getYear() == java.time.LocalDate.now().getYear())
                .mapToDouble(t -> t.points)
                .sum();
                
        long redeemedCount = DataStore.getTransactions(SessionManager.getCurrentStudentId()).stream()
                .filter(t -> t.activityName.startsWith("Redeemed"))
                .count();
                
        long redeemedThisMonth = DataStore.getTransactions(SessionManager.getCurrentStudentId()).stream()
                .filter(t -> t.activityName.startsWith("Redeemed") && java.time.LocalDateTime.parse(t.date).getMonth() == java.time.LocalDate.now().getMonth() && java.time.LocalDateTime.parse(t.date).getYear() == java.time.LocalDate.now().getYear())
                .count();

        statsRow.getChildren().addAll(
                createStatCard("bottle.png", String.valueOf(totalBottles), "Total Bottles Submitted", "+" + bottlesToday + " from today", bottlesToday > 0),
                createStatCard("rewards.png", String.format("%.1f", totalPointsEarned), "Total Reward Earned", "+" + String.format("%.1f", pointsThisMonth) + " this month", pointsThisMonth > 0),
                createStatCard("ranking.png", String.valueOf(currentRank), "Current Rank", "Top " + (currentRank * 100 / Math.max(1, students.size())) + "%", currentRank == 1),
                createStatCard("gift.png", String.valueOf(redeemedCount), "Redeemed Rewards", redeemedThisMonth + " this month", redeemedThisMonth > 0)
        );

        // Submit Button
        StackPane submitBtn = new StackPane();
        submitBtn.setStyle("-fx-background-color: #91c354; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        submitBtn.setMinSize(250, 70); // BIG AND SAME SIZE AS EXCHANGE
        submitBtn.setMaxSize(250, 70); // Force size
        submitBtn.setCursor(Cursor.HAND);
        Label subBtnLbl = new Label("SUBMIT");
    subBtnLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 26px; -fx-text-fill: white; ");
        submitBtn.getChildren().add(subBtnLbl);
        submitBtn.setOnMouseEntered(e -> submitBtn.setStyle("-fx-background-color: #9cd64f; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 30, 0, 0, 0);"));
        submitBtn.setOnMouseExited(e -> submitBtn.setStyle("-fx-background-color: #91c354; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);"));
        submitBtn.setOnMouseClicked(e -> mainController.navigateToSubmitBottles());
        
        VBox submitContainer = new VBox(submitBtn);
        submitContainer.setAlignment(Pos.CENTER);

        content.getChildren().addAll(greetingBox, midRow, statsRow, submitContainer);
        
        // Scroll Up Button
        Node chevronUp = getIcon("chevron_down.png", 45);
        if (chevronUp != null) chevronUp.setRotate(180);
        
        Node btnNode = chevronUp != null ? chevronUp : new Label("^");
        btnNode.setCursor(Cursor.HAND);
        
        btnNode.setOnMouseEntered(e -> {
            btnNode.setScaleX(1.1);
            btnNode.setScaleY(1.1);
        });
        btnNode.setOnMouseExited(e -> {
            btnNode.setScaleX(1.0);
            btnNode.setScaleY(1.0);
        });
        
        btnNode.setOnMouseClicked(e -> {
            if (onChevronClick != null) onChevronClick.run();
        });
        
        view.getChildren().addAll(content, btnNode);
        StackPane.setAlignment(btnNode, Pos.TOP_CENTER);
        StackPane.setMargin(btnNode, new Insets(15, 0, 0, 0));
    }

    private VBox createStatCard(String iconName, String value, String title, String subLabel, boolean trendUp) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color: #f4f4f4; -fx-background-radius: 20px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 15, 0, 0, 5);");
        card.setPadding(new Insets(15));
        card.setPrefWidth(240);
        card.setPrefHeight(180);
        card.setAlignment(Pos.TOP_CENTER);
        HBox.setHgrow(card, Priority.ALWAYS);
        
        HBox topRow = new HBox();
        StackPane iconBg = new StackPane();
        iconBg.setStyle("-fx-background-color: #363636; -fx-background-radius: 50%; -fx-min-width: 60px; -fx-min-height: 60px;");
        Node icon = getIcon(iconName, 40);
        if(icon instanceof ImageView) {
            javafx.scene.effect.ColorAdjust whiteEffect = new javafx.scene.effect.ColorAdjust();
            whiteEffect.setBrightness(1.0); // 100% brightness guarantees pure white!
            icon.setEffect(whiteEffect);
        }
        iconBg.getChildren().add(icon);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Node trendIcon = getIcon(trendUp ? "trend_up.png" : "trend_down.png", 28);
        topRow.getChildren().addAll(iconBg, spacer, trendIcon);
        
        Label valLbl = new Label(value);
        valLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: 900; -fx-font-size: 55px; -fx-text-fill: #363636;");
        
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-style: italic; -fx-font-size: 15px; -fx-text-fill: #363636;");
        titleLbl.setWrapText(true);
        titleLbl.setAlignment(Pos.CENTER);
        titleLbl.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        
        Label subLbl = new Label(subLabel);
        subLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-style: italic; -fx-font-size: 12px; -fx-text-fill: gray;");
        
        card.getChildren().addAll(topRow, valLbl, titleLbl, subLbl);
        return card;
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
            placeholder.setStyle("-fx-background-color: transparent;");
            return placeholder;
        }
    }
}