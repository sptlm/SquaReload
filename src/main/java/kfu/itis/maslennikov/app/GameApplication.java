package kfu.itis.maslennikov.app;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import kfu.itis.maslennikov.client.GameClient;
import kfu.itis.maslennikov.model.ClientGameState;
import kfu.itis.maslennikov.model.ConnectionConfig;
import kfu.itis.maslennikov.model.entity.PlatformTile;
import kfu.itis.maslennikov.protocol.MessageType;

import java.util.HashSet;
import java.util.Set;

public class GameApplication {
    private ConnectionConfig connectionConfig;
    private SceneManager sceneManager;
    private GameClient gameClient;
    private int myPlayerId = -1;
    private ClientGameState gameState;

    // UI компоненты
    private Stage stage;
    private ResizableCanvas canvas;
    private GraphicsContext gc;
    private Label statusLabel;
    private Label healthLabel;
    private Label scoreLabel;
    private Label roundScoreLabel; // счёт в текущем цикле
    private VBox infoPanel;

    // Счетчик побед по циклам и раундам
    private int myCycleWins = 0;
    private int opponentCycleWins = 0;
    private int myRoundWins = 0;
    private int opponentRoundWins = 0;
    private int roundsToWin = 2;

    private Set<KeyCode> pressedKeys = new HashSet<>();

    // Для стрельбы
    private boolean isShooting = false;
    private double lastMouseX = 400;
    private double lastMouseY = 300;

    // Для остановки игрового цикла
    private AnimationTimer gameLoop;

    public GameApplication(ConnectionConfig config, SceneManager sceneManager) {
        this.connectionConfig = config;
        this.sceneManager = sceneManager;
        this.gameClient = new GameClient(this);
        this.gameState = new ClientGameState();
    }

    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Platformer Shooter");

        BorderPane root = new BorderPane();

        // Используем ResizableCanvas вместо обычного Canvas
        canvas = new ResizableCanvas();
        gc = canvas.getGraphicsContext2D();
        canvas.setFocusTraversable(true);

        infoPanel = createInfoPanel();
        root.setCenter(canvas);
        root.setTop(infoPanel);

        Scene scene = new Scene(root, 1920, 1080);

        // Привязываем размер canvas к размеру сцены
        canvas.widthProperty().bind(scene.widthProperty());
        canvas.heightProperty().bind(scene.heightProperty().subtract(infoPanel.heightProperty()));

        setupInputHandlers(scene);
        stage.setScene(scene);
        stage.show();
        canvas.requestFocus();

        stage.setOnCloseRequest(e -> {
            e.consume(); // Отменяет стандартное закрытие окна
            cleanup();
            sceneManager.showMainMenu();
        });

        startRenderLoop();

        // Подключаемся к серверу
        gameClient.start(connectionConfig.host(), connectionConfig.port());
    }

    private VBox createInfoPanel() {
        VBox infoPanel = new VBox(10);
        infoPanel.setAlignment(Pos.CENTER);
        infoPanel.setStyle("-fx-background-color: #333; -fx-padding: 10;");

        statusLabel = new Label("Connecting...");
        statusLabel.setTextFill(Color.WHITE);
        statusLabel.setFont(Font.font(16));

        healthLabel = new Label("Health: 100");
        healthLabel.setTextFill(Color.WHITE);

        scoreLabel = new Label("Cycles won: 0 - 0");
        scoreLabel.setTextFill(Color.WHITE);

        roundScoreLabel = new Label("Current cycle: 0/2");
        roundScoreLabel.setTextFill(Color.YELLOW);
        roundScoreLabel.setFont(Font.font(14));

        Label controlsLabel = new Label("Controls: A/D - Move, W - Jump, Mouse - Aim/Shoot");
        controlsLabel.setTextFill(Color.LIGHTGRAY);
        controlsLabel.setFont(Font.font(12));

        infoPanel.getChildren().addAll(statusLabel, healthLabel, scoreLabel, roundScoreLabel, controlsLabel);
        return infoPanel;
    }

    private void setupInputHandlers(Scene scene) {
        scene.setOnKeyPressed(e -> pressedKeys.add(e.getCode()));
        scene.setOnKeyReleased(e -> pressedKeys.remove(e.getCode()));

        canvas.setOnMousePressed(e -> {
            isShooting = true;
            lastMouseX = e.getX();
            lastMouseY = e.getY();
        });

        canvas.setOnMouseReleased(e -> isShooting = false);

        canvas.setOnMouseMoved(e -> {
            lastMouseX = e.getX();
            lastMouseY = e.getY();
        });

        canvas.setOnMouseDragged(e -> {
            lastMouseX = e.getX();
            lastMouseY = e.getY();
        });
    }

    private void handleInput() {
        boolean left = pressedKeys.contains(KeyCode.A);
        boolean right = pressedKeys.contains(KeyCode.D);
        boolean jump = pressedKeys.contains(KeyCode.W);

        if (left && !right) {
            gameClient.send(MessageType.MOVE, "LEFT");
        } else if (right && !left) {
            gameClient.send(MessageType.MOVE, "RIGHT");
        } else {
            gameClient.send(MessageType.MOVE, "STOP");
        }

        if (jump) {
            gameClient.send(MessageType.JUMP);
        }

        if (isShooting) {
            gameClient.send(MessageType.SHOOT, lastMouseX + "," + lastMouseY);
        }
    }

    private void handleNewCycle(String data) {
        String[] cycleData = data.split(":");
        int cycleNum = Integer.parseInt(cycleData[0]);
        String map = cycleData[1];

        if (cycleData.length > 2) {
            roundsToWin = Integer.parseInt(cycleData[2]);
        }

        // Сбрасываем счёт раундов в новом цикле
        myRoundWins = 0;
        opponentRoundWins = 0;

        statusLabel.setText("Cycle " + cycleNum + " - Map: " + map);
        updateScoreLabel();
        updateRoundScoreLabel();
    }
    
    private void handleCycleEnd(String data) {
        int cycleWinner = Integer.parseInt(data);
        
        if (cycleWinner == myPlayerId) {
            myCycleWins++;
        } else {
            opponentCycleWins++;
        }
        
        String cycleText = (cycleWinner == myPlayerId) ? 
            "You won the cycle!" : "You lost the cycle!";
        statusLabel.setText(cycleText + " - Choose a powerup!");
        updateScoreLabel();
    }

    private void handleGameEnd(String data) {
        String[] scores = data.split(":");
        int score1 = Integer.parseInt(scores[0]);
        int score2 = Integer.parseInt(scores[1]);

        if (score1 == -1 && score2 == -1) {
            showPlayerLeftDialog();
            return;
        }

        showGameEndDialog(score1, score2);
    }

    private void updateHP() {
        float myHealth = myPlayerId == 0 ?
                gameState.getPlayer1Health() : gameState.getPlayer2Health();
        healthLabel.setText(String.format("Health: %.0f", myHealth));
    }

    private void updateScoreLabel() {
        scoreLabel.setText(String.format("Cycles won: %d - %d",
                myCycleWins, opponentCycleWins));
    }

    private void updateRoundScoreLabel() {
        roundScoreLabel.setText(String.format("Current cycle: %d/%d",
                myRoundWins, roundsToWin));
    }

    private void startRenderLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                render();
                handleInput();
            }
        };
        gameLoop.start();
    }

    private void render() {
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        // Очищаем канвас
        gc.setFill(Color.LIGHTBLUE);
        gc.fillRect(0, 0, width, height);

        // платформы
        gc.setFill(Color.BROWN);
        for (PlatformTile platform : gameState.getPlatforms()) {
            gc.fillRect(platform.getX(), platform.getY(),
                    platform.getWidth(), platform.getHeight());
        }

        // игроки
        renderPlayer(gameState.getPlayer1X(), gameState.getPlayer1Y(),
                gameState.getPlayer1Size(), gameState.getPlayer1Health(),
                Color.BLUE, 0);
        renderPlayer(gameState.getPlayer2X(), gameState.getPlayer2Y(),
                gameState.getPlayer2Size(), gameState.getPlayer2Health(),
                Color.RED, 1);

        for (float[] bullet : gameState.getBullets()) {
            renderBullet(bullet[0], bullet[1], bullet[2], bullet[3]);
        }
    }

    private void renderPlayer(float x, float y, float size, float health,
                             Color playerColor, int playerId) {
        gc.setFill(playerColor);
        gc.fillRect(x, y, size, size);

        // полоса hp
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(x, y - 15, size, 5);
        gc.setFill(Color.LAWNGREEN);
        float healthPercent = health / 100.0f;
        gc.fillRect(x + size/2 * (1-healthPercent), y - 15, size * healthPercent, 5);

        // Полоса cd
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(x, y - 8, size, 3);
        gc.setFill(Color.ORANGE);
        /// TODO: Здесь должна быть информация о перезарядке от сервера, пока заглушка
        gc.fillRect(x, y - 8, size, 3);

        if (playerId == myPlayerId) {
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font(14));
            gc.fillText("YOU", x + size/2 - 15, y - 20);
        }
    }

    private void renderBullet(float x, float y, float vx, float vy) {
        gc.save(); // Сохраняем текущее состояние

        double angle = Math.toDegrees(Math.atan2(vy, vx));

        // Перемещаем начало координат в центр пули и поворачиваем
        gc.translate(x, y);
        gc.rotate(angle);

        gc.setFill(Color.ORANGE);
        gc.fillRect(-8, -3, 16, 6);

        gc.restore(); // Восстанавливаем состояние
    }

    private void showPowerupChoice(String powerupsData) {
        String[] powerups = powerupsData.split(",");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Choose Powerup");
        alert.setHeaderText("Select one powerup to improve your character:");

        ToggleGroup group = new ToggleGroup();
        VBox vbox = new VBox(10);

        for (String powerup : powerups) {
            String[] parts = powerup.split(":");
            String type = parts[0];
            float value = Float.parseFloat(parts[1]);
            String description = getPowerupDescription(type, value);

            RadioButton radio = new RadioButton(description);
            radio.setToggleGroup(group);
            radio.setUserData(powerup);
            vbox.getChildren().add(radio);
        }

        ((RadioButton)vbox.getChildren().get(0)).setSelected(true);
        alert.getDialogPane().setContent(vbox);

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                RadioButton selected = (RadioButton) group.getSelectedToggle();
                if (selected != null) {
                    gameClient.send(MessageType.POWERUP_SELECTED,
                            (String) selected.getUserData());
                }
            }
        });
    }

    private String getPowerupDescription(String type, float multiplier) {
        int percent = (int)((multiplier - 1) * 100);
        String sign = percent >= 0 ? "+" : "";

        switch (type) {
            case "SIZE": return "Size " + sign + percent + "%";
            case "SPEED": return "Speed " + sign + percent + "%";
            case "HEALTH": return "Max Health " + sign + percent + "%";
            case "BULLET_SPEED": return "Bullet Speed " + sign + percent + "%";
            case "FIRE_RATE": return "Fire Rate " + sign + percent + "%";
            case "DAMAGE": return "Damage " + sign + percent + "%";
            default: return "Unknown Powerup";
        }
    }

    private void showGameEndDialog(int score1, int score2) {
        int myScore = myPlayerId == 0 ? score1 : score2;
        int opponentScore = myPlayerId == 0 ? score2 : score1;

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText("Game Finished!");

        String result;
        if (myScore > opponentScore) {
            result = "YOU WON!";
        } else if (myScore < opponentScore) {
            result = "YOU LOST!";
        } else {
            result = "DRAW!";
        }

        alert.setContentText(result + "\n\nFinal Score:\nYou: " + myScore +
                "\nOpponent: " + opponentScore +
                "\n\nReturning to main menu...");

        alert.setOnHidden(e -> {
            cleanup();
            sceneManager.showMainMenu();
        });

        alert.show();
    }

    private void showPlayerLeftDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game stopped!");
        alert.setHeaderText("Opponent left!");

        alert.setContentText("\n\nFinal Score:\nYou: " + myCycleWins +
                "\nOpponent: " + opponentCycleWins +
                "\n\nReturning to main menu...");

        alert.setOnHidden(e -> {
            cleanup();
            sceneManager.showMainMenu();
        });

        alert.show();
    }

    public void cleanup() {
        if (gameLoop != null) {
            gameLoop.stop();
        }

        if (gameClient != null) {
            gameClient.disconnect();
        }
    }

    // ========== Callback методы от GameClient ==========

    public void onConnected() {
        Platform.runLater(() ->
                statusLabel.setText("Connected! Waiting for opponent..."));
    }

    public void onConnectionError(String error) {
        Platform.runLater(() -> {
            statusLabel.setText("Connection Error!");
            showErrorAndReturnToMenu("Connection Error",
                    "Could not connect to server: " + error);
        });
    }

    public void onConnectionLost() {
        Platform.runLater(() -> {
            statusLabel.setText("Connection Lost!");
            showErrorAndReturnToMenu("Connection Lost",
                    "Connection to server was lost.");
        });
    }

    private void showErrorAndReturnToMenu(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content + "\n\nReturning to main menu...");

        alert.setOnHidden(e -> {
            cleanup();
            sceneManager.showMainMenu();
        });

        alert.show();
    }

    public void handleServerMessage(String message) {
        MessageType type = MessageType.fromString(message);
        String data = MessageType.getData(message);

        Platform.runLater(() -> {
            switch (type) {
                case PLAYER_ID:
                    myPlayerId = Integer.parseInt(data);
                    statusLabel.setText("You are Player " + (myPlayerId + 1));
                    break;

                case NEW_CYCLE:
                    handleNewCycle(data);
                    break;

                case NEW_ROUND:
                    gameState.loadMap(data);
                    statusLabel.setText("New Round! Map: " + data);
                    break;

                case GAME_STATE:
                    gameState.deserialize(data);
                    updateHP();
                    break;

                case ROUND_END:
                    String[] roundData = data.split(":");
                    int roundWinner = Integer.parseInt(roundData[0]);

                    if (roundData.length > 2) {
                        int p1Wins = Integer.parseInt(roundData[1]);
                        int p2Wins = Integer.parseInt(roundData[2]);

                        myRoundWins = myPlayerId == 0 ? p1Wins : p2Wins;
                        opponentRoundWins = myPlayerId == 0 ? p2Wins : p1Wins;
                        updateRoundScoreLabel();
                    }

                    String winText = (roundWinner == myPlayerId) ?
                            "You won the round!" : "You lost the round!";
                    statusLabel.setText(winText);
                    break;

                case CYCLE_END:
                    handleCycleEnd(data);
                    break;

                case POWERUP_CHOICE:
                    showPowerupChoice(data);
                    break;

                case GAME_END:
                    handleGameEnd(data);
                    break;
            }
        });
    }
}
