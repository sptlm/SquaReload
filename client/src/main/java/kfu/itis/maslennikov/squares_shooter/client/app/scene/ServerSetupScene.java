package kfu.itis.maslennikov.squares_shooter.client.app.scene;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import kfu.itis.maslennikov.squares_shooter.client.app.SceneManager;
import kfu.itis.maslennikov.squares_shooter.client.model.ConnectionConfig;
import kfu.itis.maslennikov.squares_shooter.client.server.GameServer;

public class ServerSetupScene {
    private Scene scene;
    private SceneManager sceneManager;

    public ServerSetupScene(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        createScene();
    }

    public Scene createScene() {
        Label titleLabel = new Label("Server Setup");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label portLabel = new Label("Port:");
        TextField portField = new TextField("55555");
        portField.setMaxWidth(200);

        Label cyclesLabel = new Label("Number of Game Cycles:");
        Spinner<Integer> cyclesSpinner = new Spinner<>(1, 99, 3);
        cyclesSpinner.setMaxWidth(200);
        cyclesSpinner.setEditable(true);

        Label roundsLabel = new Label("Rounds per Cycle:");
        Spinner<Integer> roundsSpinner = new Spinner<>(1, 10, 2);
        roundsSpinner.setMaxWidth(200);
        roundsSpinner.setEditable(true);

        Label powerupsLabel = new Label("Powerups per Cycle:");
        Spinner<Integer> powerupsSpinner = new Spinner<>(1, 10, 5);
        powerupsSpinner.setMaxWidth(200);
        powerupsSpinner.setEditable(true);

        Button startButton = new Button("Start Server & Play");
        startButton.setPrefWidth(200);

        Button backButton = new Button("Back to Menu");
        backButton.setPrefWidth(200);

        startButton.setOnAction(e -> {
            try {
                int port = Integer.parseInt(portField.getText());
                int cycles = cyclesSpinner.getValue();
                int roundsPerCycle = roundsSpinner.getValue();
                int powerupsPerCycle = powerupsSpinner.getValue();

                GameServer server = new GameServer(port, cycles, roundsPerCycle, powerupsPerCycle);

                Thread serverThread = new Thread(() -> server.start());
                serverThread.setDaemon(true);
                serverThread.start();

                try {
                    Thread.sleep(500);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }

                ConnectionConfig config = new ConnectionConfig("localhost", port);
                sceneManager.startGame(config);

            } catch (NumberFormatException ex) {
                showAlert("Error", "Invalid port number!");
            }
        });

        backButton.setOnAction(e -> sceneManager.showMainMenu());

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.getChildren()
                .addAll(
                        titleLabel,
                        portLabel,
                        portField,
                        cyclesLabel,
                        cyclesSpinner,
                        roundsLabel,
                        roundsSpinner,
                        powerupsLabel,
                        powerupsSpinner,
                        startButton,
                        backButton);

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
