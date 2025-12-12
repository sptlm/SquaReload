package kfu.itis.maslennikov.squares_shooter.client.app.scene;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import kfu.itis.maslennikov.squares_shooter.client.app.SceneManager;

public class LANMenuScene {
    private final SceneManager sceneManager;

    public LANMenuScene(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    public Scene createScene() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        Label titleLabel = new Label("LAN Game");
        titleLabel.setFont(Font.font(28));

        Button hostButton = new Button("Host Server");
        hostButton.setPrefWidth(200);
        hostButton.setOnAction(e -> sceneManager.showServerSetup());

        Button joinButton = new Button("Join Server");
        joinButton.setPrefWidth(200);
        joinButton.setOnAction(e -> sceneManager.showClientSetup());

        Button backButton = new Button("Back to Menu");
        backButton.setPrefWidth(200);
        backButton.setOnAction(e -> sceneManager.showMainMenu());

        root.getChildren().addAll(titleLabel, hostButton, joinButton, backButton);

        return new Scene(root, 400, 400);
    }
}
