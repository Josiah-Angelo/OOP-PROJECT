package com.example.userprototype.views;

import com.example.userprototype.MainController;
import com.example.userprototype.components.NotificationToast;
import com.example.userprototype.db.DataStore;
import com.example.userprototype.db.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.io.InputStream;

public class SubmitBottlesView {

    private MainController mainController;
    private StackPane view;
    private int bottleCount = 0;
    private String selectedBottleType = null;
    private Label earnedPointsLbl;
    private TextField bottleInput;
    private Label currentPointsLbl;

    public SubmitBottlesView(MainController mainController) {
        this.mainController = mainController;
        buildView();
    }

    public Node getView() {
        return view;
    }

    private void buildView() {
        view = new StackPane();
        view.setStyle("-fx-background-color: white; -fx-background-radius: 24px;");
        view.setPadding(new Insets(40));
        
        HBox mainLayout = new HBox(40);
        
        // --- LEFT COLUMN ---
        VBox leftCol = new VBox(45); // Spread elements evenly to reach the bottom
        leftCol.setPrefWidth(550);
        leftCol.setAlignment(Pos.TOP_LEFT);
        
        // Date
        VBox dateBox = new VBox(5);
        Label dLbl = new Label("Date");
        dLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #363636;");
        
        HBox dateInput = new HBox(10);
        dateInput.setAlignment(Pos.CENTER_LEFT);
        dateInput.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 16px; -fx-background-radius: 16px; -fx-padding: 8 15;");
        dateInput.setPrefWidth(300);
        dateInput.setMaxWidth(300);
        dateInput.setMinHeight(50);
        
        TextField dateField = new TextField();
        dateField.setPromptText("Enter date");
        dateField.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-background-color: transparent; -fx-padding: 0;");
        dateField.setMouseTransparent(true);
        dateField.setFocusTraversable(false);
        HBox.setHgrow(dateField, Priority.ALWAYS);
        
        Label calendarIcon = new Label("\uD83D\uDCC5");
        calendarIcon.setStyle("-fx-font-size: 16px; -fx-text-fill: gray;");
        
        dateInput.getChildren().addAll(dateField, calendarIcon);
        
        DatePicker hiddenPicker = new DatePicker();
        hiddenPicker.setManaged(false);
        hiddenPicker.setOpacity(0);
        hiddenPicker.setMaxSize(0,0);
        hiddenPicker.setDayCellFactory(picker -> new javafx.scene.control.DateCell() {
            public void updateItem(java.time.LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date.isAfter(java.time.LocalDate.now())) {
                    setDisable(true);
                }
            }
        });
        hiddenPicker.valueProperty().addListener((obs, oldV, newV) -> {
            if(newV != null) dateField.setText(newV.toString());
        });
        
        dateInput.setOnMouseClicked(e -> hiddenPicker.show());
        
        dateBox.getChildren().addAll(dLbl, dateInput, hiddenPicker);
        
        // Type of Bottle
        VBox noteBox = new VBox(15);
        Label nLbl = new Label("Type of Bottle");
        nLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #363636;");
        
        HBox typeBtnsBox = new HBox(15);
        typeBtnsBox.setAlignment(Pos.CENTER_LEFT);
        
        StackPane[] typeBtns = new StackPane[3];
        String[] types = {"Small", "Medium", "Large"};
        
        for (int i = 0; i < 3; i++) {
            final String type = types[i];
            StackPane btn = new StackPane();
            btn.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-padding: 10 25; -fx-cursor: hand;");
            Label lbl = new Label(type);
            lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #363636;");
            btn.getChildren().add(lbl);
            
            final int index = i;
            btn.setOnMouseClicked(e -> {
                selectedBottleType = type;
                for (int j = 0; j < 3; j++) {
                    if (j == index) {
                        typeBtns[j].setStyle("-fx-background-color: #60905c; -fx-border-color: #60905c; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-padding: 10 25; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 0);");
                        ((Label) typeBtns[j].getChildren().get(0)).setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
                    } else {
                        typeBtns[j].setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-padding: 10 25; -fx-cursor: hand;");
                        ((Label) typeBtns[j].getChildren().get(0)).setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #363636;");
                    }
                }
            });
            typeBtns[i] = btn;
            typeBtnsBox.getChildren().add(btn);
        }
        
        noteBox.getChildren().addAll(nLbl, typeBtnsBox);
        
        // Number of Bottles
        VBox counterBox = new VBox(10);
        Label cLbl = new Label("Number of Bottles");
        cLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #363636;");
        
        HBox ctrInputBox = new HBox(10);
        ctrInputBox.setAlignment(Pos.CENTER_LEFT);
        ctrInputBox.setPrefWidth(450);
        ctrInputBox.setMaxWidth(450);
        VBox.setMargin(ctrInputBox, new Insets(0, 0, 0, 20)); // Indented to the right
        
        StackPane minusBtn = new StackPane();
        minusBtn.setStyle("-fx-background-color: white; -fx-border-color: #60915c; -fx-border-radius: 16px; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        minusBtn.setPrefSize(70, 70);
        minusBtn.setMinSize(70, 70);
        minusBtn.setCursor(Cursor.HAND);
        Label mTxt = new Label("-");
        mTxt.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 45px; -fx-text-fill: #363636;");
        minusBtn.getChildren().add(mTxt);
        minusBtn.setOnMouseClicked(e -> {
            if (bottleCount > 0) {
                bottleCount--;
                updateBottleCount();
            }
        });
        
        bottleInput = new TextField("1");
        bottleCount = 1;
        bottleInput.setAlignment(Pos.CENTER);
        bottleInput.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 40px; -fx-text-fill: #60905c; -fx-background-color: white; -fx-border-color: #60905c; -fx-border-radius: 16px; -fx-background-radius: 16px;");
        bottleInput.setMinHeight(70);
        HBox.setHgrow(bottleInput, Priority.ALWAYS); // Stretches to fill the 450px width
        bottleInput.textProperty().addListener((obs, oldV, newV) -> {
            if (!newV.matches("\\d*")) {
                bottleInput.setText(newV.replaceAll("[^\\d]", ""));
            } else if (!newV.isEmpty()) {
                try {
                    int val = Integer.parseInt(newV);
                    if (val > 100) val = 100;
                    bottleCount = val;
                    // Only update the field if we had to clamp it, to avoid cursor jumping
                    if (!newV.equals(String.valueOf(val))) {
                        bottleInput.setText(String.valueOf(val));
                    }
                    updateEarnedPoints();
                } catch (Exception ex) {
                    bottleCount = 0;
                    updateEarnedPoints();
                }
            } else {
                bottleCount = 0;
                updateEarnedPoints();
            }
        });
        
        StackPane plusBtn = new StackPane();
        plusBtn.setStyle("-fx-background-color: #60905c; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        plusBtn.setPrefSize(70, 70);
        plusBtn.setMinSize(70, 70);
        plusBtn.setCursor(Cursor.HAND);
        Label pTxt = new Label("+");
        pTxt.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 40px; -fx-text-fill: white;");
        plusBtn.getChildren().add(pTxt);
        plusBtn.setOnMouseClicked(e -> {
            if (bottleCount < 100) {
                bottleCount++;
                updateBottleCount();
            }
        });
        
        ctrInputBox.getChildren().addAll(minusBtn, bottleInput, plusBtn);
        
        Label maxLbl = new Label("Max 100 bottles per submission");
        maxLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #a0a0a0;"); // BIGGER
        maxLbl.setMaxWidth(290); // Exact width of the input field
        maxLbl.setAlignment(Pos.CENTER); // Centered within the 290px width
        VBox.setMargin(maxLbl, new Insets(0, 0, 0, 100)); // 20 (container margin) + 70 (minus btn) + 10 (gap) = 100px
        
        VBox quickSelectContainer = new VBox(10);
        quickSelectContainer.setAlignment(Pos.CENTER_LEFT);
        
        Label qLbl = new Label("Quick select:");
        qLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-text-fill: #363636;");
        
        HBox quickSelectBtns = new HBox(10); // 10px spacing to fit exactly 290px
        quickSelectBtns.setAlignment(Pos.CENTER);
        quickSelectBtns.setMaxWidth(290); // Exact width of the input field
        VBox.setMargin(quickSelectBtns, new Insets(0, 0, 0, 100)); // 20 (container) + 70 (minus) + 10 (gap) = 100px
        quickSelectBtns.getChildren().addAll(
            createQuickBtn(5), createQuickBtn(10), createQuickBtn(15), createQuickBtn(20), createQuickBtn(25)
        );
        
        quickSelectContainer.getChildren().addAll(qLbl, quickSelectBtns);
        
        counterBox.getChildren().addAll(cLbl, ctrInputBox, maxLbl, quickSelectContainer);
        
        // Bottom Titles (Now Top Titles)
        VBox titleBox = new VBox(-15);
        Label title1 = new Label("Submit Bottles");
        title1.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 50px; -fx-text-fill: #363636;");
        Label title2 = new Label("Earn points and redeem amazing rewards!");
        title2.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 18px; -fx-text-fill: #60905c;");
        titleBox.getChildren().addAll(title1, title2);
        
        leftCol.getChildren().addAll(titleBox, dateBox, noteBox, counterBox);
        
        
        // --- RIGHT COLUMN ---
        VBox rightCol = new VBox(15); // Exactly 15px spacing between everything
        rightCol.setPrefWidth(500); // Widened to fit the massive layout
        rightCol.setAlignment(Pos.TOP_RIGHT);
        
        // Pills
        VBox pillsBox = new VBox(15);
        pillsBox.setPrefWidth(500); // Stretch to fill rightCol
        pillsBox.setAlignment(Pos.TOP_CENTER); // Perfectly center horizontally over Earned Points
        
        StackPane infoPill = new StackPane();
        infoPill.setStyle("-fx-background-color: #363636; -fx-background-radius: 20px; -fx-padding: 8 25; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        infoPill.setMaxWidth(300);
        Label iLbl = new Label("1 bottle = 0.5 points");
        iLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: white;");
        infoPill.getChildren().add(iLbl);
        
        StackPane cpPill = new StackPane();
        cpPill.setStyle("-fx-background-color: #363636; -fx-background-radius: 40px; -fx-padding: 10 15 10 25; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        cpPill.setMaxWidth(460); // Slightly shorter than the Earned Points block
        cpPill.setPrefWidth(460);
        HBox cpHBox = new HBox(10);
        cpHBox.setAlignment(Pos.CENTER_LEFT); // Align to the left side of the pill
        
        Label cpLbl = new Label("Current Points:");
        cpLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 22px; -fx-text-fill: white;");
        
        StackPane valBox = new StackPane();
        valBox.setStyle("-fx-background-color: white; -fx-background-radius: 30px; -fx-padding: 5 20; -fx-border-color: #363636; -fx-border-radius: 30px; -fx-border-width: 3px;");
        HBox.setHgrow(valBox, Priority.ALWAYS); // Stretch white box to fill remaining space
        valBox.setMinWidth(120);
        double initialPoints = DataStore.getStudentPoints(SessionManager.getCurrentStudentId());
        currentPointsLbl = new Label(String.format("%.1f", initialPoints)); // Mockup shows 300, no decimal
        currentPointsLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 32px; -fx-text-fill: #60905c;");
        valBox.getChildren().add(currentPointsLbl);
        
        cpHBox.getChildren().addAll(cpLbl, valBox);
        cpPill.getChildren().add(cpHBox);
        
        pillsBox.getChildren().addAll(infoPill, cpPill);
        
        // Earned Points Box
        StackPane earnedBox = new StackPane();
        earnedBox.setStyle("-fx-background-color: #E8E8E8; -fx-background-radius: 40px;");
        VBox.setVgrow(earnedBox, Priority.ALWAYS); // Expands vertically to fill available space close to Submit button
        
        VBox eContent = new VBox(0);
        eContent.setAlignment(Pos.CENTER);
        
        HBox eTop = new HBox();
        eTop.setAlignment(Pos.TOP_LEFT);
        eTop.setPadding(new Insets(20));
        
        VBox eLblBox = new VBox(-10);
        eLblBox.setPadding(new Insets(0, 0, 0, 20)); // Indented to visually match Current Points text position
        Label eLbl1 = new Label("Earned");
        eLbl1.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 48px; -fx-text-fill: #4a4a4a;");
        Label eLbl2 = new Label("Points:");
        eLbl2.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 48px; -fx-text-fill: #4a4a4a;");
        eLblBox.getChildren().addAll(eLbl1, eLbl2);
        
        Region sSpacer = new Region();
        HBox.setHgrow(sSpacer, Priority.ALWAYS);
        
        Node starIcon = getIcon("BOTTLE_STAR.png", 220); // Massively increased star size
        starIcon.setBlendMode(javafx.scene.effect.BlendMode.MULTIPLY); // Erases white background against the grey!
        eTop.getChildren().addAll(eLblBox, sSpacer, starIcon);
        
        earnedPointsLbl = new Label("0.0");
        earnedPointsLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 130px; -fx-text-fill: #4a4a4a;");
        
        Label ptsLbl = new Label("Points");
        ptsLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 28px; -fx-text-fill: #4a4a4a;");
        
        HBox bottomEarned = new HBox(15);
        bottomEarned.setAlignment(Pos.CENTER);
        bottomEarned.getChildren().addAll(ptsLbl);
        VBox.setMargin(bottomEarned, new Insets(-20, 0, 20, 0));
        
        eContent.getChildren().addAll(eTop, earnedPointsLbl, bottomEarned);
        earnedBox.getChildren().add(eContent);
        
        Region spacer2 = new Region();
        VBox.setVgrow(spacer2, Priority.ALWAYS);
        
        // Submit Button
        StackPane submitBtn = new StackPane();
        submitBtn.setId("submit_btn");
        submitBtn.setStyle("-fx-background-color: #91c354; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        submitBtn.setPrefSize(250, 70);
        submitBtn.setMaxSize(250, 70);
        submitBtn.setCursor(Cursor.HAND);
        Label subLbl = new Label("SUBMIT");
        subLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 28px; -fx-text-fill: white;");
        submitBtn.getChildren().add(subLbl);
        
        submitBtn.setOnMouseEntered(e -> submitBtn.setStyle("-fx-background-color: #9cd64f; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 30, 0, 0, 0);"));
        submitBtn.setOnMouseExited(e -> submitBtn.setStyle("-fx-background-color: #91c354; -fx-background-radius: 16px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);"));
        
        submitBtn.setOnMouseClicked(e -> {
            boolean isValid = true;
            
            // Validate Date
            if (dateField.getText() == null || dateField.getText().trim().isEmpty()) {
                dateInput.setStyle("-fx-background-color: white; -fx-border-color: red; -fx-border-radius: 16px; -fx-background-radius: 16px; -fx-padding: 8 15;");
                isValid = false;
            } else {
                dateInput.setStyle("-fx-background-color: white; -fx-border-color: #60905c; -fx-border-radius: 16px; -fx-background-radius: 16px; -fx-padding: 8 15;");
            }
            
            // Validate Type
            if (selectedBottleType == null) {
                for (int j = 0; j < 3; j++) {
                    typeBtns[j].setStyle("-fx-background-color: white; -fx-border-color: red; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-padding: 10 25; -fx-cursor: hand;");
                }
                isValid = false;
            }
            
            // Validate Bottles
            if (bottleCount <= 0) {
                bottleInput.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 40px; -fx-text-fill: #60905c; -fx-background-color: white; -fx-border-color: red; -fx-border-radius: 16px; -fx-background-radius: 16px;");
                isValid = false;
            } else {
                bottleInput.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 40px; -fx-text-fill: #60905c; -fx-background-color: white; -fx-border-color: #60905c; -fx-border-radius: 16px; -fx-background-radius: 16px;");
            }

            if (!isValid) {
                NotificationToast.show(view, NotificationToast.Type.TOP_LEFT, "Incomplete Inputs", "Please complete all required fields highlighted in red.", null);
                return;
            }
            
            if (bottleCount > 0) {
                double earned = bottleCount * 0.5;
                java.time.LocalDateTime dt = hiddenPicker.getValue().atStartOfDay();
                com.example.userprototype.db.DataStore.addTransaction(com.example.userprototype.db.SessionManager.getCurrentStudentId(), bottleCount, earned, "Plastic Bottle / " + selectedBottleType, dt.toString(), "Pending");
                com.example.userprototype.db.DataStore.addNotification(com.example.userprototype.db.SessionManager.getCurrentStudentId(), "Your bottle submission (" + bottleCount + " bottles) is Pending review.");
                NotificationToast.show(view, NotificationToast.Type.TOP_LEFT, "Submission Pending", "Bottle/s received! Points will be added once an admin verifies.", "Girl_Mascot.png");
                bottleCount = 0;
                updateBottleCount();
                dateField.clear();
                dateInput.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 16px; -fx-background-radius: 16px; -fx-padding: 8 15;");
                bottleInput.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 40px; -fx-text-fill: #60905c; -fx-background-color: white; -fx-border-color: #60905c; -fx-border-radius: 16px; -fx-background-radius: 16px;");
                hiddenPicker.setValue(null);
                selectedBottleType = null;
                for (int j = 0; j < 3; j++) {
                    typeBtns[j].setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-padding: 10 25; -fx-cursor: hand;");
                    ((Label) typeBtns[j].getChildren().get(0)).setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #363636;");
                }
            }
        });
        
        VBox submitBox = new VBox();
        submitBox.setAlignment(Pos.CENTER);
        submitBox.getChildren().add(submitBtn);
        
        rightCol.getChildren().addAll(pillsBox, earnedBox, submitBox);
        
        HBox.setHgrow(leftCol, Priority.ALWAYS);
        HBox.setHgrow(rightCol, Priority.ALWAYS);
        mainLayout.setAlignment(Pos.CENTER);
        
        mainLayout.getChildren().addAll(leftCol, rightCol);
        view.getChildren().add(mainLayout);
    }
    
    private void updateBottleCount() {
        if (!bottleInput.getText().equals(String.valueOf(bottleCount))) {
            bottleInput.setText(String.valueOf(bottleCount));
        }
        updateEarnedPoints();
    }
    
    private void updateEarnedPoints() {
        double points = bottleCount * 0.5;
        earnedPointsLbl.setText(String.format("%.1f", points));
    }
    private StackPane createQuickBtn(int amt) {
        StackPane btn = new StackPane();
        btn.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 16px; -fx-background-radius: 16px; -fx-min-width: 50px; -fx-min-height: 50px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);"); // Scaled down to fit exactly 5 blocks in 290px width
        btn.setCursor(Cursor.HAND);
        Label lbl = new Label(String.valueOf(amt));
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #363636;"); // Scaled down font
        btn.getChildren().add(lbl);
        
        btn.setOnMouseClicked(e -> {
            bottleCount = amt;
            updateBottleCount();
        });
        return btn;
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