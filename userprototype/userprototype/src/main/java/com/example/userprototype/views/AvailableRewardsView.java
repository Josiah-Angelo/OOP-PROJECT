package com.example.userprototype.views;

import com.example.userprototype.MainController;
import com.example.userprototype.components.NotificationToast;
import com.example.userprototype.db.DataStore;
import com.example.userprototype.db.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.io.InputStream;
import java.util.List;

public class AvailableRewardsView {

    private MainController mainController;
    private StackPane view;
    private FlowPane cardsContainer;
    private Label currentPtsLbl;
    private double currentPoints;
    
    private String currentCategory = "All";
    private String searchQuery = "";

    public AvailableRewardsView(MainController mainController) {
        this.mainController = mainController;
        buildView();
    }

    public Node getView() {
        return view;
    }

    private void buildView() {
        view = new StackPane();
        view.setStyle("-fx-background-color: white; -fx-background-radius: 24px;");
        currentPoints = DataStore.getStudentPoints(SessionManager.getCurrentStudentId());
        
        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(40));
        
        // Header
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        
        VBox titleBox = new VBox(-8); // Negative spacing to bring subtitle closer
        Label title = new Label("Available Rewards");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 50px; -fx-text-fill: #363636;");
        Label subtitle = new Label("Use your points to redeem exciting rewards!");
        subtitle.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 18px; -fx-text-fill: #60905c;");
        titleBox.getChildren().addAll(title, subtitle);
        
        HBox headerLeft = new HBox(15);
        headerLeft.setAlignment(Pos.TOP_LEFT);
        headerLeft.getChildren().add(titleBox);
        
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        
        HBox ptsPillBox = new HBox(0);
        ptsPillBox.setAlignment(Pos.CENTER);
        
        StackPane ptsWhiteBox = new StackPane();
        ptsWhiteBox.setStyle("-fx-background-color: white; -fx-border-color: #363636; -fx-border-width: 2px 0 2px 2px; -fx-background-radius: 8px 0 0 8px; -fx-border-radius: 8px 0 0 8px;");
        ptsWhiteBox.setPrefWidth(140);
        ptsWhiteBox.prefHeightProperty().bind(titleBox.heightProperty());
        currentPtsLbl = new Label(String.format("%.1f", currentPoints));
        currentPtsLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: #60905c; -fx-font-size: 30px;");
        currentPtsLbl.setAlignment(Pos.CENTER);
        ptsWhiteBox.getChildren().add(currentPtsLbl);
        
        StackPane ptsDarkBox = new StackPane();
        ptsDarkBox.setStyle("-fx-background-color: #363636; -fx-background-radius: 0 8px 8px 0; -fx-border-color: #363636; -fx-border-width: 2px 2px 2px 0; -fx-border-radius: 0 8px 8px 0;");
        ptsDarkBox.setPrefWidth(140);
        ptsDarkBox.prefHeightProperty().bind(titleBox.heightProperty());
        Label ptsLbl = new Label("points available");
        ptsLbl.setStyle("-fx-font-family: 'Poppins'; -fx-text-fill: white; -fx-font-size: 14px;");
        ptsDarkBox.getChildren().add(ptsLbl);
        
        ptsPillBox.getChildren().addAll(ptsWhiteBox, ptsDarkBox);
        
        StackPane vouchersBtn = new StackPane();
        vouchersBtn.setId("vouchers_btn");
        vouchersBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #cccccc; -fx-border-radius: 20px; -fx-background-radius: 20px; -fx-cursor: hand;");
        vouchersBtn.setPadding(new Insets(6, 20, 6, 20));
        Label vouchersLbl = new Label("My Vouchers");
        vouchersLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-text-fill: #4a4a4a; -fx-font-size: 13px;");
        vouchersBtn.getChildren().add(vouchersLbl);
        
        vouchersBtn.setOnMouseEntered(e -> vouchersBtn.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #bbbbbb; -fx-border-radius: 20px; -fx-background-radius: 20px; -fx-cursor: hand;"));
        vouchersBtn.setOnMouseExited(e -> vouchersBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #cccccc; -fx-border-radius: 20px; -fx-background-radius: 20px; -fx-cursor: hand;"));
        vouchersBtn.setOnMouseClicked(e -> new com.example.userprototype.components.VoucherListPopup(SessionManager.getCurrentStudentId(), false).show((javafx.stage.Stage) view.getScene().getWindow()));
        
        header.getChildren().addAll(headerLeft, headerSpacer, vouchersBtn, ptsPillBox);
        
        // Filters
        HBox filtersRow = new HBox(15);
        filtersRow.setAlignment(Pos.CENTER_LEFT);
        
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 20px; -fx-padding: 5 15; -fx-background-color: white; -fx-background-radius: 20px;");
        searchBox.getChildren().add(getIcon("search.png", 18));
        TextField searchInput = new TextField();
        searchInput.setFocusTraversable(false);
        searchInput.setPromptText("Search Rewards...");
        searchInput.setStyle("-fx-background-color: transparent; -fx-font-family: 'Poppins'; -fx-font-size: 13px;");
        searchInput.textProperty().addListener((obs, oldV, newV) -> {
            searchQuery = newV.toLowerCase();
            loadRewards();
        });
        searchBox.getChildren().add(searchInput);
        
        HBox tabsBox = new HBox(10);
        String[] categories = {"All", "Food", "Supplies", "Merchandise", "Tech", "Others"};
        for (String cat : categories) {
            StackPane tab = new StackPane();
            tab.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 20px; -fx-background-radius: 20px;");
            tab.setPadding(new Insets(6, 20, 6, 20));
            tab.setCursor(Cursor.HAND);
            Label lbl = new Label(cat);
            lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #4a4a4a;");
            tab.getChildren().add(lbl);
            
            tab.setOnMouseClicked(e -> {
                currentCategory = cat;
                loadRewards();
            });
            tabsBox.getChildren().add(tab);
        }
        
        filtersRow.getChildren().addAll(searchBox, tabsBox);
        
        // Cards Container
        cardsContainer = new FlowPane();
        cardsContainer.setAlignment(Pos.TOP_CENTER);
        cardsContainer.setHgap(20);
        cardsContainer.setVgap(20);
        cardsContainer.setPadding(new Insets(15, 0, 15, 0));
        
        ScrollPane scrollPane = new ScrollPane(cardsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        mainLayout.getChildren().addAll(header, filtersRow, scrollPane);
        
        view.getChildren().add(mainLayout);
        loadRewards();
        
        // Trigger new rewards available notification
        javafx.application.Platform.runLater(() -> {
            com.example.userprototype.components.NotificationToast.show(view, com.example.userprototype.components.NotificationToast.Type.BOTTOM_RIGHT, "Redeemable Reward Items!", "Turn your points into sproutful items. Check them out now!", null);
        });
    }

    private void loadRewards() {
        cardsContainer.getChildren().clear();
        
        List<DataStore.Reward> allRewards = DataStore.getRewards();
        for (DataStore.Reward r : allRewards) {
            if (!r.isActive || r.category.equals("Archived")) continue;
            if (!currentCategory.equals("All") && !r.category.equals(currentCategory)) continue;
            if (!searchQuery.isEmpty() && !r.name.toLowerCase().contains(searchQuery)) continue;
            
            cardsContainer.getChildren().add(createRewardCard(r.name, r.category, r.pointsRequired, r.description, r.stock, r.name.replace(" ", "_") + ".jpg"));
        }
    }

    private VBox createRewardCard(String name, String category, double points, String description, int stock, String iconName) {
        VBox card = new VBox();
        card.setStyle("-fx-background-color: white; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 20, 0, 0, 5);");
        card.setPrefSize(320, 360);
        card.setMaxSize(320, 360);
        
        StackPane imgPlaceholder = new StackPane();
        imgPlaceholder.setPrefSize(320, 160);
        imgPlaceholder.setStyle("-fx-background-color: #EAEAEA; -fx-background-radius: 16px 16px 0 0;");
        
        Node img = getIcon(iconName, 320);
        if (img instanceof ImageView) {
            ((ImageView) img).setFitHeight(160);
            ((ImageView) img).setPreserveRatio(false);
        }
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(320, 160);
        clip.setArcWidth(24); clip.setArcHeight(24);
        imgPlaceholder.setClip(clip);
        imgPlaceholder.getChildren().add(img);
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(15, 20, 20, 20));
        VBox.setVgrow(content, Priority.ALWAYS);
        
        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label titleLbl = new Label(name);
        titleLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #363636;");
        titleLbl.setWrapText(true);
        titleLbl.setMaxWidth(180);
        
        Region titleSpacer = new Region();
        HBox.setHgrow(titleSpacer, Priority.ALWAYS);
        
        Label catLbl = new Label(category);
        catLbl.setStyle("-fx-background-color: #e6e6e6; -fx-text-fill: #5f5f5f; -fx-padding: 4 12; -fx-background-radius: 12px; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 12px;");
        titleRow.getChildren().addAll(titleLbl, titleSpacer, catLbl);
        
        Label descLbl = new Label(description);
        descLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-text-fill: #808080;");
        descLbl.setWrapText(true);
        descLbl.setMaxWidth(280);
        descLbl.setMinHeight(Region.USE_PREF_SIZE);
        descLbl.setAlignment(Pos.TOP_LEFT);
        
        Region descSpacer = new Region();
        VBox.setVgrow(descSpacer, Priority.ALWAYS);
        
        HBox bottomRow = new HBox();
        bottomRow.setAlignment(Pos.BOTTOM_LEFT);
        
        HBox ptsBox = new HBox(2);
        ptsBox.setAlignment(Pos.BASELINE_LEFT);
        Label ptsValLbl = new Label(String.valueOf((int)points));
        ptsValLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 32px; -fx-text-fill: #60905c;");
        Label ptsTxtLbl = new Label("pts");
        ptsTxtLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: #a0a0a0;");
        ptsTxtLbl.setPadding(new Insets(0, 0, 5, 0));
        ptsBox.getChildren().addAll(ptsValLbl, ptsTxtLbl);
        
        Region botSpacer = new Region();
        HBox.setHgrow(botSpacer, Priority.ALWAYS);
        
        StackPane btn = new StackPane();
        btn.setPrefSize(100, 35);
        Label btnLbl = new Label();
    btnLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; ");
        
        if (stock <= 0) {
            btn.setStyle("-fx-background-color: #d2d2db; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
            btnLbl.setText("Out of Stock");
            btnLbl.setStyle(btnLbl.getStyle() + "-fx-text-fill: white; ");
        } else if (currentPoints >= points) {
            btn.setStyle("-fx-background-color: #8cc152; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
            btn.setCursor(Cursor.HAND);
            btnLbl.setText("Redeem");
            btnLbl.setStyle(btnLbl.getStyle() + "-fx-text-fill: white; ");
            
            btn.setOnMouseClicked(e -> showRedeemConfirmation(name, points));
        } else {
            btn.setStyle("-fx-background-color: #d2d2db; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
            btnLbl.setText("Unavailable");
            btnLbl.setStyle(btnLbl.getStyle() + "-fx-text-fill: white; ");
        }
        btn.getChildren().add(btnLbl);
        
        bottomRow.getChildren().addAll(ptsBox, botSpacer, btn);
        
        content.getChildren().addAll(titleRow, descLbl, descSpacer, bottomRow);
        card.getChildren().addAll(imgPlaceholder, content);
        return card;
    }

    private void showRedeemConfirmation(String name, double points) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");
        
        VBox dialog = new VBox(20);
        dialog.setMaxSize(450, 250);
        dialog.setStyle("-fx-background-color: white; -fx-background-radius: 16px; -fx-padding: 30; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 20, 0, 0, 5);");
        dialog.setAlignment(Pos.CENTER);
        
        Label title = new Label("Confirm Redemption");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 24px; -fx-text-fill: #363636;");
        
        Label msg = new Label("Are you sure you want to redeem " + name + " for " + (int)points + " pts?");
        msg.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 16px; -fx-text-fill: #5f5f5f;");
        msg.setWrapText(true);
        msg.setMaxWidth(380);
        msg.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        
        HBox btnBox = new HBox(15);
        btnBox.setAlignment(Pos.CENTER);
        
        StackPane cancelBtn = new StackPane();
        cancelBtn.setStyle("-fx-background-color: #d2d2db; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        cancelBtn.setPrefSize(120, 40);
        cancelBtn.setCursor(Cursor.HAND);
        Label cancelLbl = new Label("Cancel");
        cancelLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
        cancelBtn.getChildren().add(cancelLbl);
        cancelBtn.setOnMouseClicked(e -> view.getChildren().remove(overlay));
        
        StackPane confirmBtn = new StackPane();
        confirmBtn.setStyle("-fx-background-color: #8cc152; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        confirmBtn.setPrefSize(120, 40);
        confirmBtn.setCursor(Cursor.HAND);
        Label confirmLbl = new Label("Confirm");
        confirmLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
        confirmBtn.getChildren().add(confirmLbl);
        confirmBtn.setOnMouseClicked(e -> {
            view.getChildren().remove(overlay);
            redeemReward(name, points);
        });
        
        btnBox.getChildren().addAll(cancelBtn, confirmBtn);
        dialog.getChildren().addAll(title, msg, btnBox);
        overlay.getChildren().add(dialog);
        
        view.getChildren().add(overlay);
    }

    private void redeemReward(String name, double pointsRequired) {
        DataStore.addTransaction(SessionManager.getCurrentStudentId(), 0, -pointsRequired, "Redeemed - " + name, java.time.LocalDateTime.now().toString(), "UNCLAIMED");
        DataStore.decrementRewardStock(name);
        
        int txId = 0;
        List<DataStore.Transaction> txs = DataStore.getTransactions(SessionManager.getCurrentStudentId());
        if (!txs.isEmpty()) {
            txId = txs.get(txs.size() - 1).id;
        }

        NotificationToast.show(view, NotificationToast.Type.TOP_LEFT, "Enjoy the Redeemable Items!", "Claim your Item from the admin office. Have a Sproutful day!", "Girl_Mascot.png");
        showReceiptModal(name, txId);
        currentPoints = DataStore.getStudentPoints(SessionManager.getCurrentStudentId());
        currentPtsLbl.setText(String.format("%.1f", currentPoints));
        loadRewards();
    }

    private void showReceiptModal(String name, int txId) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");
        
        javafx.scene.layout.VBox dialog = new javafx.scene.layout.VBox(20);
        dialog.setMaxSize(380, Region.USE_PREF_SIZE);
        dialog.setStyle("-fx-background-color: white; -fx-background-radius: 16px; -fx-padding: 30; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 20, 0, 0, 5);");
        dialog.setAlignment(Pos.CENTER);
        
        Label title = new Label("Voucher Receipt");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 20px; -fx-text-fill: #60905c;");
        
        String code = "ECO-" + String.format("%05d", txId);
        Label codeLbl = new Label(code);
        codeLbl.setStyle("-fx-font-family: 'Courier New'; -fx-font-weight: bold; -fx-font-size: 32px; -fx-text-fill: #363636; -fx-background-color: #f4f4f4; -fx-padding: 10 20; -fx-background-radius: 8px; -fx-border-color: #e0e0e0; -fx-border-radius: 8px;");
        
        Label msg = new Label("Reward: " + name + "\n\nPlease take a screenshot of this receipt\nand present it to the admin office to claim your item.");
        msg.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #5a5a5a;");
        msg.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        msg.setWrapText(true);
        
        StackPane closeBtn = new StackPane();
        closeBtn.setStyle("-fx-background-color: #8cc152; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        closeBtn.setPrefSize(140, 45);
        closeBtn.setMaxSize(140, 45);
        closeBtn.setMinSize(140, 45);
        closeBtn.setCursor(Cursor.HAND);
        Label closeLbl = new Label("Done");
        closeLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
        closeBtn.getChildren().add(closeLbl);
        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle("-fx-background-color: #9cd64f; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 30, 0, 0, 0);"));
        closeBtn.setOnMouseExited(e -> closeBtn.setStyle("-fx-background-color: #8cc152; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);"));
        closeBtn.setOnMouseClicked(e -> view.getChildren().remove(overlay));
        
        dialog.getChildren().addAll(title, codeLbl, msg, closeBtn);
        overlay.getChildren().add(dialog);
        
        view.getChildren().add(overlay);
    }

    private Node getIcon(String n, double s) {
        try {
            InputStream stream = getClass().getResourceAsStream("/com/example/userprototype/icons/" + n);
            if (stream == null) throw new IllegalArgumentException();
            Image img = new Image(stream);
            ImageView iv = new ImageView(img);
            iv.setFitWidth(s);
            iv.setPreserveRatio(true);
            return iv;
        } catch (Exception e) {
            StackPane placeholder = new StackPane();
            placeholder.setPrefSize(s, s);
            return placeholder;
        }
    }
}