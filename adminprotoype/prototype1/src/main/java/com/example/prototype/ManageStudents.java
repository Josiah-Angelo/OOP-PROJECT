package com.example.prototype;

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

    // ── Palette ───────────────────────────────────────────────────────────────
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

    private static final String[][] STUDENTS = {
            {"Angela Reyes",    "2023-0002-SR-0", "320", "160.0 pts", "Active"},
            {"Mark Villanueva", "2023-0002-SR-0", "280", "140.0 pts", "Active"},
            {"Sofia Ramirez",   "2023-0002-SR-0", "250", "125.0 pts", "Active"},
            {"Daniel Garcia",   "2023-0002-SR-0", "210", "105.0 pts", "Active"},
            {"Sofia Ramirez",   "2023-0002-SR-0", "250", "125.0 pts", "Active"},
            {"Daniel Garcia",   "2023-0002-SR-0", "210", "105.0 pts", "Active"},
    };

    public ManageStudents() {}
    public ManageStudents(Stage stage) { this.primaryStage = stage; }

    @Override
    public void start(Stage stage) { this.primaryStage = stage; show(); }

    public void show() {
        HBox root = new HBox(0);
        root.setStyle("-fx-background-color:" + BG + ";");
        root.setPadding(new Insets(14, 14, 14, 3));

        VBox sidebar = buildSidebar();
        StackPane mainContainer = buildMainContainer();

        root.getChildren().addAll(sidebar, mainContainer);

        VBox studentsNavItem = (VBox) sidebar.lookup("#studentsNavItem");

        if (studentsNavItem != null) {
            String connectedStyle =
                    "-fx-background-color: " + SIDEBAR_SELECTED_BG + ";" +
                            "-fx-background-radius: 24px 0px 0px 24px;" +
                            "-fx-min-width: 110px;" +
                            "-fx-max-width: 110px;" +
                            "-fx-pref-width: 110px;" +
                            "-fx-translate-x: 0px;";

            studentsNavItem.setStyle(connectedStyle);
            studentsNavItem.setViewOrder(-1.0);
        }

        Scene scene = new Scene(root, 1024, 750);
        primaryStage.setScene(scene);
        primaryStage.setTitle("EcoBottle — Manage Students");
        primaryStage.show();
    }

    private ImageView getIconImageView(String imageName, double size) {
        try {
            String path = getClass().getResource("/com/example/prototype/icons/" + imageName).toExternalForm();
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

    private VBox buildSidebar() {
        VBox bar = new VBox(0);
        bar.setPrefWidth(74); bar.setMinWidth(74); bar.setMaxWidth(74);

        bar.setStyle("-fx-background-color: " + SIDEBAR + "; " +
                "-fx-background-radius: 24px;");
        bar.setAlignment(Pos.TOP_CENTER);
        bar.setPadding(new Insets(14, 0, 14, 0));

        VBox logoContainer = new VBox();
        logoContainer.setAlignment(Pos.CENTER);
        logoContainer.setPadding(new Insets(24, 0, 20, 0));
        logoContainer.getChildren().add(getIconImageView("logo.png", 40)); // Increased
        bar.getChildren().add(logoContainer);

        VBox homeItem = navItem("home.png", "home_dark.png", false);
        homeItem.setOnMouseClicked(e -> new AdminDashboard(primaryStage).show());
        bar.getChildren().add(homeItem);

        VBox personItem = navItem("students.png", "students_dark.png", true);
        personItem.setId("studentsNavItem");
        bar.getChildren().add(personItem);

        VBox rewardsItem = navItem("rewards.png", "rewards_dark.png", false);
        rewardsItem.setOnMouseClicked(e -> new ManageRewards(primaryStage).show());
        bar.getChildren().add(rewardsItem);

        VBox reportsItem = navItem("reports.png", "reports_dark.png", false);
        reportsItem.setOnMouseClicked(e -> new ViewReports(primaryStage).show());
        bar.getChildren().add(reportsItem);

        VBox settingsItem = navItem("settings.png", "settings_dark.png", false);
        bar.getChildren().add(settingsItem);

        Region sp = new Region();
        VBox.setVgrow(sp, Priority.ALWAYS);
        bar.getChildren().add(sp);

        VBox logoutItem = navItem("logout.png", "logout_dark.png", false);
        bar.getChildren().add(logoutItem);

        Region bot = new Region(); bot.setPrefHeight(20);
        bar.getChildren().add(bot);

        return bar;
    }

    private VBox navItem(String whiteIcon, String darkIcon, boolean active) {
        VBox outerContainer = new VBox();
        outerContainer.setAlignment(Pos.CENTER);
        outerContainer.setPrefWidth(74);
        outerContainer.setPrefHeight(60);
        outerContainer.setCursor(Cursor.HAND);

        String baseStyle = "-fx-background-color: transparent;";
        outerContainer.setStyle(baseStyle);

        ImageView iconView = getIconImageView(active ? darkIcon : whiteIcon, 30); // Increased
        outerContainer.getChildren().add(iconView);

        if (!active) {
            outerContainer.setOnMouseEntered(e -> outerContainer.setStyle("-fx-background-color: #262626; -fx-background-radius: 12; -fx-margin: 0 4 0 4;"));
            outerContainer.setOnMouseExited(e  -> outerContainer.setStyle(baseStyle));

            outerContainer.setOnMousePressed(e -> {
                outerContainer.setStyle("-fx-background-color: #1A1A1A; -fx-background-radius: 12; -fx-margin: 0 4 0 4;");
                iconView.setImage(getIconImageView(darkIcon, 30).getImage());
            });
            outerContainer.setOnMouseReleased(e -> {
                outerContainer.setStyle("-fx-background-color: #262626; -fx-background-radius: 12; -fx-margin: 0 4 0 4;");
                iconView.setImage(getIconImageView(whiteIcon, 30).getImage());
            });
        }
        return outerContainer;
    }

    private StackPane buildMainContainer() {
        StackPane canvas = new StackPane();
        canvas.setPadding(new Insets(14, 14, 14, 14));
        canvas.setStyle("-fx-background-color: transparent;");
        HBox.setHgrow(canvas, Priority.ALWAYS);

        VBox mainFrame = buildMainContent();
        canvas.getChildren().add(mainFrame);
        return canvas;
    }

    private VBox buildMainContent() {
        VBox main = new VBox(0);
        main.setPadding(new Insets(36, 46, 36, 46));
        main.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 24; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 15, 0, 0, 4);");
        HBox.setHgrow(main, Priority.ALWAYS);

        HBox headerRow = new HBox(0);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBlock = new VBox(4);
        Label title = new Label("Manage Students");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        Label sub = new Label("View and manage all registered students");
        sub.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 22px; -fx-text-fill: " + GRAY + ";");
        titleBlock.getChildren().addAll(title, sub);

        headerRow.getChildren().add(titleBlock);
        main.getChildren().add(headerRow);

        Region g1 = new Region(); g1.setPrefHeight(24);
        main.getChildren().add(g1);

        main.getChildren().add(buildSearchAndFilterRow());

        Region g2 = new Region(); g2.setPrefHeight(20);
        main.getChildren().add(g2);

        ScrollPane tableWrap = new ScrollPane();
        tableWrap.setContent(buildTable());
        tableWrap.setFitToWidth(true);
        tableWrap.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-hbar-policy: never; -fx-vbar-policy: as-needed;");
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

        rowContainer.getChildren().addAll(searchBar, filterBtn);
        return rowContainer;
    }

    private VBox buildTable() {
        VBox table = new VBox(0);
        table.setStyle("-fx-background-color: " + WHITE + "; -fx-background-radius: 24; -fx-border-color: #E5E5E8; -fx-border-radius: 24; -fx-border-width: 1;");

        HBox header = new HBox(0);
        header.setPadding(new Insets(16, 20, 16, 20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #FAF9F9; -fx-background-radius: 24 24 0 0; -fx-border-color: transparent transparent " + ROW_LINE + " transparent; -fx-border-width: 0 0 1 0;");

        header.getChildren().add(colHeader("Student",           220));
        header.getChildren().add(colHeader("Bottles Recycled",  150));
        header.getChildren().add(colHeader("Points",             125));
        header.getChildren().add(colHeader("Status",            110));
        header.getChildren().add(colHeader("Actions",           95));

        table.getChildren().add(header);

        for (int i = 0; i < STUDENTS.length; i++) {
            String[] s = STUDENTS[i];
            boolean last = (i == STUDENTS.length - 1);
            table.getChildren().add(dataRow(s[0], s[1], s[2], s[3], s[4], last));
        }

        return table;
    }

    private Label colHeader(String text, double width) {
        Label l = new Label(text);
        l.setPrefWidth(width);
        l.setMinWidth(width);
        l.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13.6px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        return l;
    }

    private HBox dataRow(String name, String id, String bottles, String points, String status, boolean last) {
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
        studentCol.setPrefWidth(220);
        studentCol.setMinWidth(220);
        studentCol.setAlignment(Pos.CENTER_LEFT);

        StackPane avatar = new StackPane();
        avatar.setPrefSize(44, 44); // Increased
        avatar.setMaxSize(44, 44);
        avatar.setMinSize(44, 44);
        Circle circle = new Circle(22, Color.web("#F0F0F3")); // Increased radius

        ImageView personIcon = getIconImageView("students_dark.png", 24); // Increased
        avatar.getChildren().addAll(circle, personIcon);

        VBox nameBlock = new VBox(2);
        Label nameLbl = new Label(name);
        nameLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        Label idLbl = new Label(id);
        idLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: " + GRAY + ";");
        nameBlock.getChildren().addAll(nameLbl, idLbl);
        studentCol.getChildren().addAll(avatar, nameBlock);

        Label bottlesLbl = rowCell(bottles, 150);
        bottlesLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        Label pointsLbl  = rowCell(points,  125);
        pointsLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + GREEN + ";");

        HBox statusContainer = new HBox(0);
        statusContainer.setPrefWidth(110);
        statusContainer.setMinWidth(110);
        statusContainer.setAlignment(Pos.CENTER_LEFT);

        Label statusBadge = new Label(status);
        statusBadge.setPadding(new Insets(4, 12, 4, 12));
        statusBadge.setStyle("-fx-background-color: #9ebf63; -fx-background-radius: 12; -fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        statusContainer.getChildren().add(statusBadge);

        HBox actions = new HBox(12);
        actions.setPrefWidth(95);
        actions.setMinWidth(95);
        actions.setAlignment(Pos.CENTER_LEFT);

        Button editBtn = smallActionBtn("edit.png", GREEN, 24); // Increased
        Button delBtn  = smallActionBtn("delete.png", "#B05050", 24); // Increased

        editBtn.setOnAction(e -> System.out.println("Edit: " + name));
        delBtn.setOnAction(e  -> System.out.println("Delete: " + name));
        actions.getChildren().addAll(editBtn, delBtn);

        row.getChildren().addAll(studentCol, bottlesLbl, pointsLbl, statusContainer, actions);
        return row;
    }

    private Label rowCell(String text, double width) {
        Label l = new Label(text);
        l.setPrefWidth(width);
        l.setMinWidth(width);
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