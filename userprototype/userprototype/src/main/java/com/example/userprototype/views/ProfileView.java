package com.example.userprototype.views;

import com.example.userprototype.MainController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.io.InputStream;

public class ProfileView implements com.example.userprototype.MainController.UnsavedChangesProvider {

    private MainController mainController;
    private StackPane view;
    private boolean isEditing = false;
    private String courseStr = "";
    private String emailStr = "";
    private boolean isDataLoaded = false;
    private String pendingBase64Image = null;

    public ProfileView(MainController mainController) {
        this.mainController = mainController;
        buildView();
    }

    public Node getView() {
        return view;
    }

    @Override
    public boolean hasUnsavedChanges() {
        return isEditing;
    }

    private void buildView() {
        if (view == null) {
            view = new StackPane();
            view.setStyle("-fx-background-color: white; -fx-background-radius: 24px;");
        } else {
            view.getChildren().clear();
        }
        
        VBox mainLayout = new VBox(30);
        mainLayout.setPadding(new Insets(40, 60, 40, 60));
        
        // Header
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label title = new Label("Profile");
        title.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 50px; -fx-text-fill: #363636;");
        
        header.getChildren().addAll(title);
        
        HBox contentBox = new HBox(80);
        contentBox.setAlignment(Pos.TOP_LEFT);
        contentBox.setPadding(new Insets(20, 0, 0, 0));
        
        // Left Column (Avatar)
        VBox leftCol = new VBox();
        leftCol.setAlignment(Pos.TOP_CENTER);
        
        String myId = com.example.userprototype.db.SessionManager.getCurrentStudentId();
        com.example.userprototype.db.DataStore.Student myStudent = com.example.userprototype.db.DataStore.getStudent(myId);
        
        if (!isDataLoaded && myStudent != null) {
            courseStr = myStudent.course;
            emailStr = myStudent.email;
            isDataLoaded = true;
        }

        StackPane avatarBox = new StackPane();
        avatarBox.setStyle("-fx-background-color: #f4f4f4; -fx-background-radius: 20px;");
        avatarBox.setPrefSize(260, 260);
        avatarBox.setMaxSize(260, 260);
        avatarBox.setMinSize(260, 260);

        String currentB64 = pendingBase64Image != null ? pendingBase64Image : (myStudent != null ? myStudent.profilePicture : null);
        if (currentB64 != null && !currentB64.isEmpty()) {
            try {
                byte[] decodedBytes = java.util.Base64.getDecoder().decode(currentB64);
                Image img = new Image(new java.io.ByteArrayInputStream(decodedBytes));
                
                javafx.scene.layout.Region imgRegion = new javafx.scene.layout.Region();
                imgRegion.setPrefSize(260, 260);
                imgRegion.setMinSize(260, 260);
                imgRegion.setMaxSize(260, 260);
                
                javafx.scene.layout.BackgroundImage bgImg = new javafx.scene.layout.BackgroundImage(
                    img,
                    javafx.scene.layout.BackgroundRepeat.NO_REPEAT,
                    javafx.scene.layout.BackgroundRepeat.NO_REPEAT,
                    javafx.scene.layout.BackgroundPosition.CENTER,
                    new javafx.scene.layout.BackgroundSize(260, 260, false, false, false, true)
                );
                imgRegion.setBackground(new javafx.scene.layout.Background(bgImg));

                // Rounded box clipping
                javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(260, 260);
                clip.setArcWidth(40);
                clip.setArcHeight(40);
                imgRegion.setClip(clip);
                
                avatarBox.getChildren().add(imgRegion);
            } catch (Exception ex) {
                avatarBox.getChildren().add(getIcon("students.png", 140));
            }
        } else {
            avatarBox.getChildren().add(getIcon("students.png", 140));
        }

        if (isEditing) {
            avatarBox.setCursor(Cursor.HAND);
            Label editOverlay = new Label("Click to Change");
            editOverlay.setStyle("-fx-background-color: rgba(0,0,0,0.5); -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-padding: 5 10; -fx-background-radius: 10;");
            StackPane.setAlignment(editOverlay, Pos.BOTTOM_CENTER);
            StackPane.setMargin(editOverlay, new Insets(0, 0, 10, 0));
            avatarBox.getChildren().add(editOverlay);

            avatarBox.setOnMouseClicked(e -> {
                javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
                fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
                java.io.File file = fc.showOpenDialog(avatarBox.getScene().getWindow());
                if (file != null) {
                    try {
                        Image originalImage = new Image(file.toURI().toString());
                        new ImageCropperPopup(originalImage, base64 -> {
                            pendingBase64Image = base64;
                            buildView(); // Re-render to show new image
                        });
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });
        }
        
        leftCol.getChildren().add(avatarBox);
        
        // Right Column (Details)
        VBox rightCol = new VBox(30);
        HBox.setHgrow(rightCol, Priority.ALWAYS);
        
        VBox nameBox = new VBox(5);
        Label nameLbl = new Label(myStudent != null ? myStudent.name : "Juan Dela Cruz");
        nameLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 32px; -fx-text-fill: #363636;");
        Label idLbl = new Label("ID: " + myId);
        idLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 16px; -fx-text-fill: #5f5f5f;");
        nameBox.getChildren().addAll(nameLbl, idLbl);
        
        VBox detailsBox = new VBox();
        
        javafx.scene.control.TextField courseTf = new javafx.scene.control.TextField(courseStr);
        javafx.scene.control.TextField emailTf = new javafx.scene.control.TextField(emailStr);
        String tfStyle = "-fx-background-color: transparent; -fx-border-color: #cccccc; -fx-border-radius: 8px; -fx-font-family: 'Poppins'; -fx-padding: 5 10;";
        courseTf.setStyle(tfStyle);
        emailTf.setStyle(tfStyle);
        
        detailsBox.getChildren().add(createDetailRow("Course / Section", courseStr, false, isEditing ? courseTf : null));
        detailsBox.getChildren().add(createDetailRow("Email", emailStr, false, isEditing ? emailTf : null));
        String memberSinceStr = "Unknown";
        if (myStudent != null && myStudent.createdAt != null) {
            try {
                // In SQLite, it might be returned as an ISO string or just a timestamp string. Let's try ISO first.
                java.time.LocalDateTime dt = java.time.LocalDateTime.parse(myStudent.createdAt.replace(" ", "T"));
                memberSinceStr = dt.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy"));
            } catch (Exception e) {
                // If parsing fails, just use the raw string, up to the space if there's time
                memberSinceStr = myStudent.createdAt.split(" ")[0];
            }
        }
        detailsBox.getChildren().add(createDetailRow("Member Since", memberSinceStr, false, null));
        double points = com.example.userprototype.db.DataStore.getStudentPoints(myId);
        detailsBox.getChildren().add(createDetailRow("Total Points", String.format("%.1f", points), true, null));
        
        StackPane editBtn = new StackPane();
        editBtn.setStyle("-fx-background-color: #6a9e59; -fx-background-radius: 8px; -fx-padding: 12 80; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);");
        editBtn.setCursor(Cursor.HAND);
        Label eLbl = new Label(isEditing ? "Save changes" : "Edit Profile");
        eLbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: white;");
        editBtn.getChildren().add(eLbl);
        editBtn.setOnMouseEntered(e -> editBtn.setStyle("-fx-background-color: #79b367; -fx-background-radius: 8px; -fx-padding: 12 80; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 30, 0, 0, 0);"));
        editBtn.setOnMouseExited(e -> editBtn.setStyle("-fx-background-color: #6a9e59; -fx-background-radius: 8px; -fx-padding: 12 80; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 20, 0, 0, 0);"));
        editBtn.setOnMouseClicked(e -> {
            if (isEditing) {
                com.example.userprototype.components.CustomAlert confirmAlert = new com.example.userprototype.components.CustomAlert(
                    com.example.userprototype.components.CustomAlert.Type.CONFIRMATION,
                    "Save Changes?",
                    "Are you sure you want to update your profile details?"
                );
                
                if (confirmAlert.showAndWait()) {
                    courseStr = courseTf.getText();
                    emailStr = emailTf.getText();
                    if (pendingBase64Image != null) {
                        com.example.userprototype.db.DataStore.updateStudentProfilePicture(myId, pendingBase64Image);
                    }
                    com.example.userprototype.components.AlertPopup.showSuccess((javafx.stage.Stage) view.getScene().getWindow(), "Successfully updated your profile!");
                    isEditing = false;
                    buildView();
                }
            } else {
                pendingBase64Image = myStudent != null ? myStudent.profilePicture : null;
                isEditing = true;
                buildView();
            }
        });
        
        HBox btnBox = new HBox(editBtn);
        btnBox.setAlignment(Pos.CENTER);
        VBox.setMargin(btnBox, new Insets(20, 0, 0, 0));
        
        rightCol.getChildren().addAll(nameBox, detailsBox, btnBox);
        
        contentBox.getChildren().addAll(leftCol, rightCol);
        
        mainLayout.getChildren().addAll(header, contentBox);
        view.getChildren().add(mainLayout);
    }
    
    private HBox createDetailRow(String label, String value, boolean isPoints, javafx.scene.control.TextField editor) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-border-color: transparent transparent #cccccc transparent; -fx-border-width: 0 0 1 0; -fx-padding: 15 0;");
        
        Label lbl = new Label(label);
        lbl.setPrefWidth(250);
        lbl.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #363636;");
        
        Node valNode;
        if (editor != null) {
            valNode = editor;
        } else {
            Label val = new Label(value);
            if (isPoints) {
                val.setStyle("-fx-font-family: 'Poppins'; -fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #60905c;");
            } else {
                val.setStyle("-fx-font-family: 'Poppins'; -fx-font-size: 15px; -fx-text-fill: #5f5f5f;");
            }
            valNode = val;
        }
        
        row.getChildren().addAll(lbl, valNode);
        return row;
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
            placeholder.setStyle("-fx-background-color: #cccccc; -fx-background-radius: 8px;");
            placeholder.setPrefSize(s, s);
            return placeholder;
        }
    }
}
