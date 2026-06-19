package com.example.userprototype.views;

import com.example.userprototype.MainController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.io.InputStream;

public class LeaderboardView {

    private MainController mainController;
    private StackPane view;

    public LeaderboardView(MainController mainController) {
        this.mainController = mainController;
        buildView();
    }

    public Node getView() {
        return view;
    }

    private void buildView() {
        view = new StackPane();
        view.setStyle("-fx-background-color: white; -fx-background-radius: 24px;");
        
        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(40));
        
        // Header
        HBox header = new HBox(20);
        header.setAlignment(Pos.TOP_LEFT);
        
        VBox titleBox = new VBox(-8);
        Label title = new Label("Leaderboard");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 50px; -fx-text-fill: #363636;");
        Label subtitle = new Label("Top recyclers this month.");
        subtitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 18px; -fx-text-fill: #60905c;");
        titleBox.getChildren().addAll(title, subtitle);
        
        HBox headerLeft = new HBox(15);
        headerLeft.setAlignment(Pos.TOP_LEFT);
        headerLeft.getChildren().add(titleBox);
        
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        
        HBox monthBox = new HBox(0);
        monthBox.setAlignment(Pos.CENTER);
        monthBox.setStyle("-fx-background-color: #6a9e59; -fx-background-radius: 8px; -fx-padding: 2 5;");
        monthBox.setMaxHeight(35); // Prevent HBox from stretching it vertically
        
        javafx.scene.control.ComboBox<String> monthCb = new javafx.scene.control.ComboBox<>();
        monthCb.setId("leaderboard_filter");
        monthCb.getItems().addAll("This Month", "This Week", "All Time");
        monthCb.setValue("This Month");
        monthCb.setStyle("-fx-background-color: transparent; -fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 0;");
        monthCb.setMaxHeight(25);
        monthCb.setButtonCell(new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-padding: 2;");
                }
            }
        });
        
        // Update subtitle when changed
        monthCb.setOnAction(e -> subtitle.setText("Top recyclers " + monthCb.getValue().toLowerCase() + "."));
        
        monthBox.getChildren().addAll(monthCb);
        HBox.setMargin(monthBox, new Insets(12, 0, 0, 0)); // Push down precisely to match visual top of 50px font
        header.getChildren().addAll(headerLeft, headerSpacer, monthBox);
        
        // Podium
        HBox podiumBox = new HBox(20);
        podiumBox.setAlignment(Pos.BOTTOM_CENTER);
        
        // Sort students dynamically
        java.util.List<com.example.userprototype.db.DataStore.Student> students = com.example.userprototype.db.DataStore.getStudents();
        students.sort((a, b) -> Integer.compare(com.example.userprototype.db.DataStore.getStudentBottles(b.id), com.example.userprototype.db.DataStore.getStudentBottles(a.id)));
        
        com.example.userprototype.db.DataStore.Student s1 = students.size() > 0 ? students.get(0) : null;
        com.example.userprototype.db.DataStore.Student s2 = students.size() > 1 ? students.get(1) : null;
        com.example.userprototype.db.DataStore.Student s3 = students.size() > 2 ? students.get(2) : null;

        VBox rank2 = s2 != null ? createPodiumCard("2", s2, com.example.userprototype.db.DataStore.getStudentBottles(s2.id), "#f3f4f6", 200, 240, false) : new VBox();
        VBox rank1 = s1 != null ? createPodiumCard("1", s1, com.example.userprototype.db.DataStore.getStudentBottles(s1.id), "#eaf1e8", 220, 270, true) : new VBox();
        VBox rank3 = s3 != null ? createPodiumCard("3", s3, com.example.userprototype.db.DataStore.getStudentBottles(s3.id), "#f3f4f6", 200, 240, false) : new VBox();
        
        podiumBox.getChildren().addAll(rank2, rank1, rank3);
        
        // Your Ranking Banner
        HBox yourRankBanner = new HBox(15);
        yourRankBanner.setStyle("-fx-background-color: #363636; -fx-background-radius: 20px; -fx-padding: 10 20;");
        yourRankBanner.setAlignment(Pos.CENTER_LEFT);
        
        String myId = com.example.userprototype.db.SessionManager.getCurrentStudentId();
        com.example.userprototype.db.DataStore.Student myStudentObj = com.example.userprototype.db.DataStore.getStudent(myId);
        
        Node yAvatar = getAvatar(myStudentObj, 50, false);
        int myRank = -1;
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).id.equals(myId)) {
                myRank = i + 1;
                break;
            }
        }
        
        VBox yInfo = new VBox();
        yInfo.setAlignment(Pos.CENTER_LEFT);
        Label yTitle = new Label("Your Ranking");
        yTitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 20px; -fx-text-fill: white;");
        Label yName = new Label(myStudentObj != null ? myStudentObj.name : "Student");
        yName.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: white;");
        yInfo.getChildren().addAll(yTitle, yName);
        
        StackPane numBadge = new StackPane();
        numBadge.setStyle("-fx-background-color: #60905c; -fx-background-radius: 8px; -fx-padding: 5 15;");
        Label nLbl = new Label(String.valueOf(myRank > 0 ? myRank : "-"));
        nLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: white;");
        numBadge.getChildren().add(nLbl);
        
        Region ySpacer = new Region();
        HBox.setHgrow(ySpacer, Priority.ALWAYS);
        
        VBox yPtsInfo = new VBox();
        yPtsInfo.setAlignment(Pos.CENTER_RIGHT);
        Label yPts = new Label(String.format("%.1f pts", com.example.userprototype.db.DataStore.getStudentPoints(myId)));
        yPts.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 24px; -fx-text-fill: white;");
        Label yBots = new Label(com.example.userprototype.db.DataStore.getStudentBottles(myId) + " Bottles Recycled");
        yBots.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
        yPtsInfo.getChildren().addAll(yPts, yBots);
        
        yourRankBanner.getChildren().addAll(yAvatar, yInfo, numBadge, ySpacer, yPtsInfo);
        
        // Table Container
        VBox tableContainer = new VBox();
        tableContainer.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-radius: 12px; -fx-background-radius: 12px;");
        
        HBox tHeader = new HBox(20);
        tHeader.setStyle("-fx-border-color: transparent transparent #60905c transparent; -fx-border-width: 0 0 2 0; -fx-padding: 15 20; -fx-background-color: transparent;");
        
        Label h1 = new Label("Rank"); h1.setPrefWidth(100);
        Label h2 = new Label("Student Name"); h2.setPrefWidth(300);
        Label h3 = new Label("Bottles Recycled"); h3.setPrefWidth(200);
        Label h4 = new Label("Points"); h4.setPrefWidth(100);
        
        String hStyle = "-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #363636;";
        h1.setStyle(hStyle); h1.setAlignment(Pos.CENTER);
        h2.setStyle(hStyle); h2.setAlignment(Pos.CENTER_LEFT); // Align left to match rows
        h3.setStyle(hStyle); h3.setAlignment(Pos.CENTER);
        h4.setStyle(hStyle); h4.setAlignment(Pos.CENTER);
        
        tHeader.getChildren().addAll(h1, h2, h3, h4);
        tableContainer.getChildren().add(tHeader);
        
        for (int i = 0; i < students.size(); i++) {
            com.example.userprototype.db.DataStore.Student s = students.get(i);
            tableContainer.getChildren().add(createTableRow(String.valueOf(i + 1), s, com.example.userprototype.db.DataStore.getStudentBottles(s.id), com.example.userprototype.db.DataStore.getStudentPoints(s.id)));
        }
        
        ScrollPane sp = new ScrollPane(tableContainer);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        sp.setPadding(new Insets(10, 0, 0, 0));
        VBox.setVgrow(sp, Priority.ALWAYS);
        
        mainLayout.getChildren().addAll(header, podiumBox, yourRankBanner, sp);
        view.getChildren().add(mainLayout);
        
        if (myRank == 1) {
            javafx.application.Platform.runLater(() -> {
                com.example.userprototype.components.NotificationToast.show(view, com.example.userprototype.components.NotificationToast.Type.BOTTOM_RIGHT, "Leaderboard Update", "Congratulations on being the top recycler!", null);
            });
        }
    }
    
    private VBox createPodiumCard(String rank, com.example.userprototype.db.DataStore.Student student, int bottles, String bgColor, double width, double height, boolean isFirst) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color: " + bgColor + "; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);");
        card.setPadding(new Insets(15, 15, 25, 15));
        card.setPrefSize(width, height);
        card.setMaxSize(width, height);
        card.setAlignment(Pos.TOP_CENTER);
        
        Label rLbl = new Label(rank);
        rLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 32px; -fx-text-fill: " + (isFirst ? "#60905c" : "#363636") + ";");
        HBox rBox = new HBox(rLbl);
        rBox.setAlignment(Pos.TOP_LEFT);
        
        Node ava = getAvatar(student, isFirst ? 90 : 80, true);
        VBox.setMargin(ava, new Insets(-10, 0, 10, 0));
        
        Label nLbl = new Label(student != null ? student.name : "Student");
        nLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #363636;");
        
        Label bValLbl = new Label(String.valueOf(bottles));
        bValLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 20px; -fx-text-fill: #60905c;");
        
        Label bTxtLbl = new Label("Bottles Recycled");
        bTxtLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #808080;");
        
        card.getChildren().addAll(rBox, ava, nLbl, bValLbl, bTxtLbl);
        return card;
    }
    
    private HBox createTableRow(String rank, com.example.userprototype.db.DataStore.Student student, int bottles, double points) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-border-color: transparent transparent #EAEAEA transparent; -fx-border-width: 0 0 1 0; -fx-padding: 12 20;");
        
        Label rLbl = new Label(rank);
        rLbl.setPrefWidth(100);
        rLbl.setAlignment(Pos.CENTER);
        rLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #363636;");
        
        HBox nBox = new HBox(15);
        nBox.setPrefWidth(300);
        nBox.setAlignment(Pos.CENTER_LEFT);
        Node ava = getAvatar(student, 35, false);
        Label nLbl = new Label(student != null ? student.name : "Student");
        nLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: #363636;");
        nBox.getChildren().addAll(ava, nLbl);
        
        Label bLbl = new Label(String.valueOf(bottles));
        bLbl.setPrefWidth(200);
        bLbl.setAlignment(Pos.CENTER);
        bLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: #363636;");
        
        Label pLbl = new Label(String.format("%.1f pts", points));
        pLbl.setPrefWidth(100);
        pLbl.setAlignment(Pos.CENTER);
        pLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: #363636;");
        
        row.getChildren().addAll(rLbl, nBox, bLbl, pLbl);
        return row;
    }
    
    private Node getAvatar(com.example.userprototype.db.DataStore.Student student, double size, boolean isCircle) {
        if (student != null && student.profilePicture != null && !student.profilePicture.isEmpty()) {
            try {
                byte[] decodedBytes = java.util.Base64.getDecoder().decode(student.profilePicture);
                Image img = new Image(new java.io.ByteArrayInputStream(decodedBytes));
                ImageView iv = new ImageView(img);
                iv.setFitWidth(size);
                iv.setFitHeight(size);
                iv.setPreserveRatio(false);
                if (isCircle) {
                    javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(size/2, size/2, size/2);
                    iv.setClip(clip);
                } else {
                    javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(size, size);
                    clip.setArcWidth(size * 0.25);
                    clip.setArcHeight(size * 0.25);
                    iv.setClip(clip);
                }
                return iv;
            } catch (Exception ex) {
                return getIcon("students.png", size, isCircle);
            }
        }
        return getIcon("students.png", size, isCircle);
    }

    private Node getIcon(String n, double s, boolean isCircle) {
        try {
            InputStream stream = getClass().getResourceAsStream("/com/example/userprototype/icons/" + n);
            if (stream == null) throw new IllegalArgumentException();
            Image img = new Image(stream);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(s);
            iv.setFitHeight(s);
            iv.setPreserveRatio(false);
            if (isCircle) {
                javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(s/2, s/2, s/2);
                iv.setClip(clip);
            } else {
                javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(s, s);
                clip.setArcWidth(s * 0.25);
                clip.setArcHeight(s * 0.25);
                iv.setClip(clip);
            }
            return iv;
        } catch (Exception e) {
            StackPane placeholder = new StackPane();
            placeholder.setStyle("-fx-background-color: #cccccc; " + (isCircle ? "-fx-background-radius: 50%;" : "-fx-background-radius: " + (s * 0.125) + "px;"));
            placeholder.setPrefSize(s, s);
            placeholder.setMaxSize(s, s);
            placeholder.setMinSize(s, s);
            return placeholder;
        }
    }
}
