package kfu.itis.maslennikov.squares_shooter.client.app.game;

import java.util.HashSet;
import java.util.Set;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import kfu.itis.maslennikov.squares_shooter.client.client.GameClient;
import kfu.itis.maslennikov.squares_shooter.client.protocol.MessageType;

/**
 * Класс для обработки пользовательского ввода (клавиатура и мышь). Отслеживает нажатые клавиши, позицию мыши и
 * состояние стрельбы, отправляет команды на сервер через GameClient.
 */
public class InputHandler {

    // Константы размеров игрового мира
    private static final double GAME_WIDTH = 1920;
    private static final double GAME_HEIGHT = 1080;

    // Ссылка на canvas для получения его размеров
    private final Canvas canvas;

    // Клиент для отправки команд на сервер
    private final GameClient gameClient;

    // Набор нажатых клавиш
    private final Set<KeyCode> pressedKeys;

    // Состояние стрельбы
    private boolean isShooting;

    // Последняя позиция мыши в игровых координатах
    private double lastMouseX;
    private double lastMouseY;

    public InputHandler(Canvas canvas, GameClient gameClient) {
        this.canvas = canvas;
        this.gameClient = gameClient;
        this.pressedKeys = new HashSet<>();
        this.isShooting = false;
        this.lastMouseX = GAME_WIDTH / 2;
        this.lastMouseY = GAME_HEIGHT / 2;
    }

    /**
     * Настраивает обработчики событий ввода для сцены
     *
     * @param scene Сцена JavaFX
     */
    public void setupInputHandlers(Scene scene) {
        // Обработка нажатия клавиш
        scene.setOnKeyPressed(e -> pressedKeys.add(e.getCode()));

        // Обработка отпускания клавиш
        scene.setOnKeyReleased(e -> pressedKeys.remove(e.getCode()));

        // Обработка нажатия кнопки мыши
        canvas.setOnMousePressed(e -> {
            isShooting = true;
            double[] gameCoords = screenToGame(e.getX(), e.getY());
            lastMouseX = gameCoords[0];
            lastMouseY = gameCoords[1];
        });

        // Обработка отпускания кнопки мыши
        canvas.setOnMouseReleased(e -> isShooting = false);

        // Обработка движения мыши
        canvas.setOnMouseMoved(e -> {
            double[] gameCoords = screenToGame(e.getX(), e.getY());
            lastMouseX = gameCoords[0];
            lastMouseY = gameCoords[1];
        });

        // Обработка перетаскивания мыши (с зажатой кнопкой)
        canvas.setOnMouseDragged(e -> {
            double[] gameCoords = screenToGame(e.getX(), e.getY());
            lastMouseX = gameCoords[0];
            lastMouseY = gameCoords[1];
        });
    }

    /**
     * Обрабатывает текущее состояние ввода и отправляет команды на сервер. Должен вызываться каждый кадр в игровом
     * цикле.
     */
    public void handleInput() {
        // Проверяем горизонтальное движение
        boolean left = pressedKeys.contains(KeyCode.A);
        boolean right = pressedKeys.contains(KeyCode.D);

        if (left && !right) {
            gameClient.send(MessageType.MOVE, "LEFT");
        } else if (right && !left) {
            gameClient.send(MessageType.MOVE, "RIGHT");
        } else {
            gameClient.send(MessageType.MOVE, "STOP");
        }

        // Проверяем прыжок
        if (pressedKeys.contains(KeyCode.W)) {
            gameClient.send(MessageType.JUMP);
        }

        // Проверяем стрельбу
        if (isShooting) {
            gameClient.send(MessageType.SHOOT, lastMouseX + "," + lastMouseY);
        }
    }

    /**
     * Преобразует экранные координаты в игровые координаты
     *
     * @param screenX X координата на экране
     * @param screenY Y координата на экране
     * @return Массив [gameX, gameY] в игровых координатах
     */
    private double[] screenToGame(double screenX, double screenY) {
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        // Вычисляем масштаб (сохраняя пропорции)
        double scale = Math.min(width / GAME_WIDTH, height / GAME_HEIGHT);

        // Вычисляем смещения для центрирования
        double offsetX = (width - GAME_WIDTH * scale) / 2;
        double offsetY = (height - GAME_HEIGHT * scale) / 2;

        // Преобразуем координаты
        double gameX = (screenX - offsetX) / scale;
        double gameY = (screenY - offsetY) / scale;

        return new double[] {gameX, gameY};
    }

    /**
     * Преобразует игровые координаты в экранные координаты
     *
     * @param gameX X координата в игровом мире
     * @param gameY Y координата в игровом мире
     * @return Массив [screenX, screenY] в экранных координатах
     */
    public double[] gameToScreen(double gameX, double gameY) {
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        // Вычисляем масштаб
        double scale = Math.min(width / GAME_WIDTH, height / GAME_HEIGHT);

        // Вычисляем смещения
        double offsetX = (width - GAME_WIDTH * scale) / 2;
        double offsetY = (height - GAME_HEIGHT * scale) / 2;

        // Преобразуем координаты
        double screenX = gameX * scale + offsetX;
        double screenY = gameY * scale + offsetY;

        return new double[] {screenX, screenY};
    }

    public double getLastMouseX() {
        return lastMouseX;
    }

    public double getLastMouseY() {
        return lastMouseY;
    }

    public boolean isShooting() {
        return isShooting;
    }
}
