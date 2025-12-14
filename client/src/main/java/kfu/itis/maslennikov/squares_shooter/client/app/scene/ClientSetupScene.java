package kfu.itis.maslennikov.squares_shooter.client.app.scene;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import kfu.itis.maslennikov.squares_shooter.client.app.SceneManager;
import kfu.itis.maslennikov.squares_shooter.client.model.ConnectionConfig;

public class ClientSetupScene {
    private Scene scene;
    private SceneManager sceneManager;

    public ClientSetupScene(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        createScene();
    }

    public Scene createScene() {
        Label titleLabel = new Label("Connect to Server");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label hostLabel = new Label("Server IP:");
        TextField hostField = new TextField("localhost");
        hostField.setMaxWidth(200);

        Label portLabel = new Label("Port:");
        TextField portField = new TextField("55555");
        portField.setMaxWidth(200);

        Button connectButton = new Button("Connect");
        connectButton.setPrefWidth(200);
        Button backButton = new Button("Back to Menu");
        backButton.setPrefWidth(200);

        connectButton.setOnAction(e -> {
            try {
                String host = hostField.getText();
                int port = Integer.parseInt(portField.getText());

                ConnectionConfig config = new ConnectionConfig(host, port);
                sceneManager.startGame(config);

            } catch (NumberFormatException ex) {
                showAlert("Error", "Invalid port number!");
            }
        });

        backButton.setOnAction(e -> sceneManager.showMainMenu());

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.getChildren().addAll(titleLabel, hostLabel, hostField, portLabel, portField, connectButton, backButton);

        return new Scene(layout, 400, 400);
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.show();
    }

    public Scene getScene() {
        return scene;
    }
}
