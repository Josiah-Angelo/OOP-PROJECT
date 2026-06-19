package com.example.prototype;

import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LoginScreen extends Application {

    // Palette Configuration Matching Reference Layout Assets
    private static final String CANVAS_BG  = "#232323";
    private static final String INNER_CARD = "#FFFFFF";
    private static final String DARK_TEXT  = "#363636"; // Custom Black
    private static final String GREEN_TEXT = "#60915c"; // Custom Green
    private static final String MUTED_GRAY = "#777777";

    private String loginMethod = "mobile";
    private Stage  primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setResizable(false);

        StackPane outerCanvas = new StackPane();
        outerCanvas.setPadding(new Insets(10, 14, 14, 14));
        outerCanvas.setStyle("-fx-background-color: " + CANVAS_BG + ";");

        VBox innerCard = buildCard();
        outerCanvas.getChildren().add(innerCard);

        // Transition Animation Sequence
        innerCard.setOpacity(0.0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(350), innerCard);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        Scene scene = new Scene(outerCanvas, 1020, 700);
        stage.setTitle("EcoBottle — Join Us");
        stage.setScene(scene);
        stage.show();
        fadeIn.play();
    }

    // =========================================================================
    //  CARD STRUCTURE ASSEMBLY
    // =========================================================================
    private VBox buildCard() {
        VBox card = new VBox(0);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: " + INNER_CARD + "; -fx-background-radius: 32;");

        Region topSpacer = new Region(); VBox.setVgrow(topSpacer, Priority.ALWAYS);

        // Section 1: Typographic Brand Title Component
        HBox heroBox = buildHeroBox();
        VBox.setMargin(heroBox, new Insets(0, 0, -44, 0));

        // Font: Poppins, Size: 18px
        Label sub = new Label("Together We Can Make Everything Better.");
        sub.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 18px; -fx-text-fill: " + DARK_TEXT + ";");
        VBox.setMargin(sub, new Insets(0, 0, 36, 0));

        // Section 2: Interactive Access Mode Selectors
        // Font: Poppins, Size: 15px
        Label selectLabel = new Label("Select login method");
        selectLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: " + DARK_TEXT + ";");

        HBox toggleRow = buildToggleRow(card);
        VBox.setMargin(toggleRow, new Insets(8, 0, 30, 0));

        // Font: Poppins, Size: 15px
        Label hintLabel = new Label("Use your mobile number to login/register");
        hintLabel.setId("hintLabel");
        hintLabel.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: " + MUTED_GRAY + ";");

        // Section 3: Navigation Control Action Flow
        Button nextBtn = buildNextButton();
        VBox.setMargin(nextBtn, new Insets(10, 0, 24, 0));

        // Section 4: Bottom Workspace Branding Group
        VBox bottomCompositeRow = buildBottomCompositeRow();

        Region bottomSpacer = new Region(); VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        card.getChildren().addAll(
                topSpacer, heroBox, sub, selectLabel,
                toggleRow, hintLabel, nextBtn, bottomCompositeRow, bottomSpacer
        );
        return card;
    }

    // =========================================================================
    //  HERO TITLE DISPLAY WITH INTEGRATED LEAF OVER THE i DOT POSITION
    // =========================================================================
    private HBox buildHeroBox() {
        HBox textLayoutRow = new HBox(-2);
        textLayoutRow.setAlignment(Pos.BOTTOM_CENTER);

        // Left Segment: "Jo" (Font: Poppins, Size: 130px)
        Label leadingText = new Label("Jo");
        leadingText.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 130px; -fx-font-weight: bold; -fx-text-fill: " + DARK_TEXT + ";");

        // Center Segment: Custom Leaf Graphic scaling to seamlessly mask/substitute the "i" dot component
        ImageView logoLeafGraphic = getIconImageView("leaflogo.png", 85);

        // Custom modified letter base (Font: Poppins, Size: 130px)
        Label letterIBase = new Label("ı");
        letterIBase.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 130px; -fx-font-weight: bold; -fx-text-fill: " + DARK_TEXT + ";");

        // Maintained VBox(-80) layout structure with alignment updated to Pos.BOTTOM_CENTER
        VBox combinedIStack = new VBox(-80);
        combinedIStack.setAlignment(Pos.BOTTOM_CENTER);
        combinedIStack.getChildren().addAll(logoLeafGraphic, letterIBase);

        // Right Segment: "n Us!" (Font: Poppins, Size: 130px)
        Label trailingLetters = new Label("n Us!");
        trailingLetters.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 130px; -fx-font-weight: bold; -fx-text-fill: " + DARK_TEXT + ";");

        textLayoutRow.getChildren().addAll(leadingText, combinedIStack, trailingLetters);
        return textLayoutRow;
    }

    // =========================================================================
    //  PILL ACCESS SELECTION TOGGLE COMPONENT (FUNCTIONALITY MAINTAINED)
    // =========================================================================
    private HBox buildToggleRow(VBox card) {
        HBox row = new HBox(0);
        row.setAlignment(Pos.CENTER);
        row.setMaxWidth(360);
        row.setStyle("-fx-background-color: #E2E2E0; -fx-background-radius: 14; -fx-padding: 4;");

        Button mBtn = new Button("Mobile Number");
        Button sBtn = new Button("Student ID");

        mBtn.setPrefSize(176, 44);
        sBtn.setPrefSize(176, 44);
        mBtn.setCursor(Cursor.HAND);
        sBtn.setCursor(Cursor.HAND);

        styleToggle(mBtn, true);
        styleToggle(sBtn, false);

        mBtn.setOnAction(e -> {
            loginMethod = "mobile";
            styleToggle(mBtn, true);
            styleToggle(sBtn, false);
            updateHint(card, "Use your registered mobile number to login/register");
        });
        sBtn.setOnAction(e -> {
            loginMethod = "student";
            styleToggle(sBtn, true);
            styleToggle(mBtn, false);
            updateHint(card, "Use your student ID to login/register");
        });

        row.getChildren().addAll(mBtn, sBtn);
        return row;
    }

    private void styleToggle(Button b, boolean active) {
        if (active) {
            b.setStyle("-fx-background-color: " + GREEN_TEXT + "; -fx-background-radius: 10; -fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        } else {
            b.setStyle("-fx-background-color: transparent; -fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: " + MUTED_GRAY + ";");
        }
    }

    private void updateHint(VBox card, String text) {
        for (javafx.scene.Node n : card.getChildren()) {
            if (n instanceof Label && "hintLabel".equals(n.getId())) {
                ((Label) n).setText(text);
                break;
            }
        }
    }

    // =========================================================================
    //  ROUTING NEXT STEP INTERFACE CONTROLLER (FUNCTIONALITY MAINTAINED)
    // =========================================================================
    private Button buildNextButton() {
        Button btn = new Button("Next");
        btn.setPrefSize(250, 46);
        btn.setCursor(Cursor.HAND);

        String base  = "-fx-background-color: " + GREEN_TEXT + "; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: white;";
        String hover = "-fx-background-color: #4b7348; -fx-background-radius: 20; -fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: white;";

        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e  -> btn.setStyle(base));

        btn.setOnAction(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), btn);
            st.setToX(0.96); st.setToY(0.96); st.setAutoReverse(true); st.setCycleCount(2);
            st.setOnFinished(ev -> {
                if ("student".equals(loginMethod)) {
                    StudentLoginScreen next = new StudentLoginScreen(primaryStage);
                    next.show();
                } else {
                    MobileLoginScreen next = new MobileLoginScreen(primaryStage);
                    next.show();
                }
            });
            st.play();
        });
        return btn;
    }

    // =========================================================================
    //  FOOTER ACTIONS WITH ENLARGED VISUAL SIDE BOTTLE GRAPHIC
    // =========================================================================
    private VBox buildBottomCompositeRow() {
        VBox compositeLayout = new VBox(8);
        compositeLayout.setAlignment(Pos.CENTER);

        ImageView sideBottleView = getIconImageView("sidebottle.png", 80);

        Label noAcc = new Label("Don't have an account? ");
        noAcc.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: " + MUTED_GRAY + ";");

        Label link = new Label("Create Account");
        link.setCursor(Cursor.HAND);
        String ls = "-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_TEXT + ";";
        String lh = "-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_TEXT + "; -fx-underline: true;";
        link.setStyle(ls);
        link.setOnMouseEntered(e -> link.setStyle(lh));
        link.setOnMouseExited(e  -> link.setStyle(ls));

        link.setOnMouseClicked(e -> {
            CreateAccountScreen ca = new CreateAccountScreen(primaryStage);
            ca.show();
        });

        HBox textRow = new HBox(0);
        textRow.setAlignment(Pos.CENTER);
        textRow.getChildren().addAll(noAcc, link);

        compositeLayout.getChildren().addAll(sideBottleView, textRow);
        return compositeLayout;
    }

    // =========================================================================
    //  RESOURCE LOADER PIPELINE
    // =========================================================================
    private ImageView getIconImageView(String name, double size) {
        try {
            String path = getClass().getResource("/com/example/prototype/icons/" + name).toExternalForm();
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

    public static void main(String[] args) { launch(args); }
}