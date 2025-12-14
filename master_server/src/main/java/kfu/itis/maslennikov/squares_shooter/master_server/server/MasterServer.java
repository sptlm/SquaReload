package kfu.itis.maslennikov.squares_shooter.master_server.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import kfu.itis.maslennikov.squares_shooter.master_server.protocol.MessageType;

public class MasterServer {
    private static final int PORT = 54545;
    private ServerSocket serverSocket;
    private boolean running = true;

    // Список комнат: roomId -> GameRoom
    private final Map<String, GameRoom> rooms = new ConcurrentHashMap<>();

    // Список клиентов в лобби
    private final List<ClientConnection> lobbyClients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        new MasterServer().start();
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("Master Server started on port " + PORT);

            while (running) {
                Socket socket = serverSocket.accept();
                System.out.println("New client connected: " + socket.getInetAddress());
                ClientConnection client = new ClientConnection(socket);
                Thread clientThread = new Thread(client);
                clientThread.setDaemon(true);
                clientThread.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private synchronized String createRoom(String roomName, int totalCycles, int roundsPerCycle, int powerupsPerCycle) {
        String roomId = UUID.randomUUID().toString().substring(0, 8);
        // Находим свободный порт для игрового сервера
        int gamePort = findFreePort();
        GameRoom room = new GameRoom(roomId, roomName, gamePort, totalCycles, roundsPerCycle, powerupsPerCycle);
        rooms.put(roomId, room);

        // Запускаем игровой сервер в отдельном потоке
        room.start();

        System.out.println("Room created: " + roomName + " (ID: " + roomId + ", Port: " + gamePort + ")");

        // Уведомляем всех клиентов о новой комнате
        broadcastRoomList();

        return roomId + ":" + gamePort;
    }

    private synchronized void removeRoom(String roomId) {
        GameRoom room = rooms.remove(roomId);
        if (room != null) {
            room.shutdown();
            System.out.println("Room removed: " + roomId);
            broadcastRoomList();
        }
    }

    private String getRoomList() {
        if (rooms.isEmpty()) {
            return "EMPTY";
        }

        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (GameRoom room : rooms.values()) {
            if (i > 0) sb.append("|");
            sb.append(room.getRoomId())
                    .append(";")
                    .append(room.getRoomName())
                    .append(";")
                    .append(room.getPlayerCount())
                    .append(";")
                    .append(room.getMaxPlayers())
                    .append(";")
                    .append(room.getPort());
            i++;
        }

        return sb.toString();
    }

    private void broadcastRoomList() {
        String roomList = getRoomList();
        for (ClientConnection client : lobbyClients) {
            client.send(MessageType.ROOM_LIST + ":" + roomList);
        }
    }

    private int findFreePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException e) {
            return 12345 + new Random().nextInt(10000);
        }
    }

    class ClientConnection implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;

        public ClientConnection(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                lobbyClients.add(this);

                // Отправляем текущий список комнат
                send(MessageType.ROOM_LIST + ":" + getRoomList());

                String message;
                while ((message = in.readLine()) != null) {
                    handleMessage(message);
                }
            } catch (IOException e) {
                System.out.println("Client disconnected");
            } finally {
                lobbyClients.remove(this);
                close();
            }
        }

        private void handleMessage(String message) {
            MessageType messageType = MessageType.fromString(message);
            String data = MessageType.getData(message);

            switch (messageType) {
                case CREATE_ROOM:
                    // Формат: roomName;totalCycles;roundsPerCycle;powerupsPerCycle
                    String[] params = data.split(";");
                    String roomName = params[0];
                    int totalCycles = Integer.parseInt(params[1]);
                    int roundsPerCycle = Integer.parseInt(params[2]);
                    int powerupsPerCycle = Integer.parseInt(params[3]);
                    String roomInfo = createRoom(roomName, totalCycles, roundsPerCycle, powerupsPerCycle);
                    send(MessageType.ROOM_CREATED + ":" + roomInfo);
                    break;
                case GET_ROOMS:
                    send(MessageType.ROOM_LIST + ":" + getRoomList());
                    break;
                case ROOM_FINISHED:
                    // Игровой сервер уведомляет об окончании игры
                    removeRoom(data);
                    break;
            }
        }

        public void send(String message) {
            if (out != null) {
                out.println(message);
            }
        }

        public void close() {
            try {
                if (socket != null) socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    class GameRoom {
        private String roomId;
        private String roomName;
        private int port;
        private int totalCycles;
        private int roundsPerCycle;
        private int powerupsPerCycle;
        private final int maxPlayers = 2;
        private GameServer gameServer;
        private Thread serverThread;

        public GameRoom(
                String roomId, String roomName, int port, int totalCycles, int roundsPerCycle, int powerupsPerCycle) {
            this.roomId = roomId;
            this.roomName = roomName;
            this.port = port;
            this.totalCycles = totalCycles;
            this.roundsPerCycle = roundsPerCycle;
            this.powerupsPerCycle = powerupsPerCycle;
        }

        public void start() {
            gameServer = new GameServer(port, totalCycles, roundsPerCycle, powerupsPerCycle);
            gameServer.setOnGameFinishedCallback(() -> {
                System.out.println("- Game finished in room " + roomId);
                removeRoom(roomId);
            });

            // Запускаем игровой сервер в отдельном потоке
            serverThread = new Thread(
                    () -> {
                        System.out.println("- Starting GameServer for room " + roomId + " on port " + port);
                        gameServer.start();
                    },
                    "GameServer-" + roomId);
            serverThread.setDaemon(false);
            serverThread.start();
        }

        public void shutdown() {
            if (gameServer != null) {
                gameServer.shutdown();
            }
        }

        public String getRoomId() {
            return roomId;
        }

        public String getRoomName() {
            return roomName;
        }

        public int getPort() {
            return port;
        }

        public int getPlayerCount() {
            return gameServer != null ? gameServer.getPlayerCount() : 0;
        }

        public int getMaxPlayers() {
            return maxPlayers;
        }
    }
}
