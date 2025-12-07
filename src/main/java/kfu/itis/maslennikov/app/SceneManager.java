package kfu.itis.maslennikov.app;

import javafx.application.Platform;
import javafx.stage.Stage;
import kfu.itis.maslennikov.app.scene.ClientSetupScene;
import kfu.itis.maslennikov.app.scene.MainMenuScene;
import kfu.itis.maslennikov.app.scene.ServerSetupScene;
import kfu.itis.maslennikov.model.ConnectionConfig;

public class SceneManager {
    private static SceneManager instance;
    private Stage primaryStage;
    
    private GameApplication currentGameApp;
    
    private SceneManager() {}

    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    public void init(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setTitle("Squares");
        primaryStage.setOnCloseRequest(e -> {
            cleanup();
            Platform.exit();
        });
    }

    private void setDefaultCloseHandler() {
        primaryStage.setOnCloseRequest(e -> {
            cleanup();
            Platform.exit();
        });
    }

    public void showMainMenu() {
        cleanup();
        setDefaultCloseHandler();
        MainMenuScene mainMenu = new MainMenuScene(this);
        primaryStage.setScene(mainMenu.getScene());
        primaryStage.setTitle("Squares - Main Menu");
        primaryStage.show();
    }

    public void showServerSetup() {
        setDefaultCloseHandler();
        ServerSetupScene serverSetup = new ServerSetupScene(this);
        primaryStage.setScene(serverSetup.getScene());
        primaryStage.setTitle("Server Setup");
        primaryStage.show();
    }

    public void showClientSetup() {
        setDefaultCloseHandler();
        ClientSetupScene clientSetup = new ClientSetupScene(this);
        primaryStage.setScene(clientSetup.getScene());
        primaryStage.setTitle("Connect to Server");
        primaryStage.show();
    }

    public void startGame(ConnectionConfig config) {
        cleanup();
        currentGameApp = new GameApplication(config, this);
        currentGameApp.start(primaryStage);
    }

    private void cleanup() {
        if (currentGameApp != null) {
            currentGameApp.cleanup();
            currentGameApp = null;
        }
    }
    
    public Stage getPrimaryStage() {
        return primaryStage;
    }
}
