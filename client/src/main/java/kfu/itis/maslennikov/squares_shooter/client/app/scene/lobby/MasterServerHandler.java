package kfu.itis.maslennikov.squares_shooter.client.app.scene.lobby;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.application.Platform;
import kfu.itis.maslennikov.squares_shooter.client.client.MasterServerConnectionThread;
import kfu.itis.maslennikov.squares_shooter.client.model.entity.RoomInfo;
import kfu.itis.maslennikov.squares_shooter.client.protocol.MessageType;

/**
 * Класс для управления подключением к мастер-серверу. Обрабатывает сетевое взаимодействие, парсинг сообщений и
 * управление соединением.
 */
public class MasterServerHandler {

    // Адрес и порт мастер-сервера
    private final String masterServerHost;
    private final int masterServerPort;

    // Поток подключения к мастер-серверу
    private MasterServerConnectionThread connectionThread;

    // Callback'и для событий
    private Consumer<String> onStatusUpdate; // Обновление статуса (текст, цвет)
    private Consumer<List<RoomInfo>> onRoomListUpdate; // Обновление списка комнат
    private Consumer<RoomConnectionInfo> onRoomCreated; // Комната создана
    private Consumer<String> onError; // Ошибка подключения

    public MasterServerHandler(String host, int port) {
        this.masterServerHost = host;
        this.masterServerPort = port;
    }

    public void connect() {
        connectionThread = new MasterServerConnectionThread(masterServerHost, masterServerPort);

        // Callback для успешного подключения
        connectionThread.setOnConnected(() -> {
            if (onStatusUpdate != null) {
                Platform.runLater(() -> onStatusUpdate.accept("Connected to master server"));
            }
        });

        // Callback для получения сообщений от сервера
        connectionThread.setOnMessageReceived(this::handleServerMessage);

        // Callback для ошибок
        connectionThread.setOnError(error -> {
            if (onStatusUpdate != null) {
                Platform.runLater(() -> onStatusUpdate.accept("Connection error"));
            }
            if (onError != null) {
                String errorMessage = "Could not connect to master server:\n" + error
                        + "\n\nMake sure the master server is running on "
                        + masterServerHost
                        + ":" + masterServerPort;
                Platform.runLater(() -> onError.accept(errorMessage));
            }
        });

        // Callback для отключения
        connectionThread.setOnDisconnected(() -> {
            if (onStatusUpdate != null) {
                Platform.runLater(() -> onStatusUpdate.accept("Disconnected from master server"));
            }
        });

        // Запускаем поток подключения
        connectionThread.start();
    }

    public void disconnect() {
        if (connectionThread != null) {
            connectionThread.disconnect();
            connectionThread = null;
        }
    }

    public boolean isConnected() {
        return connectionThread != null && connectionThread.isConnected();
    }

    public void requestRoomList() {
        if (isConnected()) {
            connectionThread.sendMessage(MessageType.GET_ROOMS + ":");
        } else {
            if (onError != null) {
                Platform.runLater(() -> onError.accept("Not connected to master server"));
            }
        }
    }

    public void createRoom(String roomName, int totalCycles, int roundsPerCycle, int powerupsPerCycle) {
        if (isConnected()) {
            String request = MessageType.CREATE_ROOM + ":" + roomName
                    + ";" + totalCycles
                    + ";" + roundsPerCycle
                    + ";" + powerupsPerCycle;
            connectionThread.sendMessage(request);
        } else {
            if (onError != null) {
                Platform.runLater(() -> onError.accept("Not connected to master server"));
            }
        }
    }

    private void handleServerMessage(String message) {
        MessageType messageType = MessageType.fromString(message);
        String data = MessageType.getData(message);

        switch (messageType) {
            case ROOM_LIST:
                // Получен список комнат
                handleRoomList(data);
                break;

            case ROOM_CREATED:
                // Комната создана
                handleRoomCreated(data);
                break;

            default:
                System.out.println("Unknown message type: " + messageType);
                break;
        }
    }

    private void handleRoomList(String data) {
        List<RoomInfo> rooms = new ArrayList<>();

        // Если список не пустой, парсим комнаты
        if (!data.equals("EMPTY")) {
            String[] roomsArray = data.split("\\|");

            for (String roomData : roomsArray) {
                String[] parts = roomData.split(";");

                if (parts.length >= 5) {
                    String roomId = parts[0];
                    String roomName = parts[1];
                    int playerCount = Integer.parseInt(parts[2]);
                    int maxPlayers = Integer.parseInt(parts[3]);
                    int port = Integer.parseInt(parts[4]);

                    rooms.add(new RoomInfo(roomId, roomName, playerCount, maxPlayers, port));
                }
            }
        }

        // Уведомляем об обновлении списка
        if (onRoomListUpdate != null) {
            Platform.runLater(() -> onRoomListUpdate.accept(rooms));
        }
    }

    private void handleRoomCreated(String data) {
        String[] roomInfo = data.split(":");
        String roomId = roomInfo[0];
        int port = Integer.parseInt(roomInfo[1]);

        // Уведомляем о создании комнаты
        if (onRoomCreated != null) {
            RoomConnectionInfo connectionInfo = new RoomConnectionInfo(masterServerHost, port, roomId);
            Platform.runLater(() -> onRoomCreated.accept(connectionInfo));
        }
    }

    // Сеттеры для callback'ов

    public void setOnStatusUpdate(Consumer<String> callback) {
        this.onStatusUpdate = callback;
    }

    public void setOnRoomListUpdate(Consumer<List<RoomInfo>> callback) {
        this.onRoomListUpdate = callback;
    }

    public void setOnRoomCreated(Consumer<RoomConnectionInfo> callback) {
        this.onRoomCreated = callback;
    }

    public void setOnError(Consumer<String> callback) {
        this.onError = callback;
    }

    /** Класс для хранения информации о подключении к комнате */
    public static class RoomConnectionInfo {
        private final String host;
        private final int port;
        private final String roomId;

        public RoomConnectionInfo(String host, int port, String roomId) {
            this.host = host;
            this.port = port;
            this.roomId = roomId;
        }

        public String getHost() {
            return host;
        }

        public int getPort() {
            return port;
        }

        public String getRoomId() {
            return roomId;
        }
    }
}
