package kfu.itis.maslennikov.squares_shooter.client.app;

import javafx.scene.Scene;
import javafx.stage.Stage;
import kfu.itis.maslennikov.squares_shooter.client.app.game.GameApplication;
import kfu.itis.maslennikov.squares_shooter.client.app.scene.ClientSetupScene;
import kfu.itis.maslennikov.squares_shooter.client.app.scene.LANMenuScene;
import kfu.itis.maslennikov.squares_shooter.client.app.scene.MainMenuScene;
import kfu.itis.maslennikov.squares_shooter.client.app.scene.ServerSetupScene;
import kfu.itis.maslennikov.squares_shooter.client.app.scene.lobby.NetworkLobbyScene;
import kfu.itis.maslennikov.squares_shooter.client.model.ConnectionConfig;

public class SceneManager {
    private static SceneManager instance;
    private Stage stage;

    private SceneManager() {}

    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    public void init(Stage stage) {
        this.stage = stage;
        stage.setTitle("Platformer Shooter");
    }

    public void showMainMenu() {
        MainMenuScene mainMenu = new MainMenuScene(this);
        Scene scene = mainMenu.createScene();
        stage.setScene(scene);
        stage.setTitle("Platformer Shooter - Main Menu");
        stage.show();
    }

    public void showLANMenu() {
        LANMenuScene lanMenu = new LANMenuScene(this);
        Scene scene = lanMenu.createScene();
        stage.setScene(scene);
        stage.setTitle("Platformer Shooter - LAN Game");
    }

    public void showNetworkLobby() {
        NetworkLobbyScene networkLobby = new NetworkLobbyScene(this);
        Scene scene = networkLobby.createScene();
        stage.setScene(scene);
        stage.setTitle("Platformer Shooter - Network Lobby");
    }

    public void showServerSetup() {
        ServerSetupScene serverSetup = new ServerSetupScene(this);
        Scene scene = serverSetup.createScene();
        stage.setScene(scene);
        stage.setTitle("Platformer Shooter - Server Setup");
    }

    public void showClientSetup() {
        ClientSetupScene clientSetup = new ClientSetupScene(this);
        Scene scene = clientSetup.createScene();
        stage.setScene(scene);
        stage.setTitle("Platformer Shooter - Join Server");
    }

    public void startGame(ConnectionConfig config) {
        GameApplication game = new GameApplication(config, this);
        game.start(stage);
    }

    public Stage getPrimaryStage() {
        return stage;
    }
}
