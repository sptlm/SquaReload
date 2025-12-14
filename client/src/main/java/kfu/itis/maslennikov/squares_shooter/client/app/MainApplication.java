package kfu.itis.maslennikov.squares_shooter.client.app;

import javafx.application.Application;
import javafx.stage.Stage;

public class MainApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.init(primaryStage);

        sceneManager.showMainMenu();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
