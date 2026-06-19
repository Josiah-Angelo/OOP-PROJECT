package com.example.userprototype.views;

import com.example.userprototype.MainController;
import com.example.userprototype.db.DataStore;
import com.example.userprototype.db.SessionManager;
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
import java.util.List;

public class ReportsView {

    private MainController mainController;
    private StackPane view;

    public ReportsView(MainController mainController) {
        this.mainController = mainController;
        buildView();
    }

    public Node getView() {
        return view;
    }

    private void buildView() {
        if (view == null) {
            view = new StackPane();
            view.setStyle("-fx-background-color: white; -fx-background-radius: 24px;");
        } else {
            view.getChildren().clear();
        }

        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(40));

        HBox topArea = new HBox(40);
        topArea.setAlignment(Pos.TOP_LEFT);

        VBox leftSide = new VBox(20);

        VBox titleBox = new VBox(-8);
        Label title = new Label("Reports");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 50px; -fx-text-fill: #363636;");
        Label subtitle = new Label("Generate and view system reports.");
        subtitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 18px; -fx-text-fill: #60905c;");
        titleBox.getChildren().addAll(title, subtitle);

        HBox recentHeader = new HBox(15);
        recentHeader.setAlignment(Pos.CENTER_LEFT);

        Label recentLbl = new Label("Recent Activities");
        recentLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 24px; -fx-text-fill: #363636;");
        recentLbl.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);

        javafx.scene.control.ComboBox<String> timeFilter = new javafx.scene.control.ComboBox<>();
        timeFilter.getItems().addAll("Today", "This Week", "This Month", "All Time");
        timeFilter.setValue("Today");
        timeFilter.setStyle("-fx-background-color: #60905c; -fx-background-radius: 8px; -fx-padding: 2 5; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px;");
        timeFilter.setButtonCell(new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: white; -fx-background-color: transparent;");
                }
            }
        });

        recentHeader.getChildren().addAll(recentLbl, timeFilter);
        leftSide.getChildren().addAll(titleBox, recentHeader);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        javafx.scene.layout.VBox buttonRow = new javafx.scene.layout.VBox(10);
        buttonRow.setAlignment(Pos.CENTER_RIGHT);

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_RIGHT);
        topRow.getChildren().addAll(
            createReportBtn("Bottles Submission Report", "bottle.png"),
            createReportBtn("Points Summary Report", "reports.png")
        );

        HBox bottomRow = new HBox(10);
        bottomRow.setAlignment(Pos.CENTER_RIGHT);
        bottomRow.getChildren().addAll(
            createReportBtn("Rewards Redemption Report", "gift.png"),
            createReportBtn("Leaderboard Report", "chart.png")
        );

        buttonRow.getChildren().addAll(topRow, bottomRow);

        topArea.getChildren().addAll(leftSide, headerSpacer, buttonRow);

        // Recent transactions table
        VBox recentTable = new VBox(0);
        recentTable.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-radius: 12px; -fx-background-radius: 12px;");

        HBox tableHeader = new HBox(0);
        tableHeader.setPadding(new Insets(12, 20, 12, 20));
        tableHeader.setStyle("-fx-background-color: #f5f5f5; -fx-background-radius: 12 12 0 0; -fx-border-color: transparent transparent #e0e0e0 transparent; -fx-border-width: 0 0 1 0;");
        tableHeader.getChildren().addAll(
            colHeader("Activity", 300),
            colHeader("Date", 180),
            colHeader("Bottles", 120),
            colHeader("Points", 120),
            colHeader("Status", 130)
        );
        recentTable.getChildren().add(tableHeader);

        List<DataStore.Transaction> recent = DataStore.getTransactionsForReport(SessionManager.getCurrentStudentId(), "Today", "Bottle Submission Report");
        for (DataStore.Transaction t : recent) {
            HBox row = new HBox(0);
            row.setPadding(new Insets(10, 20, 10, 20));
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-border-color: transparent transparent #f0f0f0 transparent; -fx-border-width: 0 0 1 0;");

            Label aLbl = new Label(t.activityName); aLbl.setPrefWidth(300); aLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: #363636;");
            Label dLbl = new Label(t.date); dLbl.setPrefWidth(180); dLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: #777777;");
            try { dLbl.setText(java.time.LocalDateTime.parse(t.date).format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy"))); } catch(Exception ignored) {}
            Label bLbl = new Label(String.valueOf(t.bottles)); bLbl.setPrefWidth(120); bLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: #363636;");
            Label pLbl = new Label((t.points >= 0 ? "+" : "") + String.format("%.1f", t.points)); pLbl.setPrefWidth(120); pLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: " + (t.points >= 0 ? "#60915c" : "#B05050") + ";");
            Label sLbl = new Label(t.status); sLbl.setPadding(new Insets(3, 10, 3, 10));
            String sc = "ACCEPTED".equalsIgnoreCase(t.status) ? "#9ebf63" : "REJECTED".equalsIgnoreCase(t.status) ? "#B05050" : "#E67E22";
            sLbl.setStyle("-fx-background-color: " + sc + "; -fx-background-radius: 8; -fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: white;");
            row.getChildren().addAll(aLbl, dLbl, bLbl, pLbl, sLbl);
            recentTable.getChildren().add(row);
        }

        ScrollPane recentScroll = new ScrollPane(recentTable);
        recentScroll.setFitToWidth(true);
        recentScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-hbar-policy: never;");
        VBox.setVgrow(recentScroll, Priority.ALWAYS);

        mainLayout.getChildren().addAll(topArea, recentScroll);

        timeFilter.setOnAction(e -> {
            recentTable.getChildren().clear();
            recentTable.getChildren().add(tableHeader);
            List<DataStore.Transaction> txs2 = DataStore.getTransactionsForReport(SessionManager.getCurrentStudentId(), timeFilter.getValue(), "Bottle Submission Report");
            for (DataStore.Transaction t : txs2) {
                HBox row = new HBox(0);
                row.setPadding(new Insets(10, 20, 10, 20));
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-border-color: transparent transparent #f0f0f0 transparent; -fx-border-width: 0 0 1 0;");
                Label aL = new Label(t.activityName); aL.setPrefWidth(300); aL.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: #363636;");
                Label dL = new Label(t.date); dL.setPrefWidth(180); dL.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: #777777;");
                try { dL.setText(java.time.LocalDateTime.parse(t.date).format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy"))); } catch(Exception ig) {}
                Label bL = new Label(String.valueOf(t.bottles)); bL.setPrefWidth(120); bL.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: #363636;");
                Label pL = new Label((t.points >= 0 ? "+" : "") + String.format("%.1f", t.points)); pL.setPrefWidth(120); pL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: " + (t.points >= 0 ? "#60915c" : "#B05050") + ";");
                Label sL = new Label(t.status); sL.setPadding(new Insets(3, 10, 3, 10));
                String scc = "ACCEPTED".equalsIgnoreCase(t.status) ? "#9ebf63" : "REJECTED".equalsIgnoreCase(t.status) ? "#B05050" : "#E67E22";
                sL.setStyle("-fx-background-color: " + scc + "; -fx-background-radius: 8; -fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: white;");
                row.getChildren().addAll(aL, dL, bL, pL, sL);
                recentTable.getChildren().add(row);
            }
        });

        view.getChildren().add(mainLayout);
    }

    // ── Helper: column header label ───────────────────────────────────────────
    private Label colHeader(String text, double width) {
        Label l = new Label(text);
        l.setPrefWidth(width); l.setMinWidth(width);
        l.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #363636;");
        return l;
    }

    // ── Helper: build a custom table header row ───────────────────────────────
    private HBox buildTableHeader(String c1, double w1, String c2, double w2, String c3, double w3, String c4, double w4, String c5, double w5, String c6, double w6) {
        HBox header = new HBox(0);
        header.setPadding(new Insets(12, 20, 12, 20));
        header.setStyle("-fx-background-color: #F5F5F5; -fx-background-radius: 12 12 0 0; -fx-border-color: transparent transparent #E0E0E0 transparent; -fx-border-width: 0 0 1 0;");
        if (c1 != null) header.getChildren().add(colHeader(c1, w1));
        if (c2 != null) header.getChildren().add(colHeader(c2, w2));
        if (c3 != null) header.getChildren().add(colHeader(c3, w3));
        if (c4 != null) header.getChildren().add(colHeader(c4, w4));
        if (c5 != null) header.getChildren().add(colHeader(c5, w5));
        if (c6 != null) header.getChildren().add(colHeader(c6, w6));
        return header;
    }

    // ── Create report navigation button ──────────────────────────────────────
    private StackPane createReportBtn(String title, String iconName) {
        StackPane btn = new StackPane();
        btn.setStyle("-fx-background-color: #363636; -fx-background-radius: 12px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPrefSize(320, 65);
        btn.setMaxSize(320, 65);
        btn.setMinWidth(130);
        btn.setCursor(Cursor.HAND);

        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #91c354; -fx-background-radius: 12px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 30, 0, 0, 0);"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #363636; -fx-background-radius: 12px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);"));

        HBox box = new HBox(12);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(0, 20, 0, 20));

        Node icon = getIcon(iconName, 26);

        Label lbl = new Label(title);
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");

        box.getChildren().addAll(icon, lbl);
        btn.getChildren().add(box);

        btn.setOnMouseClicked(e -> showPreview(title, iconName));
        return btn;
    }

    // ── Show report detail preview ────────────────────────────────────────────
    private void showPreview(String title, String iconName) {
        VBox preview = new VBox(20);
        preview.setPadding(new Insets(40));
        preview.setStyle("-fx-background-color: white; -fx-background-radius: 24px;");

        HBox pHeader = new HBox(20);
        pHeader.setAlignment(Pos.CENTER_LEFT);

        Label goBack = new Label("<");
        goBack.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 24px; -fx-text-fill: #363636;");
        goBack.setCursor(Cursor.HAND);
        goBack.setOnMouseClicked(e -> buildView());

        VBox pTitleBox = new VBox(5);
        Label pTitleLbl = new Label(title);
        pTitleLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 32px; -fx-text-fill: #363636;");

        javafx.scene.control.ComboBox<String> timeFilter = new javafx.scene.control.ComboBox<>();
        timeFilter.getItems().addAll("Today", "This Week", "This Month", "All Time");
        timeFilter.setValue("All Time");
        timeFilter.setStyle("-fx-background-color: #60905c; -fx-background-radius: 8px; -fx-padding: 2 5; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px;");
        timeFilter.setButtonCell(new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: white; -fx-background-color: transparent;");
                }
            }
        });

        HBox filtersRow = new HBox(10);
        filtersRow.setAlignment(Pos.CENTER_LEFT);
        Label tfLbl = new Label("Select Timeline:");
        tfLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #363636;");
        filtersRow.getChildren().addAll(tfLbl, timeFilter);

        pTitleBox.getChildren().addAll(pTitleLbl, filtersRow);

        HBox headerLeft = new HBox(15);
        headerLeft.setAlignment(Pos.TOP_LEFT);
        headerLeft.getChildren().addAll(goBack, pTitleBox);

        Region pSpacer = new Region();
        HBox.setHgrow(pSpacer, Priority.ALWAYS);
        Node icon = getIcon(iconName, 80);
        pHeader.getChildren().addAll(headerLeft, pSpacer, icon);

        VBox tableContainer = new VBox(0);
        tableContainer.setStyle("-fx-background-color: white; -fx-border-color: #E0E0E0; -fx-border-radius: 12px; -fx-background-radius: 12px;");
        ScrollPane scroll = new ScrollPane(tableContainer);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent; -fx-hbar-policy: never;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Runnable refreshTable = () -> {
            tableContainer.getChildren().clear();

            if ("Bottles Submission Report".equals(title)) {
                // Columns: USER (Name/ID/Course), Bottles Submitted, Date, Status
                tableContainer.getChildren().add(buildTableHeader("USER (Name / Student ID / Course)", 350, "Bottles Submitted", 180, "Date Submitted", 180, "Status", 140, null, 0, null, 0));

                List<DataStore.Transaction> txs = DataStore.getTransactionsForReport(SessionManager.getCurrentStudentId(), timeFilter.getValue(), title);
                for (DataStore.Transaction t : txs) {
                    DataStore.Student stu = DataStore.getStudent(t.studentId);
                    String name = stu != null ? stu.name : t.studentId;
                    String course = stu != null && stu.course != null ? stu.course : "N/A";
                    String dateStr = t.date;
                    try { dateStr = java.time.LocalDateTime.parse(t.date).format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy")); } catch(Exception ignored) {}

                    HBox row = new HBox(0); row.setPadding(new Insets(10, 20, 10, 20)); row.setAlignment(Pos.CENTER_LEFT);
                    row.setStyle("-fx-border-color: transparent transparent #f0f0f0 transparent; -fx-border-width: 0 0 1 0;");

                    VBox userCell = new VBox(1); userCell.setPrefWidth(350); userCell.setMinWidth(350);
                    Label nL = new Label(name); nL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #363636;");
                    Label iL = new Label(t.studentId); iL.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #777777;");
                    Label cL = new Label(course); cL.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #777777;");
                    userCell.getChildren().addAll(nL, iL, cL);

                    Label bL = new Label(t.bottles > 0 ? String.valueOf(t.bottles) : "-"); bL.setPrefWidth(180); bL.setMinWidth(180); bL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #363636;");
                    Label dL = new Label(dateStr); dL.setPrefWidth(180); dL.setMinWidth(180); dL.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: #363636;");

                    Label sL = new Label(t.status); sL.setPadding(new Insets(3, 10, 3, 10));
                    String sColor = "ACCEPTED".equalsIgnoreCase(t.status) ? "#9ebf63" : "REJECTED".equalsIgnoreCase(t.status) ? "#B05050" : "#E67E22";
                    sL.setStyle("-fx-background-color: " + sColor + "; -fx-background-radius: 8; -fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: white;");

                    row.getChildren().addAll(userCell, bL, dL, sL);
                    tableContainer.getChildren().add(row);
                }

            } else if ("Points Summary Report".equals(title)) {
                // Columns: USER (Name/ID/Course), Bottles Submitted, Points Acquired
                tableContainer.getChildren().add(buildTableHeader("USER (Name / Student ID / Course)", 350, "Bottles Submitted", 250, "Points Acquired", 250, null, 0, null, 0, null, 0));

                List<DataStore.Transaction> txs = DataStore.getTransactionsForReport(SessionManager.getCurrentStudentId(), timeFilter.getValue(), title);
                DataStore.Student stu = DataStore.getStudent(SessionManager.getCurrentStudentId());
                String name = stu != null ? stu.name : SessionManager.getCurrentStudentId();
                String sid = SessionManager.getCurrentStudentId();
                String course = stu != null && stu.course != null ? stu.course : "N/A";
                int totalBottles = txs.stream().mapToInt(t -> t.bottles).sum();
                double totalPoints = txs.stream().mapToDouble(t -> t.points).sum();

                if (!txs.isEmpty()) {
                    HBox row = new HBox(0); row.setPadding(new Insets(10, 20, 10, 20)); row.setAlignment(Pos.CENTER_LEFT);
                    row.setStyle("-fx-border-color: transparent transparent #f0f0f0 transparent; -fx-border-width: 0 0 1 0;");

                    VBox userCell = new VBox(1); userCell.setPrefWidth(350); userCell.setMinWidth(350);
                    Label nL = new Label(name); nL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #363636;");
                    Label iL = new Label(sid); iL.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #777777;");
                    Label cL = new Label(course); cL.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #777777;");
                    userCell.getChildren().addAll(nL, iL, cL);

                    Label bL = new Label(String.valueOf(totalBottles)); bL.setPrefWidth(250); bL.setMinWidth(250); bL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #363636;");
                    Label pL = new Label(String.format("%.1f pts", totalPoints)); pL.setPrefWidth(250); pL.setMinWidth(250); pL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #60915c;");

                    row.getChildren().addAll(userCell, bL, pL);
                    tableContainer.getChildren().add(row);
                }

            } else if ("Rewards Redemption Report".equals(title)) {
                // Columns: USER (Name/ID/Course), Rewards Claimed (item name), Points Deducted (red), Status
                tableContainer.getChildren().add(buildTableHeader("USER (Name / Student ID / Course)", 310, "Rewards Claimed", 200, "Points Deducted", 150, "Status", 130, null, 0, null, 0));

                List<DataStore.Transaction> txs = DataStore.getTransactionsForReport(SessionManager.getCurrentStudentId(), timeFilter.getValue(), title);
                for (DataStore.Transaction t : txs) {
                    DataStore.Student stu = DataStore.getStudent(t.studentId);
                    String name = stu != null ? stu.name : t.studentId;
                    String course = stu != null && stu.course != null ? stu.course : "N/A";

                    HBox row = new HBox(0); row.setPadding(new Insets(10, 20, 10, 20)); row.setAlignment(Pos.CENTER_LEFT);
                    row.setStyle("-fx-border-color: transparent transparent #f0f0f0 transparent; -fx-border-width: 0 0 1 0;");

                    VBox userCell = new VBox(1); userCell.setPrefWidth(310); userCell.setMinWidth(310);
                    Label nL = new Label(name); nL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #363636;");
                    Label iL = new Label(t.studentId); iL.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #777777;");
                    Label cL = new Label(course); cL.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 11px; -fx-text-fill: #777777;");
                    userCell.getChildren().addAll(nL, iL, cL);

                    // Show the redeemed item name (e.g. "Eco Tumbler") instead of bottle count
                    String itemName = t.activityName != null ? t.activityName.replace("Redeemed - ", "") : "-";
                    Label rL = new Label(itemName); rL.setPrefWidth(200); rL.setMinWidth(200); rL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #363636;");
                    Label pL = new Label(t.points != 0 ? String.format("-%.1f pts", Math.abs(t.points)) : "-"); pL.setPrefWidth(150); pL.setMinWidth(150); pL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #B05050;");

                    // Status: UNCLAIMED or CLAIMED
                    String vStatus = t.status != null && "CLAIMED".equalsIgnoreCase(t.status) ? "Claimed" : "Unclaimed";
                    Label sL = new Label(vStatus); sL.setPadding(new Insets(3, 10, 3, 10));
                    String sColor = "Claimed".equals(vStatus) ? "#9ebf63" : "#E67E22";
                    sL.setStyle("-fx-background-color: " + sColor + "; -fx-background-radius: 8; -fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: white;");

                    row.getChildren().addAll(userCell, rL, pL, sL);
                    tableContainer.getChildren().add(row);
                }

            } else if ("Leaderboard Report".equals(title)) {
                // Columns: Rank, Name, Student ID, Course/Section, Total Points (all users)
                tableContainer.getChildren().add(buildTableHeader("Rank", 60, "Name", 200, "Student ID", 150, "Course / Section", 180, "Bottles Submitted", 150, "Total Points", 120));

                List<DataStore.Student> sts = DataStore.getStudents();
                sts.sort((a, b) -> Double.compare(DataStore.getStudentPoints(b.id), DataStore.getStudentPoints(a.id)));
                int rank = 1;
                for (DataStore.Student s : sts) {
                    HBox row = new HBox(0); row.setPadding(new Insets(10, 20, 10, 20)); row.setAlignment(Pos.CENTER_LEFT);
                    row.setStyle("-fx-border-color: transparent transparent #f0f0f0 transparent; -fx-border-width: 0 0 1 0;");

                    Label rkL = new Label(String.valueOf(rank)); rkL.setPrefWidth(60); rkL.setMinWidth(60); rkL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: " + (rank <= 3 ? "#60915c" : "#363636") + ";");
                    Label nL = new Label(s.name); nL.setPrefWidth(200); nL.setMinWidth(200); nL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #363636;");
                    Label iL = new Label(s.id); iL.setPrefWidth(150); iL.setMinWidth(150); iL.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: #777777;");
                    Label cL = new Label(s.course != null ? s.course : "N/A"); cL.setPrefWidth(180); cL.setMinWidth(180); cL.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 13px; -fx-text-fill: #777777;");
                    Label bL = new Label(String.valueOf(DataStore.getStudentBottles(s.id))); bL.setPrefWidth(150); bL.setMinWidth(150); bL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #363636;");
                    Label pL = new Label(String.format("%.1f pts", DataStore.getStudentPoints(s.id))); pL.setPrefWidth(120); pL.setMinWidth(120); pL.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #60915c;");

                    row.getChildren().addAll(rkL, nL, iL, cL, bL, pL);
                    tableContainer.getChildren().add(row);
                    rank++;
                }
            }
        };

        refreshTable.run();
        timeFilter.setOnAction(e -> refreshTable.run());

        HBox btnRow = new HBox();
        btnRow.setAlignment(Pos.BOTTOM_RIGHT);
        StackPane genBtn = new StackPane();
        genBtn.setStyle("-fx-background-color: #60905c; -fx-background-radius: 8px; -fx-padding: 15 30; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        Label gLbl = new Label("Generate");
        gLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: white;");
        genBtn.getChildren().add(gLbl);
        genBtn.setCursor(Cursor.HAND);
        genBtn.setOnMouseEntered(e -> genBtn.setStyle("-fx-background-color: #6da268; -fx-background-radius: 8px; -fx-padding: 15 30; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 30, 0, 0, 0);"));
        genBtn.setOnMouseExited(e -> genBtn.setStyle("-fx-background-color: #60905c; -fx-background-radius: 8px; -fx-padding: 15 30; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);"));

        genBtn.setOnMouseClicked(e -> {
            new com.example.userprototype.components.GenerateReportPopup(title, timeline -> {
                javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
                fc.setTitle("Save PDF Report");
                fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
                fc.setInitialFileName(title.replace(" ", "_") + "_" + timeline.replace(" ", "_") + ".pdf");
                java.io.File file = fc.showSaveDialog(view.getScene().getWindow());
                if (file != null) {
                    try {
                        List<DataStore.Transaction> txs = null;
                        List<DataStore.Student> sts = null;
                        if ("Leaderboard Report".equals(title)) {
                            sts = DataStore.getStudents();
                            sts.sort((s1, s2) -> Double.compare(DataStore.getStudentPoints(s2.id), DataStore.getStudentPoints(s1.id)));
                        } else {
                            txs = DataStore.getTransactionsForReport(SessionManager.getCurrentStudentId(), timeline, title);
                        }
                        com.example.userprototype.services.PdfGenerator.generateReport(file.getAbsolutePath(), title, timeline, txs, sts);
                        com.example.userprototype.components.NotificationToast.show(view, com.example.userprototype.components.NotificationToast.Type.BOTTOM_RIGHT, "Report PDF Generated!", "Your report has been successfully generated and saved.", null);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        com.example.userprototype.components.NotificationToast.show(view, com.example.userprototype.components.NotificationToast.Type.BOTTOM_RIGHT, "Error Generation", "Failed to generate PDF.", null);
                    }
                }
            }).show((javafx.stage.Stage) view.getScene().getWindow());
        });
        btnRow.getChildren().add(genBtn);

        preview.getChildren().addAll(pHeader, scroll, btnRow);

        view.getChildren().clear();
        view.getChildren().add(preview);
    }

    private String[] parseActivity(String raw) {
        if (raw == null) return new String[]{"Unknown", "-", "-"};
        if (raw.startsWith("Plastic Bottle")) {
            String size = raw.replace("Plastic Bottle / ", "").trim();
            return new String[]{"Plastic Bottle Submission", size, "-"};
        } else if (raw.startsWith("Redeemed")) {
            String item = raw.replace("Redeemed - ", "").replace("Redeemed ", "").trim();
            return new String[]{"Reward Redemption", "-", item};
        }
        return new String[]{raw, "-", "-"};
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
            return placeholder;
        }
    }
}