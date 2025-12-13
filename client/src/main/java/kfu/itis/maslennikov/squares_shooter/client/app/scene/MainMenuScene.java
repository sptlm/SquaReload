package kfu.itis.maslennikov.squares_shooter.client.app.scene;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import kfu.itis.maslennikov.squares_shooter.client.app.SceneManager;

public class MainMenuScene {
    private Scene scene;
    private SceneManager sceneManager;

    public MainMenuScene(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        createScene();
    }

    public Scene createScene() {
        Label titleLabel = new Label("SQUARES");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        // Кнопка для игры по сети (через центральный сервер)
        Button networkButton = new Button("Network Game");
        networkButton.setPrefWidth(200);
        networkButton.setOnAction(e -> sceneManager.showNetworkLobby());

        // Кнопка для игры по локальной сети (старый способ)
        Button lanButton = new Button("LAN Game");
        lanButton.setPrefWidth(200);
        lanButton.setOnAction(e -> sceneManager.showLANMenu());

        Button exitButton = new Button("Exit");
        exitButton.setPrefWidth(200);
        exitButton.setOnAction(e -> sceneManager.getPrimaryStage().close());

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(50));
        layout.getChildren().addAll(titleLabel, networkButton, lanButton, exitButton);

        return new Scene(layout, 400, 400);
    }

    public Scene getScene() {
        return scene;
    }
}
