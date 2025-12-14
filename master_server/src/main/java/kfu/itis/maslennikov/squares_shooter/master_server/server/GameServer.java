package kfu.itis.maslennikov.squares_shooter.master_server.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import kfu.itis.maslennikov.squares_shooter.master_server.model.GameState;
import kfu.itis.maslennikov.squares_shooter.master_server.protocol.MessageType;

/**
 * Главный класс игрового сервера. Координирует работу всех компонентов: подключение клиентов, игровой цикл, управление
 * раундами.
 */
public class GameServer {

    // Параметры сервера
    private final int port;
    private final int totalCycles;
    private final int roundsPerCycle;
    private final int powerupsPerCycle;

    // Сетевые компоненты
    private ServerSocket serverSocket;
    private final List<ClientHandler> clients = new ArrayList<>();

    // Флаг работы сервера
    private boolean running = true;

    // Состояние игры
    private final GameState gameState;

    // Компоненты системы
    private final GameLoop gameLoop;
    private final GameCycleManager cycleManager;

    // Callback для мастер-сервера
    private Runnable onGameFinishedCallback;

    /**
     * Конструктор
     *
     * @param port Порт сервера
     * @param totalCycles Общее количество циклов
     * @param roundsPerCycle Раундов для победы в цикле
     * @param powerupsPerCycle Усилений для выбора после цикла
     */
    public GameServer(int port, int totalCycles, int roundsPerCycle, int powerupsPerCycle) {
        this.port = port;
        this.totalCycles = totalCycles;
        this.roundsPerCycle = roundsPerCycle;
        this.powerupsPerCycle = powerupsPerCycle;

        // Инициализируем состояние игры
        this.gameState = new GameState();

        // Инициализируем компоненты
        this.gameLoop = new GameLoop(gameState);
        this.cycleManager = new GameCycleManager(totalCycles, roundsPerCycle, powerupsPerCycle, gameState);

        // Настраиваем взаимодействие между компонентами
        setupCallbacks();
    }

    private void setupCallbacks() {
        // Callback'и игрового цикла
        gameLoop.setOnRoundEnd(() -> cycleManager.handleRoundEnd());
        gameLoop.setOnStateUpdate(() -> broadcast(MessageType.GAME_STATE, gameState.serialize()));

        // Callback'и менеджера циклов
        cycleManager.setOnBroadcast(this::broadcast);
        cycleManager.setOnSendToPlayer(this::sendToPlayer);
        cycleManager.setOnGameFinished(this::shutdown);
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("=================================");
            System.out.println("Server started on port " + port);
            System.out.println("Total cycles: " + totalCycles);
            System.out.println("Rounds per cycle: " + roundsPerCycle);
            System.out.println("Powerups per cycle: " + powerupsPerCycle);
            System.out.println("=================================");
            System.out.println("Waiting for players...");

            // Ожидаем подключения двух игроков
            while (clients.size() < 2 && running) {
                Socket socket = serverSocket.accept();

                // Создаём обработчик для клиента
                ClientHandler handler = new ClientHandler(socket, clients.size(), gameState, () -> running);

                // Настраиваем callback'и клиента
                handler.setOnPlayerDisconnect(this::handlePlayerDisconnect);
                handler.setOnAllPowerupsChosen(this::checkAllPowerupsChosen);

                clients.add(handler);

                // Запускаем поток обработки клиента
                Thread clientThread = new Thread(handler);
                clientThread.setDaemon(true);
                clientThread.start();

                System.out.println("Player " + clients.size() + " connected");
            }

            if (!running) {
                return;
            }

            System.out.println("Both players connected! Starting game...");

            // Отправляем ID игрокам
            for (int i = 0; i < clients.size(); i++) {
                clients.get(i).send(MessageType.PLAYER_ID, String.valueOf(i));
            }

            // Запускаем игровой цикл
            gameLoop.start();

            // Начинаем первый цикл
            cycleManager.startNewCycle();

            // Удерживаем поток сервера активным
            while (running) {
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException e) {
                    System.out.println("GameServer: Interrupted");
                    break;
                }
            }

        } catch (SocketException e) {
            System.out.println("Socket closed, player awaiting finished");
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            // Уведомляем мастер-сервер о завершении игры
            if (onGameFinishedCallback != null) {
                onGameFinishedCallback.run();
            }
        }
    }

    private void handlePlayerDisconnect() {
        System.out.println("Player disconnected, ending game");
        broadcast(MessageType.GAME_END, "-1:-1");
        shutdown();
    }

    /** Проверяет, выбрали ли все игроки усиления */
    private void checkAllPowerupsChosen() {
        boolean allChosen = true;

        for (ClientHandler client : clients) {
            if (!client.isPowerupChosen()) {
                allChosen = false;
                break;
            }
        }

        if (allChosen) {
            // Сбрасываем флаги
            for (ClientHandler client : clients) {
                client.resetPowerupChoice();
            }

            // Запускаем новый цикл
            cycleManager.onBothPlayersChosePowerups();
        }
    }

    private void broadcast(MessageType type, String data) {
        for (ClientHandler client : clients) {
            client.send(type, data);
        }
    }

    private void sendToPlayer(int playerId, MessageType type, String data) {
        if (playerId >= 0 && playerId < clients.size()) {
            clients.get(playerId).send(type, data);
        }
    }

    public void shutdown() {
        System.out.println("=================================");
        System.out.println("Shutting down server...");
        running = false;

        try {
            // Останавливаем игровой цикл
            gameLoop.stop();

            // Закрываем соединения с клиентами
            System.out.println("Closing client connections...");
            for (ClientHandler client : clients) {
                try {
                    client.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            clients.clear();

            // Закрываем серверный сокет
            if (serverSocket != null && !serverSocket.isClosed()) {
                System.out.println("Closing server socket...");
                serverSocket.close();
            }

            System.out.println("Server shut down successfully");
            System.out.println("=================================");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getPlayerCount() {
        return clients.size();
    }

    /** Устанавливает callback для завершения игры (для мастер-сервера) */
    public void setOnGameFinishedCallback(Runnable callback) {
        this.onGameFinishedCallback = callback;
    }
}
