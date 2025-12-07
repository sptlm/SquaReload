package kfu.itis.maslennikov.server;

import kfu.itis.maslennikov.model.entity.GameMap;
import kfu.itis.maslennikov.model.GameState;
import kfu.itis.maslennikov.model.entity.Player;
import kfu.itis.maslennikov.protocol.MessageType;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class GameServer {
    private int port;
    private int totalCycles;
    private int currentCycle = 0;
    private ServerSocket serverSocket;
    private List<ClientHandler> clients = new ArrayList<>();
    private GameState gameState;
    private boolean running = true;
    
    // Счетчики побед в раундах и циклах
    private int[] winsInCycle = new int[2];
    private int[] totalCycleWins = new int[2]; // Победы в циклах
    
    public GameServer(int port, int totalCycles) {
        this.port = port;
        this.totalCycles = totalCycles;
        this.gameState = new GameState();
    }
    
    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Server started on port " + port);
            System.out.println("Total cycles: " + totalCycles);
            
            while (clients.size() < 2 && running) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket, clients.size());
                clients.add(handler);
                new Thread(handler).start();
                System.out.println("Player " + clients.size() + " connected");
            }
            
            for (int i = 0; i < clients.size(); i++) {
                clients.get(i).send(MessageType.PLAYER_ID, String.valueOf(i));
            }
            
            startNewCycle();
            startGameLoop();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void startNewCycle() {
        currentCycle++;
        winsInCycle[0] = 0;
        winsInCycle[1] = 0;
        
        GameMap map = GameMap.getRandomMap();
        broadcast(MessageType.NEW_CYCLE, currentCycle + ":" + map.getTypeName());
        startNewRound(map.getTypeName());
    }
    
    private void startNewRound(String map) {
        gameState.resetRound(map);
        broadcast(MessageType.NEW_ROUND, map);
        broadcast(MessageType.GAME_STATE, gameState.serialize());
    }
    
    private void startGameLoop() {
        ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);
        executor.scheduleAtFixedRate(() -> {
            if (gameState.isRoundActive()) {
                gameState.update();
                
                if (gameState.getPlayer1().getHealth() <= 0 ||
                    gameState.getPlayer2().getHealth() <= 0) {
                    handleRoundEnd();
                }
                
                broadcast(MessageType.GAME_STATE, gameState.serialize());
            }
        }, 0, 16, TimeUnit.MILLISECONDS);
    }
    
    private void handleRoundEnd() {
        gameState.setRoundActive(false);
        int winner = gameState.getPlayer1().getHealth() > 0 ? 0 : 1;
        winsInCycle[winner]++;
        
        broadcast(MessageType.ROUND_END, String.valueOf(winner));
        
        if (winsInCycle[winner] >= 2) {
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
        // Увеличиваем счетчик побед в циклах
        totalCycleWins[winner]++;
        gameState.getPlayer1().setTotalWins(totalCycleWins[0]);
        gameState.getPlayer2().setTotalWins(totalCycleWins[1]);
        
        broadcast(MessageType.CYCLE_END, String.valueOf(winner));
        
        String powerups1 = generatePowerups();
        String powerups2 = generatePowerups();
        
        clients.get(0).send(MessageType.POWERUP_CHOICE, powerups1);
        clients.get(1).send(MessageType.POWERUP_CHOICE, powerups2);
    }
    
    private String generatePowerups() {
        String[] types = {"SIZE", "SPEED", "HEALTH", "BULLET_SPEED", "FIRE_RATE", "DAMAGE"};
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < 3; i++) {
            String type = types[random.nextInt(types.length)];
            float value = 1.0f + (type.equals("SIZE") ? -0.05f -random.nextFloat() * 0.15f : 0.1f + random.nextFloat() * 0.3f );
            
            if (i > 0) sb.append(",");
            sb.append(type).append(":").append(value);
        }
        
        return sb.toString();
    }
    
    private synchronized void bothPlayersChosePowerups() {
        if (currentCycle >= totalCycles) {
            int finalScore1 = totalCycleWins[0];
            int finalScore2 = totalCycleWins[1];
            broadcast(MessageType.GAME_END, finalScore1 + ":" + finalScore2);
            
            new Thread(() -> {
                try {
                    Thread.sleep(10000);
                    shutdown();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        } else {
            try {
                Thread.sleep(2000);
                startNewCycle();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void broadcast(MessageType type, String data) {
        for (ClientHandler client : clients) {
            client.send(type, data);
        }
    }
    
    public void shutdown() {
        running = false;
        try {
            for (ClientHandler client : clients) {
                client.close();
            }
            if (serverSocket != null) {
                serverSocket.close();
            }
            System.out.println("Server shut down");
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
                while ((message = in.readLine()) != null) {
                    handleMessage(message);
                }
            } catch (IOException e) {
                System.out.println("Player " + playerId + " disconnected");
            }
        }
        
        private void handleMessage(String message) {
            MessageType type = MessageType.fromString(message);
            String data = MessageType.getData(message);
            Player player = playerId == 0 ? gameState.getPlayer1() : gameState.getPlayer2();
            
            switch (type) {
                case MOVE:
                    player.setMovement(data);
                    break;
                case JUMP:
                    player.jump();
                    break;
                case SHOOT:
                    String[] coords = data.split(",");
                    float targetX = Float.parseFloat(coords[0]);
                    float targetY = Float.parseFloat(coords[1]);
                    player.shoot(targetX, targetY);
                    break;
                case POWERUP_SELECTED:
                    String[] powerup = data.split(":");
                    player.applyPowerup(powerup[0], Float.parseFloat(powerup[1]));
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
                for (ClientHandler client : clients) {
                    client.powerupChosen = false;
                }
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
