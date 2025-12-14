package kfu.itis.maslennikov.squares_shooter.master_server.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import kfu.itis.maslennikov.squares_shooter.master_server.model.GameState;
import kfu.itis.maslennikov.squares_shooter.master_server.model.entity.Player;
import kfu.itis.maslennikov.squares_shooter.master_server.model.entity.Powerup;
import kfu.itis.maslennikov.squares_shooter.master_server.protocol.MessageType;

/**
 * Класс для обработки подключения одного клиента. Управляет сетевым соединением, отправкой/получением сообщений и
 * обработкой команд игрока.
 */
public class ClientHandler implements Runnable {

    // Сокет подключения
    private final Socket socket;

    // ID игрока (0 или 1)
    private final int playerId;

    // Потоки ввода/вывода
    private PrintWriter out;
    private BufferedReader in;

    // Флаг выбора усиления
    private boolean powerupChosen = false;

    // Состояние игры (общее для всех клиентов)
    private final GameState gameState;

    // Флаг работы сервера
    private final BooleanSupplier isServerRunning;

    // Callback'и для событий
    private Runnable onPlayerDisconnect;
    private Runnable onAllPowerupsChosen;

    /**
     * Конструктор
     *
     * @param socket Сокет клиента
     * @param playerId ID игрока
     * @param gameState Состояние игры
     * @param isServerRunning Функция проверки, работает ли сервер
     */
    public ClientHandler(Socket socket, int playerId, GameState gameState, BooleanSupplier isServerRunning) {
        this.socket = socket;
        this.playerId = playerId;
        this.gameState = gameState;
        this.isServerRunning = isServerRunning;
    }

    @Override
    public void run() {
        try {
            // Инициализируем потоки
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            String message;
            // Читаем сообщения от клиента
            while ((message = in.readLine()) != null && isServerRunning.getAsBoolean()) {
                handleMessage(message);
            }

            // Если сервер всё ещё работает, значит клиент отключился
            if (isServerRunning.getAsBoolean()) {
                System.out.println("Player " + playerId + " disconnected (connection closed)");
                handlePlayerDisconnect();
            }

        } catch (IOException e) {
            if (isServerRunning.getAsBoolean()) {
                System.out.println("Player " + playerId + " disconnected (connection lost)");
                handlePlayerDisconnect();
            }
        }
    }

    private void handleMessage(String message) {
        MessageType type = MessageType.fromString(message);
        String data = MessageType.getData(message);

        // Получаем игрока
        Player player = playerId == 0 ? gameState.getPlayer1() : gameState.getPlayer2();

        switch (type) {
            case MOVE:
                // Команда движения
                if (gameState.isRoundActive()) {
                    player.setMovement(data);
                }
                break;

            case JUMP:
                // Команда прыжка
                if (gameState.isRoundActive()) {
                    player.jump();
                }
                break;

            case SHOOT:
                // Команда стрельбы
                if (gameState.isRoundActive()) {
                    String[] coords = data.split(",");
                    float targetX = Float.parseFloat(coords[0]);
                    float targetY = Float.parseFloat(coords[1]);
                    player.shoot(targetX, targetY);
                }
                break;

            case POWERUP_SELECTED:
                // Выбор усиления
                Powerup selectedPowerup = Powerup.deserialize(data);
                player.applyPowerup(selectedPowerup);
                System.out.println("Player " + playerId + " chose: " + selectedPowerup.getName()
                        + " (" + selectedPowerup.getRarity()
                        + ")");
                powerupChosen = true;

                // Уведомляем о выборе усиления
                if (onAllPowerupsChosen != null) {
                    onAllPowerupsChosen.run();
                }
                break;

            default:
                System.out.println("Unknown message type: " + type);
                break;
        }
    }

    private void handlePlayerDisconnect() {
        if (onPlayerDisconnect != null) {
            onPlayerDisconnect.run();
        }
    }

    public void send(MessageType type, String data) {
        if (out != null) {
            String message = data.isEmpty() ? type.name() : type.name() + ":" + data;
            out.println(message);
        }
    }

    public void close() throws IOException {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

    public boolean isPowerupChosen() {
        return powerupChosen;
    }

    public void resetPowerupChoice() {
        this.powerupChosen = false;
    }

    public int getPlayerId() {
        return playerId;
    }

    // Сеттеры для callback'ов

    public void setOnPlayerDisconnect(Runnable callback) {
        this.onPlayerDisconnect = callback;
    }

    public void setOnAllPowerupsChosen(Runnable callback) {
        this.onAllPowerupsChosen = callback;
    }

    @FunctionalInterface
    public interface BooleanSupplier {
        boolean getAsBoolean();
    }
}
