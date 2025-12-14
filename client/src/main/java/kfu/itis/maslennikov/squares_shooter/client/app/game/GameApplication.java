package kfu.itis.maslennikov.squares_shooter.client.app.game;

import java.util.ArrayList;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import kfu.itis.maslennikov.squares_shooter.client.app.SceneManager;
import kfu.itis.maslennikov.squares_shooter.client.app.game.ui.GameHUD;
import kfu.itis.maslennikov.squares_shooter.client.app.game.ui.GameRenderer;
import kfu.itis.maslennikov.squares_shooter.client.app.game.ui.PowerupUI;
import kfu.itis.maslennikov.squares_shooter.client.app.game.ui.ResizableCanvas;
import kfu.itis.maslennikov.squares_shooter.client.client.GameClient;
import kfu.itis.maslennikov.squares_shooter.client.model.ClientGameState;
import kfu.itis.maslennikov.squares_shooter.client.model.ConnectionConfig;
import kfu.itis.maslennikov.squares_shooter.client.model.entity.Powerup;
import kfu.itis.maslennikov.squares_shooter.client.protocol.MessageType;

/**
 * Главный класс игрового приложения. Координирует работу всех компонентов: рендеринга, ввода, HUD, UI усилений.
 * Управляет игровым циклом и обрабатывает сообщения от сервера.
 */
public class GameApplication {

    // Константы размеров игрового мира
    private static final double GAME_WIDTH = 1920;
    private static final double GAME_HEIGHT = 1080;

    // Конфигурация подключения
    private final ConnectionConfig connectionConfig;
    private final SceneManager sceneManager;

    // Сетевой клиент
    private final GameClient gameClient;

    // Состояние игры
    private final ClientGameState gameState;

    // ID текущего игрока
    private int myPlayerId = -1;

    // UI компоненты
    private Stage stage;
    private ResizableCanvas canvas;
    private GraphicsContext gc;

    // Компоненты системы
    private final TextureManager textureManager;
    private final GameRenderer gameRenderer;
    private final GameHUD gameHUD;
    private final PowerupUI powerupUI;
    private InputHandler inputHandler;

    // Счётчик побед по циклам и раундам
    private int myCycleWins = 0;
    private int opponentCycleWins = 0;
    private int myRoundWins = 0;
    private int opponentRoundWins = 0;
    private int roundsToWin = 2;

    // Для остановки игрового цикла
    private AnimationTimer gameLoop;

    // HUD элементы
    private String currentMapName = "";
    private String statusMessage = "Connecting...";

    public GameApplication(ConnectionConfig config, SceneManager sceneManager) {
        this.connectionConfig = config;
        this.sceneManager = sceneManager;
        this.gameClient = new GameClient(this);
        this.gameState = new ClientGameState();

        // Инициализируем компоненты
        this.textureManager = new TextureManager();
        this.gameRenderer = new GameRenderer(textureManager);
        this.gameHUD = new GameHUD();
        this.powerupUI = new PowerupUI();
    }

    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Platformer Shooter");

        // Создаём корневой контейнер
        BorderPane root = new BorderPane();

        // Создаём canvas для отрисовки
        canvas = new ResizableCanvas();
        gc = canvas.getGraphicsContext2D();
        canvas.setFocusTraversable(true);
        root.setCenter(canvas);

        // Создаём сцену
        Scene scene = new Scene(root, 1920, 1080);

        // Привязываем размер canvas к размеру сцены
        canvas.widthProperty().bind(scene.widthProperty());
        canvas.heightProperty().bind(scene.heightProperty());

        // Инициализируем обработчик ввода
        inputHandler = new InputHandler(canvas, gameClient);
        inputHandler.setupInputHandlers(scene);

        stage.setScene(scene);
        stage.show();
        canvas.requestFocus();

        // Скрытие курсора в игровом окне
        canvas.setOnMouseEntered(e -> scene.setCursor(Cursor.NONE));
        canvas.setOnMouseExited(e -> scene.setCursor(Cursor.DEFAULT));

        // Обработка закрытия окна
        stage.setOnCloseRequest(e -> {
            e.consume(); // Отменяет стандартное закрытие окна
            cleanup();
            sceneManager.showMainMenu();
        });

        // Запускаем игровой цикл
        startRenderLoop();

        // Подключаемся к серверу
        gameClient.start(connectionConfig.host(), connectionConfig.port());
    }

    private void startRenderLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                render();
                inputHandler.handleInput();
            }
        };
        gameLoop.start();
    }

    /** Отрисовывает один кадр игры */
    private void render() {
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        // Очищаем canvas чёрным цветом
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, width, height);

        // Вычисляем масштаб и смещение для центрирования игрового поля
        double scale = Math.min(width / GAME_WIDTH, height / GAME_HEIGHT);
        double offsetX = (width - GAME_WIDTH * scale) / 2;
        double offsetY = (height - GAME_HEIGHT * scale) / 2;

        // Сохраняем состояние и применяем трансформации
        gc.save();
        gc.translate(offsetX, offsetY);
        gc.scale(scale, scale);

        // Рисуем игровые объекты
        gameRenderer.renderBackground(gc);
        gameRenderer.renderPlatforms(gc, gameState.getPlatforms());

        // Рисуем игроков
        gameRenderer.renderPlayer(
                gc,
                gameState.getPlayer1X(),
                gameState.getPlayer1Y(),
                gameState.getPlayer1Size(),
                gameState.getPlayer1Health(),
                gameState.getPlayer1Reload(),
                Color.BLUE,
                0);

        gameRenderer.renderPlayer(
                gc,
                gameState.getPlayer2X(),
                gameState.getPlayer2Y(),
                gameState.getPlayer2Size(),
                gameState.getPlayer2Health(),
                gameState.getPlayer2Reload(),
                Color.RED,
                1);

        // Рисуем пули
        for (float[] bullet : gameState.getBullets()) {
            gameRenderer.renderBullet(gc, bullet[0], bullet[1], bullet[2], bullet[3]);
        }

        // Рисуем прицел и индикатор перезарядки
        float myReload = myPlayerId == 0 ? gameState.getPlayer1Reload() : gameState.getPlayer2Reload();
        gameRenderer.renderReloadIndicator(gc, inputHandler.getLastMouseX(), inputHandler.getLastMouseY(), myReload);

        // Рисуем HUD
        float myHealth = myPlayerId == 0 ? gameState.getPlayer1Health() : gameState.getPlayer2Health();
        gameHUD.renderHUD(gc);

        // Восстанавливаем состояние canvas
        gc.restore();
    }

    /**
     * Обрабатывает начало нового цикла
     *
     * @param data Данные от сервера (формат: "cycleNum:mapName:roundsToWin")
     */
    private void handleNewCycle(String data) {
        String[] cycleData = data.split(":");
        int cycleNum = Integer.parseInt(cycleData[0]);
        currentMapName = cycleData[1];

        if (cycleData.length > 2) {
            roundsToWin = Integer.parseInt(cycleData[2]);
            gameHUD.setRoundsToWin(roundsToWin);
        }

        // Сбрасываем счёт раундов в новом цикле
        myRoundWins = 0;
        opponentRoundWins = 0;
        gameHUD.setRoundWins(0, 0);

        statusMessage = "Cycle " + cycleNum + " started!";
        gameHUD.setStatusMessage(statusMessage);

        // Сбрасываем максимальное здоровье
        gameRenderer.resetMaxHealth();
        gameHUD.resetMaxHealth();

        gameHUD.setCurrentMapName(currentMapName);
    }

    /**
     * Обрабатывает окончание цикла
     *
     * @param data ID победителя цикла
     */
    private void handleCycleEnd(String data) {
        int cycleWinner = Integer.parseInt(data);

        if (cycleWinner == myPlayerId) {
            myCycleWins++;
            statusMessage = "You won the cycle! Choose a powerup!";
        } else {
            opponentCycleWins++;
            statusMessage = "You lost the cycle! Choose a powerup!";
        }

        gameHUD.setCycleWins(myCycleWins, opponentCycleWins);
        gameHUD.setStatusMessage(statusMessage);
    }

    /**
     * Обрабатывает окончание игры
     *
     * @param data Счёт игры (формат: "score1:score2")
     */
    private void handleGameEnd(String data) {
        String[] scores = data.split(":");
        int score1 = Integer.parseInt(scores[0]);
        int score2 = Integer.parseInt(scores[1]);

        // Если счёт -1:-1, значит игрок отключился
        if (score1 == -1 && score2 == -1) {
            showPlayerLeftDialog();
            return;
        }

        showGameEndDialog(score1, score2);
    }

    /**
     * Показывает диалог выбора усиления
     *
     * @param powerupsData Данные усилений
     */
    private void showPowerupChoice(String powerupsData) {
        // Парсим данные усилений
        String[] powerupsArray = powerupsData.split(";");
        List<Powerup> powerups = new ArrayList<>();

        for (String powerupData : powerupsArray) {
            powerups.add(Powerup.deserialize(powerupData));
        }

        // Показываем UI выбора
        powerupUI.showPowerupChoice(powerups, stage, selectedPowerup -> {
            // Отправляем выбранное усиление на сервер
            gameClient.send(MessageType.POWERUP_SELECTED, selectedPowerup.serialize());
        });
    }

    /**
     * Показывает диалог окончания игры
     *
     * @param score1 Счёт первого игрока
     * @param score2 Счёт второго игрока
     */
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

        alert.setContentText(result + "\n\nFinal Score:\nYou: " + myScore + "\nOpponent: " + opponentScore
                + "\n\nReturning to main menu...");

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
        alert.setContentText("\n\nFinal Score:\nYou: " + myCycleWins + "\nOpponent: " + opponentCycleWins
                + "\n\nReturning to main menu...");

        alert.setOnHidden(e -> {
            cleanup();
            sceneManager.showMainMenu();
        });

        alert.show();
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

    /** Очищает ресурсы при закрытии приложения */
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
        Platform.runLater(() -> {
            statusMessage = "Connected! Waiting for opponent...";
            gameHUD.setStatusMessage(statusMessage);
        });
    }

    public void onConnectionError(String error) {
        Platform.runLater(() -> {
            showErrorAndReturnToMenu("Connection Error", "Could not connect to server: " + error);
        });
    }

    public void onConnectionLost() {
        Platform.runLater(() -> {
            showErrorAndReturnToMenu("Connection Lost", "Connection to server was lost.");
        });
    }

    public void handleServerMessage(String message) {
        MessageType type = MessageType.fromString(message);
        String data = MessageType.getData(message);

        Platform.runLater(() -> {
            switch (type) {
                case PLAYER_ID:
                    // Получили свой ID
                    myPlayerId = Integer.parseInt(data);
                    statusMessage = "You are Player " + (myPlayerId + 1);
                    gameHUD.setMyPlayerId(myPlayerId);
                    gameRenderer.setMyPlayerId(myPlayerId);
                    gameHUD.setStatusMessage(statusMessage);
                    break;

                case NEW_CYCLE:
                    // Начался новый цикл
                    handleNewCycle(data);
                    break;

                case NEW_ROUND:
                    // Начался новый раунд
                    gameState.loadMap(data);
                    currentMapName = data;
                    gameHUD.setCurrentMapName(currentMapName);
                    break;

                case GAME_STATE:
                    // Обновление состояния игры
                    gameState.deserialize(data);

                    // Обновляем максимальное здоровье для HUD
                    float p1Health = gameState.getPlayer1Health();
                    float p2Health = gameState.getPlayer2Health();
                    gameHUD.setHealth(p1Health, p2Health);
                    float p1mh = gameHUD.getPlayer1MaxHealth();
                    float p2mh = gameHUD.getPlayer2MaxHealth();
                    gameHUD.setMaxHealth(
                            p1Health > 0 && p1mh == 0f ? p1Health : p1mh, p2Health > 0 && p2mh == 0f ? p2Health : p2mh);

                    break;

                case ROUND_END:
                    // Раунд завершён
                    String[] roundData = data.split(":");
                    int roundWinner = Integer.parseInt(roundData[0]);

                    if (roundData.length > 2) {
                        int p1Wins = Integer.parseInt(roundData[1]);
                        int p2Wins = Integer.parseInt(roundData[2]);
                        myRoundWins = myPlayerId == 0 ? p1Wins : p2Wins;
                        opponentRoundWins = myPlayerId == 0 ? p2Wins : p1Wins;
                        gameHUD.setRoundWins(myRoundWins, opponentRoundWins);
                    }

                    statusMessage = (roundWinner == myPlayerId) ? "You won the round!" : "You lost the round!";
                    gameHUD.setStatusMessage(statusMessage);
                    break;

                case CYCLE_END:
                    // Цикл завершён
                    handleCycleEnd(data);
                    break;

                case POWERUP_CHOICE:
                    // Выбор усиления
                    showPowerupChoice(data);
                    statusMessage = "";
                    gameHUD.setStatusMessage(statusMessage);
                    break;

                case GAME_END:
                    // Игра завершена
                    handleGameEnd(data);
                    break;
            }
        });
    }
}
