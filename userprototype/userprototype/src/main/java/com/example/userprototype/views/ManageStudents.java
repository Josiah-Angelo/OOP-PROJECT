package com.example.userprototype.views;

import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ManageStudents extends Application {

    // â”€â”€ Palette â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    private static final String BG         = "#EAEAEA";
    private static final String SIDEBAR    = "#363636";
    private static final String CARD_BG    = "#EFEFED";
    private static final String GREEN      = "#60915c";
    private static final String GREEN_LT   = "#70A26C";
    private static final String DARK       = "#363636";
    private static final String GRAY       = "#777777";
    private static final String WHITE      = "#FFFFFF";
    private static final String ROW_LINE   = "#E8E8E8";
    private static final String SIDEBAR_SELECTED_BG = "#FFFFFF";

    private Stage primaryStage;
    private ScrollPane tableWrap;
    private String searchQuery = "";
    private String statusFilter = "All";


    public ManageStudents() {}
    public ManageStudents(Stage stage) { this.primaryStage = stage; }

    @Override
    public void start(Stage stage) { this.primaryStage = stage; show(); }

    public void show() {
        HBox root = new HBox(0);
        root.setStyle("-fx-background-color:" + BG + ";");
        root.setPadding(new Insets(14, 14, 14, 3));

        com.example.userprototype.components.AdminSidebar sidebar = new com.example.userprototype.components.AdminSidebar(primaryStage, "personNavItem");
        StackPane mainContainer = buildMainContainer();

        root.getChildren().addAll(sidebar, mainContainer);

        primaryStage.setTitle("Sprout - Manage Students");
        com.example.userprototype.components.SceneTransitionHelper.applySmoothTransition(primaryStage, root);
    }

    private ImageView getIconImageView(String imageName, double size) {
        try {
            String path = getClass().getResource("/com/example/userprototype/icons/" + imageName).toExternalForm();
            Image img = new Image(path);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(size);
            iv.setFitHeight(size);
            iv.setPreserveRatio(true);
            iv.setSmooth(true);
            return iv;
        } catch (Exception e) {
            return new ImageView();
        }
    }

    private StackPane buildMainContainer() {
        StackPane canvas = new StackPane();
        canvas.setPadding(new Insets(14, 14, 14, 14));
        canvas.setStyle("-fx-background-color: transparent;");

        VBox mainFrame = buildMainContent();
        HBox.setHgrow(canvas, Priority.ALWAYS);
        canvas.getChildren().add(mainFrame);
        return canvas;
    }

    private VBox buildMainContent() {
        VBox main = new VBox(0);
        main.setPadding(new Insets(36, 46, 36, 46));
        main.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 24; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");
        
        HBox headerRow = new HBox(0);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBlock = new VBox(4);
        Label title = new Label("Manage Students");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        Label sub = new Label("View and manage all registered students");
        sub.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-text-fill: " + GRAY + ";");
        titleBlock.getChildren().addAll(title, sub);

        headerRow.getChildren().add(titleBlock);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        headerRow.getChildren().addAll(spacer, com.example.userprototype.components.ClockWidget.create());
        main.getChildren().add(headerRow);

        Region g1 = new Region(); g1.setPrefHeight(24);
        main.getChildren().add(g1);

        main.getChildren().add(buildSearchAndFilterRow());

        Region g2 = new Region(); g2.setPrefHeight(20);
        main.getChildren().add(g2);

        tableWrap = new ScrollPane();
        tableWrap.setContent(buildTable());
        tableWrap.setFitToWidth(true);
        tableWrap.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-vbar-policy: as-needed;");
        VBox.setVgrow(tableWrap, Priority.ALWAYS);

        main.getChildren().add(tableWrap);
        return main;
    }

    private HBox buildSearchAndFilterRow() {
        HBox rowContainer = new HBox(70);
        rowContainer.setAlignment(Pos.CENTER_LEFT);

        HBox searchBar = new HBox(12);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(0, 24, 0, 24));
        searchBar.setPrefHeight(46);
        searchBar.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 23; -fx-border-color: #E2E2E6; -fx-border-radius: 23; -fx-border-width: 1; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.02), 6, 0, 0, 2);");
        HBox.setHgrow(searchBar, Priority.ALWAYS);

        ImageView searchIcon = getIconImageView("search.png", 22); // Increased
        searchBar.getChildren().add(searchIcon);

        TextField field = new TextField();
        field.setPromptText("Search by name or student ID");
        field.setStyle("-fx-background-color: transparent; -fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: " + DARK + "; -fx-prompt-text-fill: " + GRAY + "; -fx-padding: 0;");
        HBox.setHgrow(field, Priority.ALWAYS);
        searchBar.getChildren().add(field);

        field.textProperty().addListener((obs, oldV, newV) -> {
            searchQuery = newV.trim().toLowerCase();
            refreshTable();
        });

        Button filterBtn = new Button("Filter");
        filterBtn.setCursor(Cursor.HAND);
        filterBtn.setPrefHeight(46);
        filterBtn.setPadding(new Insets(0, 24, 0, 20));

        ImageView filterIcon = getIconImageView("filter.png", 22); // Increased
        filterBtn.setGraphic(filterIcon);
        filterBtn.setGraphicTextGap(10);

        String btnNormal = "-fx-background-color: #FFFFFF; -fx-background-radius: 23; -fx-border-color: #E2E2E6; -fx-border-radius: 23; -fx-border-width: 1; -fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + DARK + "; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.02), 6, 0, 0, 2);";
        String btnHover  = "-fx-background-color: #F4F4F6; -fx-background-radius: 23; -fx-border-color: #D2D2D6; -fx-border-radius: 23; -fx-border-width: 1; -fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";";
        filterBtn.setStyle(btnNormal);

        filterBtn.setOnMouseEntered(e -> filterBtn.setStyle(btnHover));
        filterBtn.setOnMouseExited(e -> filterBtn.setStyle(btnNormal));

        ContextMenu filterMenu = new ContextMenu();
        
        Menu statusMenu = new Menu("Status Filter");
        MenuItem allStatus = new MenuItem("All");
        allStatus.setOnAction(e -> { statusFilter = "All"; refreshTable(); });
        MenuItem activeStatus = new MenuItem("Active (Logged In)");
        activeStatus.setOnAction(e -> { statusFilter = "Active"; refreshTable(); });
        MenuItem inactiveStatus = new MenuItem("Inactive");
        inactiveStatus.setOnAction(e -> { statusFilter = "Inactive"; refreshTable(); });
        MenuItem deletedStatus = new MenuItem("Deleted");
        deletedStatus.setOnAction(e -> { statusFilter = "Deleted"; refreshTable(); });
        statusMenu.getItems().addAll(allStatus, activeStatus, inactiveStatus, deletedStatus);
        
        filterMenu.getItems().addAll(statusMenu);
        
        filterBtn.setOnMouseClicked(e -> {
            filterMenu.show(filterBtn, javafx.geometry.Side.BOTTOM, 0, 0);
        });

        Button archivedBtn = new Button("View Archived");
        archivedBtn.setCursor(Cursor.HAND);
        archivedBtn.setPrefHeight(46);
        archivedBtn.setPadding(new Insets(0, 24, 0, 20));
        archivedBtn.setStyle(btnNormal);
        archivedBtn.setOnMouseEntered(e -> archivedBtn.setStyle(btnHover));
        archivedBtn.setOnMouseExited(e -> archivedBtn.setStyle(btnNormal));
        archivedBtn.setOnAction(e -> new com.example.userprototype.components.ArchivedStudentsPopup(() -> { refreshTable(); }).show(primaryStage));

        rowContainer.getChildren().addAll(searchBar, archivedBtn, filterBtn);
        return rowContainer;
    }

    private void refreshTable() {
        if (tableWrap != null) {
            tableWrap.setContent(buildTable());
        }
    }

    private VBox buildTable() {
        VBox table = new VBox(0);
        table.setStyle("-fx-background-color: " + WHITE + "; -fx-background-radius: 24; -fx-border-color: #E5E5E8; -fx-border-radius: 24; -fx-border-width: 1;");

        HBox header = new HBox(0);
        header.setPadding(new Insets(16, 20, 16, 20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #FAF9F9; -fx-background-radius: 24 24 0 0; -fx-border-color: transparent transparent " + ROW_LINE + " transparent; -fx-border-width: 0 0 1 0;");

        // Use tableWrap viewport width to prevent recursive table width expansion
        javafx.beans.binding.DoubleExpression innerWidth = tableWrap.widthProperty().subtract(45);

        header.getChildren().add(colHeader("Student",           innerWidth.multiply(0.264)));
        header.getChildren().add(colHeader("Course",            innerWidth.multiply(0.143)));
        header.getChildren().add(colHeader("Bottles Recycled",  innerWidth.multiply(0.165)));
        header.getChildren().add(colHeader("Points",             innerWidth.multiply(0.143)));
        header.getChildren().add(colHeader("Status",            innerWidth.multiply(0.110)));
        header.getChildren().add(colHeader("Actions",           innerWidth.multiply(0.175)));

        table.getChildren().add(header);

        java.util.List<com.example.userprototype.db.DataStore.Student> allStudents = com.example.userprototype.db.DataStore.getAllStudentsIncludingDeleted();
        java.util.List<com.example.userprototype.db.DataStore.Student> filteredStudents = new java.util.ArrayList<>();
        
        for (com.example.userprototype.db.DataStore.Student s : allStudents) {
            String courseStr = s.course != null ? s.course.toLowerCase() : "n/a";
            boolean matchesSearch = searchQuery.isEmpty() ||
                                  s.name.toLowerCase().contains(searchQuery) ||
                                  s.id.toLowerCase().contains(searchQuery) ||
                                  courseStr.contains(searchQuery);
                                  
            if (!matchesSearch) continue;
            
            if ("Deleted".equals(statusFilter) && !s.isDeleted) continue;
            if (!"Deleted".equals(statusFilter) && s.isDeleted) continue;
            
            if ("Active".equals(statusFilter) && !s.isLoggedIn) continue;
            if ("Inactive".equals(statusFilter) && s.isLoggedIn) continue;
            
            filteredStudents.add(s);
        }

        for (int i = 0; i < filteredStudents.size(); i++) {
            com.example.userprototype.db.DataStore.Student s = filteredStudents.get(i);
            boolean last = (i == filteredStudents.size() - 1);
            
            String name = s.name;
            String id = s.id;
            String course = s.course != null ? s.course : "N/A";
            String bottles = String.valueOf(com.example.userprototype.db.DataStore.getStudentBottles(id));
            String points = String.format("%.1f pts", com.example.userprototype.db.DataStore.getStudentPoints(id));
            String status = s.isDeleted ? "Deleted" : (s.isLoggedIn ? "Active" : "Inactive");
            
            table.getChildren().add(dataRow(s, bottles, points, status, last, innerWidth));
        }

        return table;
    }

    private Label colHeader(String text, javafx.beans.binding.DoubleExpression widthProp) {
        Label l = new Label(text);
        l.prefWidthProperty().bind(widthProp);
        l.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13.6px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        return l;
    }

    private HBox dataRow(com.example.userprototype.db.DataStore.Student s, String bottles, String points, String status, boolean last, javafx.beans.binding.DoubleExpression tableWidth) {
        String name = s.name;
        String id = s.id;
        String course = s.course != null ? s.course : "N/A";
        String email = s.email;

        HBox row = new HBox(0);
        row.setPadding(new Insets(12, 20, 12, 20));
        row.setAlignment(Pos.CENTER_LEFT);

        String borderStyle = last
                ? "-fx-background-color: transparent;"
                : "-fx-background-color: transparent; -fx-border-color: transparent transparent " + ROW_LINE + " transparent; -fx-border-width: 0 0 1 0;";
        row.setStyle(borderStyle);

        row.setOnMouseEntered(e -> row.setStyle("-fx-background-color: #F8F9FA;" + (last ? "" : "-fx-border-color: transparent transparent " + ROW_LINE + " transparent; -fx-border-width: 0 0 1 0;")));
        row.setOnMouseExited(e -> row.setStyle(borderStyle));

        HBox studentCol = new HBox(12);
        studentCol.prefWidthProperty().bind(tableWidth.multiply(0.264));
        studentCol.setAlignment(Pos.CENTER_LEFT);

        StackPane avatar = new StackPane();
        avatar.setPrefSize(44, 44); // Increased
        avatar.setMaxSize(44, 44);
        avatar.setMinSize(44, 44);

        if (s.profilePicture != null && !s.profilePicture.isEmpty()) {
            try {
                byte[] decodedBytes = java.util.Base64.getDecoder().decode(s.profilePicture);
                Image img = new Image(new java.io.ByteArrayInputStream(decodedBytes));
                Region imgRegion = new Region();
                imgRegion.setPrefSize(44, 44);
                javafx.scene.layout.BackgroundImage bgImg = new javafx.scene.layout.BackgroundImage(
                    img,
                    javafx.scene.layout.BackgroundRepeat.NO_REPEAT,
                    javafx.scene.layout.BackgroundRepeat.NO_REPEAT,
                    javafx.scene.layout.BackgroundPosition.CENTER,
                    new javafx.scene.layout.BackgroundSize(44, 44, false, false, false, true)
                );
                imgRegion.setBackground(new javafx.scene.layout.Background(bgImg));
                Circle clip = new Circle(22, 22, 22);
                imgRegion.setClip(clip);
                avatar.getChildren().add(imgRegion);
            } catch (Exception ex) {
                Circle circle = new Circle(22, Color.web("#F0F0F3"));
                ImageView personIcon = getIconImageView("students_dark.png", 24);
                avatar.getChildren().addAll(circle, personIcon);
            }
        } else {
            Circle circle = new Circle(22, Color.web("#F0F0F3"));
            ImageView personIcon = getIconImageView("students_dark.png", 24);
            avatar.getChildren().addAll(circle, personIcon);
        }

        VBox nameBlock = new VBox(2);
        Label nameLbl = new Label(name);
        nameLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        Label idLbl = new Label(id);
        idLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: " + GRAY + ";");
        nameBlock.getChildren().addAll(nameLbl, idLbl);
        studentCol.getChildren().addAll(avatar, nameBlock);

        Label courseLbl = rowCell(course, tableWidth.multiply(0.143));
        courseLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: " + GRAY + ";");

        Label bottlesLbl = rowCell(bottles, tableWidth.multiply(0.165));
        bottlesLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        Label pointsLbl  = rowCell(points, tableWidth.multiply(0.143));
        pointsLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + GREEN + ";");

        HBox statusContainer = new HBox(0);
        statusContainer.prefWidthProperty().bind(tableWidth.multiply(0.110));
        statusContainer.setAlignment(Pos.CENTER_LEFT);

        Label statusBadge = new Label(status);
        statusBadge.setPadding(new Insets(4, 12, 4, 12));
        boolean isActive = "Active".equals(status);
        boolean isDeleted = "Deleted".equals(status);
        statusBadge.setStyle(
            (isActive
                ? "-fx-background-color: #9ebf63;"
                : (isDeleted ? "-fx-background-color: #B05050;" : "-fx-background-color: #AAAAAA;"))
            + " -fx-background-radius: 12; -fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        statusContainer.getChildren().add(statusBadge);

        HBox actions = new HBox(12);
        actions.prefWidthProperty().bind(tableWidth.multiply(0.175));
        actions.setAlignment(Pos.CENTER_LEFT);

        boolean hasPending = com.example.userprototype.db.DataStore.getTransactions(id).stream().anyMatch(t -> "PENDING".equalsIgnoreCase(t.status));

        StackPane verifyBtn = new StackPane();
        verifyBtn.setPrefSize(44, 44);
        verifyBtn.setMaxSize(44, 44);
        verifyBtn.setMinSize(44, 44);
        verifyBtn.setCursor(Cursor.HAND);
        Circle verifyCircle = new Circle(8, hasPending ? Color.web("#B05050") : Color.web("#DCDCDA"));
        verifyBtn.getChildren().add(verifyCircle);
        verifyBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 8;");
        verifyBtn.setOnMouseEntered(e -> verifyBtn.setStyle("-fx-background-color: #ECECEC; -fx-background-radius: 8;"));
        verifyBtn.setOnMouseExited(e -> verifyBtn.setStyle("-fx-background-color: transparent; -fx-background-radius: 8;"));

        Button archiveBtn = smallActionBtn("reports_dark.png", "#f0ad4e", 24);
        Button editBtn = smallActionBtn("edit.png", GREEN, 24);
        Button voucherBtn = smallActionBtn("solid_gift.png", "#f0ad4e", 24);
        Button delBtn  = smallActionBtn("delete.png", "#B05050", 24);
        
        Button reactivateBtn = new Button("Reactivate");
        reactivateBtn.setStyle("-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 6 12;");
        reactivateBtn.setCursor(Cursor.HAND);

        verifyBtn.setOnMouseClicked(e -> new com.example.userprototype.components.VerifyTransactionsPopup(id).show(primaryStage));
        editBtn.setOnAction(e -> new com.example.userprototype.components.EditStudentPopup(id, name, course, email).show(primaryStage));
        voucherBtn.setOnAction(e -> new com.example.userprototype.components.VoucherListPopup(id, true).show(primaryStage));
        
        archiveBtn.setOnAction(e -> {
            com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(
                com.example.userprototype.components.CustomAlert.Type.CONFIRMATION,
                "Archive Student Account",
                "Are you sure you want to archive " + name + " (" + id + ")? You can reactivate it later from Archived Accounts."
            );
            if (alert.showAndWait()) {
                com.example.userprototype.db.DataStore.deleteStudent(id); // Soft delete (archive)
                new ManageStudents(primaryStage).show();
            }
        });
        
        delBtn.setOnAction(e -> {
            com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(
                com.example.userprototype.components.CustomAlert.Type.CONFIRMATION,
                "Delete Student Account",
                "Are you sure you want to permanently delete " + name + " (" + id + ")? This action cannot be undone."
            );
            
            if (alert.showAndWait()) {
                com.example.userprototype.db.DataStore.hardDeleteStudent(id);
                new ManageStudents(primaryStage).show();
            }
        });
        reactivateBtn.setOnAction(e -> {
            com.example.userprototype.components.CustomAlert alert = new com.example.userprototype.components.CustomAlert(
                com.example.userprototype.components.CustomAlert.Type.CONFIRMATION,
                "Reactivate Student Account",
                "Are you sure you want to reactivate " + name + " (" + id + ")?"
            );
            
            if (alert.showAndWait()) {
                com.example.userprototype.db.DataStore.reactivateStudent(id);
                new ManageStudents(primaryStage).show();
            }
        });
        
        if ("Deleted".equals(status)) {
            actions.getChildren().addAll(reactivateBtn, delBtn);
        } else {
            actions.getChildren().addAll(verifyBtn, archiveBtn, editBtn, voucherBtn, delBtn);
        }

        row.getChildren().addAll(studentCol, courseLbl, bottlesLbl, pointsLbl, statusContainer, actions);
        return row;
    }

    private Label rowCell(String text, javafx.beans.binding.DoubleExpression widthProp) {
        Label l = new Label(text);
        l.prefWidthProperty().bind(widthProp);
        l.setAlignment(Pos.CENTER_LEFT);
        return l;
    }

    private Button smallActionBtn(String assetFile, String color, double iconSize) {
        Button b = new Button();
        b.setCursor(Cursor.HAND);

        b.setPrefSize(44, 44); // Increased
        b.setMaxSize(44, 44);
        b.setMinSize(44, 44);

        ImageView iv = getIconImageView(assetFile, iconSize);
        b.setGraphic(iv);

        String normal = "-fx-background-color: transparent; -fx-text-fill: " + color + "; -fx-border-color: transparent; -fx-background-radius: 8;";
        String hover  = "-fx-background-color: #ECECEC; -fx-text-fill: " + color + "; -fx-border-color: transparent; -fx-background-radius: 8;";
        b.setStyle(normal);

        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(normal));
        return b;
    }

    public static void main(String[] args) { launch(args); }
}

