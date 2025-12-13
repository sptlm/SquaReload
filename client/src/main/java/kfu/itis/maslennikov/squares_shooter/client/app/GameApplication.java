package kfu.itis.maslennikov.squares_shooter.client.app;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import kfu.itis.maslennikov.squares_shooter.client.client.GameClient;
import kfu.itis.maslennikov.squares_shooter.client.model.ClientGameState;
import kfu.itis.maslennikov.squares_shooter.client.model.ConnectionConfig;
import kfu.itis.maslennikov.squares_shooter.client.model.entity.PlatformTile;
import kfu.itis.maslennikov.squares_shooter.client.model.entity.Powerup;
import kfu.itis.maslennikov.squares_shooter.client.protocol.MessageType;

public class GameApplication {
    private final ConnectionConfig connectionConfig;
    private final SceneManager sceneManager;
    private final GameClient gameClient;
    private int myPlayerId = -1;
    private final ClientGameState gameState;

    // UI компоненты
    private Stage stage;
    private ResizableCanvas canvas;
    private GraphicsContext gc;


    // Счетчик побед по циклам и раундам
    private int myCycleWins = 0;
    private int opponentCycleWins = 0;
    private int myRoundWins = 0;
    private int opponentRoundWins = 0;
    private int roundsToWin = 2;
    private float player1MaxHealth = 0f;
    private float player2MaxHealth = 0f;

    private final Set<KeyCode> pressedKeys = new HashSet<>();

    // Для стрельбы
    private boolean isShooting = false;
    private double lastMouseX = 960;
    private double lastMouseY = 540;

    // Константы для игрового мира
    private static final double GAME_WIDTH = 1920;
    private static final double GAME_HEIGHT = 1080;

    // Для остановки игрового цикла
    private AnimationTimer gameLoop;

    private Image platformTexture;
    private Image backgroundTexture;
    private Image player1Texture;
    private Image player2Texture;
    private Image bulletTexture;

    // HUD элементы
    private String currentMapName = "";
    private String statusMessage = "Connecting...";

    public GameApplication(ConnectionConfig config, SceneManager sceneManager) {
        this.connectionConfig = config;
        this.sceneManager = sceneManager;
        this.gameClient = new GameClient(this);
        this.gameState = new ClientGameState();

        loadTextures();
    }

    private void loadTextures() {
        try {
            InputStream platformStream = getClass().getResourceAsStream("/textures/wood-tile.png");
            InputStream backgroundStream = getClass().getResourceAsStream("/textures/cloud-sky-background.jpg");
            InputStream player1Stream = getClass().getResourceAsStream("/textures/cat-player.png");
            InputStream player2Stream = getClass().getResourceAsStream("/textures/cat-player-2.png");
            InputStream bulletStream = getClass().getResourceAsStream("/textures/bullet.png");

            if (platformStream != null) platformTexture = new Image(platformStream);
            if (backgroundStream != null) backgroundTexture = new Image(backgroundStream);
            if (player1Stream != null) player1Texture = new Image(player1Stream);
            if (player2Stream != null) player2Texture = new Image(player2Stream);
            if (bulletStream != null) bulletTexture = new Image(bulletStream);

        } catch (Exception e) {
            System.err.println("Error loading textures: " + e.getMessage());
        }
    }

    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Platformer Shooter");

        BorderPane root = new BorderPane();

        canvas = new ResizableCanvas();
        gc = canvas.getGraphicsContext2D();
        canvas.setFocusTraversable(true);

        root.setCenter(canvas);

        Scene scene = new Scene(root, 1920, 1080);

        // Привязываем размер canvas к размеру сцены
        canvas.widthProperty().bind(scene.widthProperty());
        canvas.heightProperty().bind(scene.heightProperty());

        setupInputHandlers(scene);
        stage.setScene(scene);
        stage.show();
        canvas.requestFocus();

        // Скерытие курсора в игровом окне
        canvas.setOnMouseEntered(e -> scene.setCursor(Cursor.NONE));
        canvas.setOnMouseExited(e -> scene.setCursor(Cursor.DEFAULT));

        stage.setOnCloseRequest(e -> {
            e.consume(); // Отменяет стандартное закрытие окна
            cleanup();
            sceneManager.showMainMenu();
        });

        startRenderLoop();

        // Подключаемся к серверу
        gameClient.start(connectionConfig.host(), connectionConfig.port());
    }

    private void setupInputHandlers(Scene scene) {
        scene.setOnKeyPressed(e -> pressedKeys.add(e.getCode()));
        scene.setOnKeyReleased(e -> pressedKeys.remove(e.getCode()));

        canvas.setOnMousePressed(e -> {
            isShooting = true;
            double[] gameCoords = screenToGame(e.getX(), e.getY());
            lastMouseX = gameCoords[0];
            lastMouseY = gameCoords[1];
        });

        canvas.setOnMouseReleased(e -> isShooting = false);

        canvas.setOnMouseMoved(e -> {
            double[] gameCoords = screenToGame(e.getX(), e.getY());
            lastMouseX = gameCoords[0];
            lastMouseY = gameCoords[1];
        });

        canvas.setOnMouseDragged(e -> {
            double[] gameCoords = screenToGame(e.getX(), e.getY());
            lastMouseX = gameCoords[0];
            lastMouseY = gameCoords[1];
        });
    }

    private double[] screenToGame(double screenX, double screenY) {
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        double scale = Math.min(width / GAME_WIDTH, height / GAME_HEIGHT);
        double offsetX = (width - GAME_WIDTH * scale) / 2;
        double offsetY = (height - GAME_HEIGHT * scale) / 2;

        double gameX = (screenX - offsetX) / scale;
        double gameY = (screenY - offsetY) / scale;

        return new double[] {gameX, gameY};
    }

    private double[] gameToScreen(double gameX, double gameY) {
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        double scale = Math.min(width / GAME_WIDTH, height / GAME_HEIGHT);
        double offsetX = (width - GAME_WIDTH * scale) / 2;
        double offsetY = (height - GAME_HEIGHT * scale) / 2;

        double screenX = gameX * scale + offsetX;
        double screenY = gameY * scale + offsetY;

        return new double[] {screenX, screenY};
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
        currentMapName = cycleData[1];
        if (cycleData.length > 2) {
            roundsToWin = Integer.parseInt(cycleData[2]);
        }

        // Сбрасываем счёт раундов в новом цикле
        myRoundWins = 0;
        opponentRoundWins = 0;
        statusMessage = "Cycle " + cycleNum + " started!";

        player1MaxHealth = 0f;
        player2MaxHealth = 0f;
    }

    private void handleCycleEnd(String data) {
        int cycleWinner = Integer.parseInt(data);
        if (cycleWinner == myPlayerId) {
            myCycleWins++;
            statusMessage = "You won the cycle! Choose a powerup!";
        } else {
            opponentCycleWins++;
            statusMessage = "You lost the cycle! Choose a powerup!";
        }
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
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, width, height);

        // Вычисляем масштаб и смещение для центрирования
        double scale = Math.min(width / GAME_WIDTH, height / GAME_HEIGHT);
        double offsetX = (width - GAME_WIDTH * scale) / 2;
        double offsetY = (height - GAME_HEIGHT * scale) / 2;

        // Сохраняем состояние и применяем трансформации
        gc.save();
        gc.translate(offsetX, offsetY);
        gc.scale(scale, scale);

        // Рисуем фон игрового поля
        if (backgroundTexture != null) {
            gc.drawImage(backgroundTexture, 0, 0, GAME_WIDTH, GAME_HEIGHT);
        } else {
            gc.setFill(Color.LIGHTBLUE);
            gc.fillRect(0, 0, GAME_WIDTH, GAME_HEIGHT);
        }

        // Рисуем платформы
        for (PlatformTile platform : gameState.getPlatforms()) {
            if (platformTexture != null) {
                drawTiledPlatform(gc, platformTexture, platform);
            } else {
                renderPlatform(platform.getX(), platform.getY(),
                        platform.getWidth(), platform.getHeight());
            }
        }

        // Рисуем игроков
        float p1Health = gameState.getPlayer1Health();
        float p2Health = gameState.getPlayer2Health();
        if (p1Health > 0 && player1MaxHealth == 0f) {
            player1MaxHealth = p1Health;
        }
        if (p2Health > 0 && player2MaxHealth == 0f) {
            player2MaxHealth = p2Health;
        }


        renderPlayer(
                gameState.getPlayer1X(),
                gameState.getPlayer1Y(),
                gameState.getPlayer1Size(),
                gameState.getPlayer1Health(),
                gameState.getPlayer1Reload(),
                Color.BLUE,
                0);

        renderPlayer(
                gameState.getPlayer2X(),
                gameState.getPlayer2Y(),
                gameState.getPlayer2Size(),
                gameState.getPlayer2Health(),
                gameState.getPlayer2Reload(),
                Color.RED,
                1);

        for (float[] bullet : gameState.getBullets()) {
            renderBullet(bullet[0], bullet[1], bullet[2], bullet[3]);
        }
        // Прицел и индикатор перезарядки
        float myReload = myPlayerId == 0 ? gameState.getPlayer1Reload() : gameState.getPlayer2Reload();
        renderReloadIndicator(lastMouseX, lastMouseY, myReload);

        renderHUD();

        // Восстанавливаем состояние
        gc.restore();
    }

    private void renderHUD() {
        Color myColor = myPlayerId == 0 ? Color.BLUE : Color.RED;
        // Название карты и счет циклов (верх по центру)
        gc.setFont(Font.font("Arial", 24));
        gc.setTextAlign(TextAlignment.CENTER);

        // Тень для текста
        gc.setFill(Color.BLACK);
        gc.fillText(currentMapName, GAME_WIDTH / 2 + 2, 42);

        // Название карты
        gc.setFill(Color.WHITE);
        gc.fillText(currentMapName, GAME_WIDTH / 2, 40);

        // Счет циклов
        String cycleScore = "You  "+ myCycleWins + " - " + opponentCycleWins + "  Enemy";
        gc.setFont(Font.font("Arial", 32));
        gc.setFill(Color.BLACK);
        gc.fillText(cycleScore, GAME_WIDTH / 2 + 2, 77);
        gc.setFill(Color.WHITE);
        gc.fillText(cycleScore, GAME_WIDTH / 2, 75);

        // Сброс выравнивания
        gc.setTextAlign(TextAlignment.LEFT);

        // HP моего игрока (левый нижний угол)
        float myHealth = myPlayerId == 0 ?
                gameState.getPlayer1Health() : gameState.getPlayer2Health();


        // Фон для HP
        gc.setFill(Color.rgb(0, 0, 0, 0.6));
        gc.fillRoundRect(20, GAME_HEIGHT - 80, 200, 60, 10, 10);

        // Текст HP
        gc.setFont(Font.font("Arial", 18));
        gc.setFill(Color.WHITE);
        gc.fillText("Health", 30, GAME_HEIGHT - 60);

        // Полоса HP
        gc.setFill(Color.DARKGRAY);
        gc.fillRoundRect(30, GAME_HEIGHT - 40, 180, 20, 5, 5);

        gc.setFill(myColor);
        float myMaxHealth = myPlayerId == 0 ? player1MaxHealth : player2MaxHealth;
        if (myMaxHealth == 0f) {
            myMaxHealth = 100f;
        }

        float healthPercent = myHealth / myMaxHealth;
        gc.fillRoundRect(30, GAME_HEIGHT - 40, 180 * healthPercent, 20, 5, 5);

        // Значение HP
        gc.setFont(Font.font("Arial", 16));
        gc.setFill(Color.WHITE);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(String.format("%.0f", myHealth), 120, GAME_HEIGHT - 25);
        gc.setTextAlign(TextAlignment.LEFT);

        // Индикаторы раундов - мой игрок (левая сторона)
        renderRoundIndicators(30, 120, myColor, myRoundWins, roundsToWin, true);

        // Индикаторы раундов - противник (правая сторона)
        Color opponentColor = myPlayerId == 0 ? Color.RED : Color.BLUE;
        renderRoundIndicators(GAME_WIDTH - 30, 120, opponentColor,
                opponentRoundWins, roundsToWin, false);

        // Статусное сообщение (если есть)
        if (statusMessage != null && !statusMessage.isEmpty()) {
            gc.setFont(Font.font("Arial", 20));
            gc.setTextAlign(TextAlignment.CENTER);

            // Фон для сообщения
            double messageWidth = statusMessage.length() * 12;
            gc.setFill(Color.rgb(0, 0, 0, 0.7));
            gc.fillRoundRect(GAME_WIDTH / 2 - messageWidth / 2 - 10, 110,
                    messageWidth + 20, 35, 10, 10);

            // Сообщение
            gc.setFill(Color.WHITE);
            gc.fillText(statusMessage, GAME_WIDTH / 2, 133);

            gc.setTextAlign(TextAlignment.LEFT);
        }
    }

    private void renderRoundIndicators(double x, double y, Color color,
                                       int wins, int total, boolean leftAlign) {
        double circleRadius = 15;
        double spacing = 40;

        // Фон
        double bgWidth = total * spacing + 20;
        double bgX = leftAlign ? x - 10 : x - bgWidth + 10;
        gc.setFill(Color.rgb(0, 0, 0, 0.6));
        gc.fillRoundRect(bgX, y - circleRadius - 10, bgWidth, circleRadius * 2 + 20, 10, 10);

        // Надпись "Rounds"
        gc.setFont(Font.font("Arial", 12));
        gc.setFill(Color.WHITE);
        double textX = leftAlign ? x + 5 : x - bgWidth + 15;
        gc.fillText("Rounds", textX, y - circleRadius - 15);

        for (int i = 0; i < total; i++) {
            double circleX = leftAlign ?
                    x + i * spacing + circleRadius :
                    x - bgWidth + 20 + i * spacing + circleRadius;

            // Обводка
            gc.setStroke(color.darker());
            gc.setLineWidth(3);
            gc.strokeOval(circleX - circleRadius, y - circleRadius,
                    circleRadius * 2, circleRadius * 2);

            // Заливка (если раунд выигран)
            if (i < wins) {
                gc.setFill(color);
                gc.fillOval(circleX - circleRadius + 2, y - circleRadius + 2,
                        circleRadius * 2 - 4, circleRadius * 2 - 4);
            } else {
                // Пустой кружок
                gc.setFill(Color.rgb(50, 50, 50, 0.8));
                gc.fillOval(circleX - circleRadius + 2, y - circleRadius + 2,
                        circleRadius * 2 - 4, circleRadius * 2 - 4);
            }
        }
    }

    private void renderPlayer(
            float x, float y, float size, float health, float reload, Color playerColor, int playerId) {

        if (health <= 0) {
            return;
        }
        // Рисуем игрока
        // Выбираем текстуру в зависимости от ID игрока
        Image playerTexture = (playerId == 0) ? player1Texture : player2Texture;

        if (playerTexture != null) {
            // Рисуем текстуру игрока
            gc.drawImage(playerTexture, x, y, size, size);
        } else {
            // Обводка
            gc.setFill(playerColor.darker());
            gc.fillRect(x - 2, y - 2, size + 4, size + 4);

            // Заливка
            gc.setFill(playerColor);
            gc.fillRect(x, y, size, size);
        }

        // полоса hp
        float maxHealth = (playerId == 0) ? player1MaxHealth : player2MaxHealth;
        if (maxHealth == 0f) {
            maxHealth = 100f;
        }
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(x, y - 15, size, 5);
        gc.setFill(Color.LAWNGREEN);
        float healthPercent = health / maxHealth;
        gc.fillRect(x + size / 2 * (1 - healthPercent), y - 15, size * healthPercent, 5);

        // Полоса cd
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(x, y - 8, size, 3);
        gc.setFill(Color.ORANGE);
        gc.fillRect(x + size / 2 * (1 - reload), y - 8, size * reload, 3);

        // Надпись "YOU" над своим игроком
        if (playerId == myPlayerId) {
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font(14));
            gc.fillText("YOU", x + size / 2 - 15, y - 20);
        }
    }

    private void renderPlatform(float x, float y, float width, float height) {
        // обводка
        gc.setStroke(Color.BROWN.darker());
        gc.setLineWidth(2);
        gc.strokeRect(x, y, width, height);

        // заливка
        gc.setFill(Color.BROWN);
        gc.fillRect(x, y, width, height);
    }

    private void renderBullet(float x, float y, float vx, float vy) {
        gc.save();
        double angle = Math.toDegrees(Math.atan2(vy, vx));
        gc.translate(x, y);
        gc.rotate(angle);

        if (bulletTexture != null) {
            gc.drawImage(bulletTexture, -9, -4, 18, 8);
        } else {
            // Обводка
            gc.setFill(Color.ORANGE.darker());
            gc.fillRect(-9, -4, 18, 8);

            // Заливка
            gc.setFill(Color.ORANGE);
            gc.fillRect(-8, -3, 16, 6);
        }

        gc.restore();
    }

    private void renderReloadIndicator(double mouseX, double mouseY, float reload) {
        double radius = 16;
        double thickness = 3; // Толщина кольца


        // Прогресс-кольцо
        if (reload < 1.0f) {
            // обводка
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(thickness + 2);
            gc.strokeOval(mouseX - radius, mouseY - radius, radius * 2, radius * 2);

            // Фоновое кольцо
            gc.setStroke(Color.rgb(80, 80, 80, 0.5));
            gc.setLineWidth(thickness);
            gc.strokeOval(mouseX - radius, mouseY - radius, radius * 2, radius * 2);

            // Плавная смена цвета кольца
            Color ringColor = Color.rgb(255 - (int) (reload * 100), 100 + (int) (reload * 155), 0);
            gc.setStroke(ringColor);
            gc.setLineWidth(thickness);

            double startAngle = 90;
            double arcExtent = -360 * reload; // по часовой, угол отрицательный

            gc.strokeArc(mouseX - radius, mouseY - radius, radius * 2, radius * 2, startAngle, arcExtent, ArcType.OPEN);
        } else {
            // Полностью заряжено - зеленое кольцо
            // gc.setStroke(Color.LAWNGREEN);
            // gc.setLineWidth(thickness);
            // gc.strokeOval(mouseX - radius, mouseY - radius, radius * 2, radius * 2);
        }

        // Крестик прицела
        double crossSize = 8;
        // Черная обводка крестика
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(4);
        gc.strokeLine(mouseX - crossSize, mouseY, mouseX + crossSize, mouseY);
        gc.strokeLine(mouseX, mouseY - crossSize, mouseX, mouseY + crossSize);

        // Белый крестик
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(3);
        gc.strokeLine(mouseX - crossSize, mouseY, mouseX + crossSize, mouseY);
        gc.strokeLine(mouseX, mouseY - crossSize, mouseX, mouseY + crossSize);
    }

    private void drawTiledPlatform(GraphicsContext gc, Image texture, PlatformTile platform) {
        double texWidth = texture.getWidth();
        double texHeight = texture.getHeight();

        double endX = platform.getX() + platform.getWidth();
        double endY = platform.getY() + platform.getHeight();

        for (double y = platform.getY(); y < endY; y += texHeight) {
            for (double x = platform.getX(); x < endX; x += texWidth) {
                // Вычисляем размер для крайних тайлов
                double drawWidth = Math.min(texWidth, endX - x);
                double drawHeight = Math.min(texHeight, endY - y);

                gc.drawImage(texture,
                        0, 0, drawWidth, drawHeight,  // Исходная область текстуры
                        x, y, drawWidth, drawHeight   // Целевая область на canvas
                );
            }
        }
    }

    private void showPowerupChoice(String powerupsData) {
        String[] powerupsArray = powerupsData.split(";");
        List<Powerup> powerups = new ArrayList<>();
        for (String powerupData : powerupsArray) {
            powerups.add(Powerup.deserialize(powerupData));
        }

        // собственное окно
        Stage dialog = new Stage();
        dialog.initOwner(stage);
        dialog.initModality(Modality.NONE); // Не блокирует главное окно
        dialog.initStyle(StageStyle.UNDECORATED); // без рамки системной
        dialog.setTitle("Choose Powerup");

        VBox root = new VBox(15);
        root.setStyle("-fx-background-color: #2b2b2b;" + "-fx-border-color: #171717;"
                + "-fx-border-width: 3px;"
                + "-fx-padding: 20;");

        // Заголовок
        Label header = new Label("Choose Your Powerup");
        header.setStyle(
                "-fx-font-size: 20px;" + "-fx-font-weight: bold;" + "-fx-text-fill: white;" + "-fx-alignment: center;");
        header.setMaxWidth(Double.MAX_VALUE);

        // Горизонтальный контейнер для карточек
        HBox cardsBox = new HBox(15);
        cardsBox.setAlignment(javafx.geometry.Pos.CENTER);
        cardsBox.setStyle("-fx-padding: 10;");

        // Создаем карточки
        for (Powerup powerup : powerups) {
            VBox card = createPowerupCard(powerup, dialog);
            cardsBox.getChildren().add(card);
        }

        ScrollPane scrollPane = new ScrollPane(cardsBox);
        scrollPane.minHeight(350);
        // scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPannable(true);
        scrollPane.setStyle(
                "-fx-background: #2b2b2b;" + "-fx-background-color: #2b2b2b;" + "-fx-border-color: transparent;");

        scrollPane.setOnScroll(event -> {
            double deltaX = event.getDeltaY() * 2; // Вертикальное колесико
            double width = scrollPane.getContent().getBoundsInLocal().getWidth();

            // Прокручиваем горизонтально
            scrollPane.setHvalue(scrollPane.getHvalue() - deltaX / width);
            event.consume();
        });

        root.getChildren().addAll(header, scrollPane);

        // Размер окна зависит от количества усилений
        int cardWidth = 180;
        int maxCardsVisible = 5;
        int windowWidth =
                (cardWidth + 15) * Math.min(powerups.size(), maxCardsVisible) + 55; // 15 - отступ, 55 - padding

        Scene scene = new Scene(root, windowWidth, 350);
        dialog.setScene(scene);

        // Центрируем окно относительно главного
        dialog.setOnShown(e -> {
            dialog.setX(stage.getX() + (stage.getWidth() - dialog.getWidth()) / 2);
            dialog.setY(stage.getY() + (stage.getHeight() - dialog.getHeight()) / 2);
        });

        dialog.show();
    }

    private VBox createPowerupCard(Powerup powerup, Stage dialog) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: #1e1e1e;" + "-fx-border-color: "
                + powerup.getRarity().getColorHex() + ";" + "-fx-border-width: 3px;"
                + "-fx-border-radius: 8px;"
                + "-fx-background-radius: 8px;"
                + "-fx-padding: 15;"
                + "-fx-cursor: hand;"
                + "-fx-min-width: 180;"
                + "-fx-max-width: 180;");

        // Название
        Label nameLabel = new Label(powerup.getName());
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(150);
        nameLabel.setStyle("-fx-font-weight: bold;" + "-fx-font-size: 16px;"
                + "-fx-text-fill: "
                + powerup.getRarity().getColorHex() + ";" + "-fx-alignment: center;");

        // Редкость
        Label rarityLabel = new Label(powerup.getRarity().toString());
        rarityLabel.setStyle("-fx-font-size: 11px;" + "-fx-font-weight: bold;"
                + "-fx-text-fill:"
                + powerup.getRarity().getColorHex() + ";" + "-fx-padding: 3 8 3 8;"
                + "-fx-background-radius: 3px;"
                + "-fx-alignment: center;");
        rarityLabel.setMaxWidth(Double.MAX_VALUE);

        // Разделитель
        Line separator = new Line(0, 0, 150, 0);
        separator.setStroke(javafx.scene.paint.Color.web(powerup.getRarity().getColorHex(), 0.4));
        separator.setStrokeWidth(2);

        // Эффекты
        VBox effectsBox = new VBox(5);
        effectsBox.setStyle("-fx-alignment: center-left;");

        for (Map.Entry<Powerup.StatType, Float> effect : powerup.getEffects().entrySet()) {
            int percent = Math.round((effect.getValue() - 1) * 100);
            String sign = percent >= 0 ? "+" : "";
            String color = percent >= 0 ? "#4CAF50" : "#F44336";

            String statName = formatStatName(effect.getKey());

            Label effectLabel = new Label("• " + statName + ": " + sign + percent + "%");
            effectLabel.setWrapText(true);
            effectLabel.setMaxWidth(150);
            effectLabel.setStyle("-fx-font-size: 12px;" + "-fx-text-fill: " + color + ";");
            effectsBox.getChildren().add(effectLabel);
        }

        card.getChildren().addAll(nameLabel, rarityLabel, separator, effectsBox);

        // Эффекты при наведении
        card.setOnMouseEntered(e -> {
            card.setStyle(card.getStyle() + "-fx-scale-x: 1.05;" + "-fx-scale-y: 1.05;");
        });

        card.setOnMouseExited(e -> {
            card.setStyle(card.getStyle().replaceAll("-fx-scale-x: 1.05;" + "-fx-scale-y: 1.05;", ""));
        });

        // Клик = выбор усиления
        card.setOnMouseClicked(e -> {
            gameClient.send(MessageType.POWERUP_SELECTED, powerup.serialize());
            dialog.close();
        });

        return card;
    }

    private String formatStatName(Powerup.StatType stat) {
        switch (stat) {
            case SIZE:
                return "Size";
            case SPEED:
                return "Speed";
            case HEALTH:
                return "Health";
            case BULLET_SPEED:
                return "Bullet Speed";
            case FIRE_RATE:
                return "Fire Rate";
            case DAMAGE:
                return "Damage";
            default:
                return stat.toString();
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
        Platform.runLater(() -> statusMessage = "Connected! Waiting for opponent...");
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
                    statusMessage = "You are Player " + (myPlayerId + 1);
                    break;
                case NEW_CYCLE:
                    handleNewCycle(data);
                    break;
                case NEW_ROUND:
                    gameState.loadMap(data);
                    currentMapName = data;
                    break;
                case GAME_STATE:
                    gameState.deserialize(data);
                    break;
                case ROUND_END:
                    String[] roundData = data.split(":");
                    int roundWinner = Integer.parseInt(roundData[0]);
                    if (roundData.length > 2) {
                        int p1Wins = Integer.parseInt(roundData[1]);
                        int p2Wins = Integer.parseInt(roundData[2]);
                        myRoundWins = myPlayerId == 0 ? p1Wins : p2Wins;
                        opponentRoundWins = myPlayerId == 0 ? p2Wins : p1Wins;
                    }
                    statusMessage = (roundWinner == myPlayerId) ?
                            "You won the round!" : "You lost the round!";
                    break;
                case CYCLE_END:
                    handleCycleEnd(data);
                    break;
                case POWERUP_CHOICE:
                    showPowerupChoice(data);
                    statusMessage = "";
                    break;
                case GAME_END:
                    handleGameEnd(data);
                    break;
            }
        });
    }
}
