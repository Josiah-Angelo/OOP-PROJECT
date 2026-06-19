package com.example.userprototype;
import com.example.userprototype.views.LoadingView;
import javafx.application.Application;
import javafx.stage.Stage;

public class TestLoadingView extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            com.example.userprototype.db.DataStore.initialize();
            com.example.userprototype.db.SessionManager.rememberSession("admin", "0502405");
            com.example.userprototype.MainController mc = new com.example.userprototype.MainController(primaryStage);
            new LoadingView(mc);
            System.out.println("LoadingView started...");
        } catch (Throwable e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
    public static void main(String[] args) {
        launch(args);
    }
}
