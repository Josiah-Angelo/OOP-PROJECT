package com.example.userprototype;
import com.example.userprototype.views.LoadingView;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

public class TestLoadingView2 extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            com.example.userprototype.db.DataStore.initialize();
            com.example.userprototype.db.SessionManager.rememberSession("admin", "0502405");
            com.example.userprototype.MainController mc = new com.example.userprototype.MainController(primaryStage);
            new LoadingView(mc);
            System.out.println("LoadingView started...");
            
            PauseTransition pt = new PauseTransition(Duration.seconds(4));
            pt.setOnFinished(e -> {
                System.out.println("4 seconds passed. Exiting...");
                System.exit(0);
            });
            pt.play();
        } catch (Throwable e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
    public static void main(String[] args) {
        launch(args);
    }
}
