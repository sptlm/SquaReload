package kfu.itis.maslennikov.squares_shooter.master_server.server;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import kfu.itis.maslennikov.squares_shooter.master_server.model.GameState;
import kfu.itis.maslennikov.squares_shooter.master_server.model.PowerupRegistry;
import kfu.itis.maslennikov.squares_shooter.master_server.model.entity.GameMap;
import kfu.itis.maslennikov.squares_shooter.master_server.model.entity.Player;
import kfu.itis.maslennikov.squares_shooter.master_server.model.entity.Powerup;
import kfu.itis.maslennikov.squares_shooter.master_server.protocol.MessageType;

public class GameServer {
    private int port;
    private int totalCycles;
    private int roundsPerCycle; // Количество раундов для победы в цикле
    private int powerupsPerCycle; // Новый параметр - количество усилений
    private int currentCycle = 0;
    private ServerSocket serverSocket;
    private List<ClientHandler> clients = new ArrayList<>();
    private GameState gameState;
    private boolean running = true;
    private ScheduledExecutorService gameLoopExecutor;

    // Счетчики побед в раундах и циклах
    private int[] winsInCycle = new int[2];
    private int[] totalCycleWins = new int[2];

    // Для мастер сервера
    private Runnable onGameFinishedCallback;

    public void setOnGameFinishedCallback(Runnable callback) {
        this.onGameFinishedCallback = callback;
    }

    public int getPlayerCount() {
        return clients.size();
    }

    public GameServer(int port, int totalCycles, int roundsPerCycle, int powerupsPerCycle) {
        this.port = port;
        this.totalCycles = totalCycles;
        this.roundsPerCycle = roundsPerCycle;
        this.powerupsPerCycle = Math.max(1, powerupsPerCycle);
        this.gameState = new GameState();
        this.gameState.setRoundsToWin(roundsPerCycle);
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Server started on port " + port);
            System.out.println("Total cycles: " + totalCycles);
            System.out.println("Rounds per cycle: " + roundsPerCycle);
            System.out.println("Powerups per cycle: " + powerupsPerCycle);

            while (clients.size() < 2 && running) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket, clients.size());
                clients.add(handler);

                Thread clientThread = new Thread(handler);
                clientThread.setDaemon(true);
                clientThread.start();

                System.out.println("Player " + clients.size() + " connected");
            }

            if (!running) {
                return;
            }

            for (int i = 0; i < clients.size(); i++) {
                clients.get(i).send(MessageType.PLAYER_ID, String.valueOf(i));
            }

            startNewCycle();
            startGameLoop();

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
            if (onGameFinishedCallback != null) {
                onGameFinishedCallback.run();
            }
        }
    }

    private void startNewCycle() {
        currentCycle++;
        winsInCycle[0] = 0;
        winsInCycle[1] = 0;

        GameMap map = GameMap.getRandomMap();
        broadcast(MessageType.NEW_CYCLE, currentCycle + ":" + map.getTypeName() + ":" + roundsPerCycle);
        startNewRound(map.getTypeName());
    }

    private void startNewRound(String map) {
        gameState.resetRound(map);
        broadcast(MessageType.NEW_ROUND, map);
        broadcast(MessageType.GAME_STATE, gameState.serialize());
    }

    private void startGameLoop() {
        gameLoopExecutor = Executors.newScheduledThreadPool(1);
        gameLoopExecutor.scheduleAtFixedRate(
                () -> {
                    //                    if (!running) {
                    //                        return;
                    //                    }

                    if (gameState.isRoundActive()) {
                        gameState.update();

                        if (gameState.getPlayer1().getHealth() <= 0
                                || gameState.getPlayer2().getHealth() <= 0) {
                            handleRoundEnd();
                        }
                    }

                    broadcast(MessageType.GAME_STATE, gameState.serialize());
                },
                0,
                16,
                TimeUnit.MILLISECONDS);
    }

    private void handleRoundEnd() {
        gameState.setRoundActive(false);
        int winner = gameState.getPlayer1().getHealth() > 0 ? 0 : 1;
        winsInCycle[winner]++;

        // Отправляем результат раунда с текущим счётом
        broadcast(MessageType.GAME_STATE, gameState.serialize());
        broadcast(MessageType.ROUND_END, winner + ":" + winsInCycle[0] + ":" + winsInCycle[1]);

        if (winsInCycle[winner] >= roundsPerCycle) {
            handleCycleEnd(winner);
        } else {
            try {
                Thread.sleep(3000);
                startNewRound(gameState.getCurrentMapName());
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void handleCycleEnd(int winner) {
        totalCycleWins[winner]++;
        gameState.getPlayer1().setTotalWins(totalCycleWins[0]);
        gameState.getPlayer2().setTotalWins(totalCycleWins[1]);

        broadcast(MessageType.CYCLE_END, String.valueOf(winner));

        if (currentCycle >= totalCycles) {
            try {
                Thread.sleep(2000);
                int finalScore1 = totalCycleWins[0];
                int finalScore2 = totalCycleWins[1];
                broadcast(MessageType.GAME_END, finalScore1 + ":" + finalScore2);
                Thread.sleep(3000);
                shutdown();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        } else {
            try {
                Thread.sleep(2000);

                List<Powerup> powerups1 = PowerupRegistry.getRandomPowerups(powerupsPerCycle);
                List<Powerup> powerups2 = PowerupRegistry.getRandomPowerups(powerupsPerCycle);

                String powerupsData1 = serializePowerups(powerups1);
                String powerupsData2 = serializePowerups(powerups2);

                clients.get(0).send(MessageType.POWERUP_CHOICE, powerupsData1);
                clients.get(1).send(MessageType.POWERUP_CHOICE, powerupsData2);

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    // Формат: powerup1_data;powerup2_data;powerup3_data
    private String serializePowerups(List<Powerup> powerups) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < powerups.size(); i++) {
            if (i > 0) sb.append(";");
            sb.append(powerups.get(i).serialize());
        }
        return sb.toString();
    }

    private synchronized void bothPlayersChosePowerups() {
        for (ClientHandler client : clients) {
            client.powerupChosen = false;
        }

        try {
            Thread.sleep(2000);
            startNewCycle();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void broadcast(MessageType type, String data) {
        for (ClientHandler client : clients) {
            client.send(type, data);
        }
    }

    public void shutdown() {
        System.out.println("Shutting down server...");
        running = false;

        try {
            if (gameLoopExecutor != null && !gameLoopExecutor.isShutdown()) {
                System.out.println("Stopping game loop executor...");
                gameLoopExecutor.shutdownNow();

                try {
                    if (!gameLoopExecutor.awaitTermination(2, TimeUnit.SECONDS)) {
                        System.out.println("Game loop executor didn't terminate in time");
                    } else {
                        System.out.println("Game loop executor stopped");
                    }
                } catch (InterruptedException e) {
                    System.out.println("Interrupted while waiting for executor termination");
                    gameLoopExecutor.shutdownNow();
                    Thread.currentThread().interrupt();
                }
            }

            System.out.println("Closing client connections...");
            for (ClientHandler client : clients) {
                try {
                    client.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            clients.clear();

            if (serverSocket != null && !serverSocket.isClosed()) {
                System.out.println("Closing server socket...");
                serverSocket.close();
            }

            System.out.println("Server shut down successfully");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    class ClientHandler implements Runnable {
        private Socket socket;
        private int playerId;
        private PrintWriter out;
        private BufferedReader in;
        private boolean powerupChosen = false;

        public ClientHandler(Socket socket, int playerId) {
            this.socket = socket;
            this.playerId = playerId;
        }

        @Override
        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                String message;
                while ((message = in.readLine()) != null && running) {
                    handleMessage(message);
                }

                if (running) {
                    System.out.println("Player " + playerId + " disconnected (connection closed)");
                    handlePlayerDisconnect();
                }

            } catch (IOException e) {
                if (running) {
                    System.out.println("Player " + playerId + " disconnected (connection lost)");
                    handlePlayerDisconnect();
                }
            }
        }

        private void handlePlayerDisconnect() {
            broadcast(MessageType.GAME_END, "-1:-1");
            shutdown();
        }

        private void handleMessage(String message) {
            MessageType type = MessageType.fromString(message);
            String data = MessageType.getData(message);

            Player player = playerId == 0 ? gameState.getPlayer1() : gameState.getPlayer2();

            switch (type) {
                case MOVE:
                    if (gameState.isRoundActive()) {
                        player.setMovement(data);
                    }
                    break;
                case JUMP:
                    if (gameState.isRoundActive()) {
                        player.jump();
                    }
                    break;
                case SHOOT:
                    if (gameState.isRoundActive()) {
                        String[] coords = data.split(",");
                        float targetX = Float.parseFloat(coords[0]);
                        float targetY = Float.parseFloat(coords[1]);
                        player.shoot(targetX, targetY);
                    }
                    break;
                case POWERUP_SELECTED:
                    Powerup selectedPowerup = Powerup.deserialize(data);
                    player.applyPowerup(selectedPowerup);

                    System.out.println("Player " + playerId + " chose: " + selectedPowerup.getName() + " ("
                            + selectedPowerup.getRarity() + ")");

                    powerupChosen = true;
                    checkBothPowerupsChosen();
                    break;
            }
        }

        private void checkBothPowerupsChosen() {
            boolean allChosen = true;
            for (ClientHandler client : clients) {
                if (!client.powerupChosen) {
                    allChosen = false;
                    break;
                }
            }

            if (allChosen) {
                bothPlayersChosePowerups();
            }
        }

        public void send(MessageType type, String data) {
            if (out != null) {
                String message = data.isEmpty() ? type.name() : type.name() + ":" + data;
                out.println(message);
            }
        }

        public void close() throws IOException {
            if (socket != null) {
                socket.close();
            }
        }
    }
}
