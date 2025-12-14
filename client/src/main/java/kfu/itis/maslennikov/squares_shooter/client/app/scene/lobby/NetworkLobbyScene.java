package kfu.itis.maslennikov.squares_shooter.client.app.scene.lobby;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import kfu.itis.maslennikov.squares_shooter.client.app.SceneManager;
import kfu.itis.maslennikov.squares_shooter.client.model.ConnectionConfig;
import kfu.itis.maslennikov.squares_shooter.client.model.entity.RoomInfo;

/** Главный класс сетевого лобби. Координирует работу UI (LobbyUI) и сетевой логики (MasterServerHandler). */
public class NetworkLobbyScene {

    // Константы подключения к мастер-серверу
    private static final String MASTER_SERVER_HOST = "localhost";
    private static final int MASTER_SERVER_PORT = 54545;

    // Менеджер сцен для навигации
    private final SceneManager sceneManager;

    // Компоненты лобби
    private final LobbyUI lobbyUI;
    private final MasterServerHandler serverHandler;

    public NetworkLobbyScene(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        this.lobbyUI = new LobbyUI();
        this.serverHandler = new MasterServerHandler(MASTER_SERVER_HOST, MASTER_SERVER_PORT);

        // Настраиваем взаимодействие между компонентами
        setupCallbacks();
    }

    public Scene createScene() {
        // Создаём UI
        Scene scene = lobbyUI.createScene();

        // Подключаемся к мастер-серверу
        serverHandler.connect();

        return scene;
    }

    private void setupCallbacks() {
        // ========== Callback'и от UI к логике ==========

        // Кнопка "Create Room"
        lobbyUI.setOnCreateRoom(() -> {
            lobbyUI.showCreateRoomDialog();
        });

        // Подтверждение создания комнаты
        lobbyUI.setOnRoomCreateConfirmed(params -> {
            serverHandler.createRoom(
                    params.getRoomName(),
                    params.getTotalCycles(),
                    params.getRoundsPerCycle(),
                    params.getPowerupsPerCycle());
        });

        // Кнопка "Join Room"
        lobbyUI.setOnJoinRoom(() -> {
            joinSelectedRoom();
        });

        // Кнопка "Refresh"
        lobbyUI.setOnRefresh(() -> {
            refreshRoomList();
        });

        // Кнопка "Back"
        lobbyUI.setOnBack(() -> {
            serverHandler.disconnect();
            sceneManager.showMainMenu();
        });

        // ========== Callback'и от сетевого обработчика к UI ==========

        // Обновление статуса подключения
        serverHandler.setOnStatusUpdate(status -> {
            Color statusColor = getStatusColor(status);
            lobbyUI.updateStatus(status, statusColor);
        });

        // Обновление списка комнат
        serverHandler.setOnRoomListUpdate(rooms -> {
            lobbyUI.updateRoomList(rooms);
        });

        // Комната создана - подключаемся к ней
        serverHandler.setOnRoomCreated(connectionInfo -> {
            serverHandler.disconnect();
            ConnectionConfig config = new ConnectionConfig(connectionInfo.getHost(), connectionInfo.getPort());
            sceneManager.startGame(config);
        });

        // Ошибка подключения
        serverHandler.setOnError(errorMessage -> {
            lobbyUI.showError("Connection Error", errorMessage);
        });
    }

    private void joinSelectedRoom() {
        RoomInfo selected = lobbyUI.getSelectedRoom();

        if (selected != null) {
            serverHandler.disconnect();

            // Запускаем подключение в следующем кадре UI
            Platform.runLater(() -> {
                ConnectionConfig config = new ConnectionConfig(MASTER_SERVER_HOST, selected.getPort());
                sceneManager.startGame(config);
            });
        }
    }

    private void refreshRoomList() {
        if (serverHandler.isConnected()) {
            serverHandler.requestRoomList();
        } else {
            lobbyUI.showError("Connection Error", "Not connected to master server");
        }
    }

    private Color getStatusColor(String status) {
        if (status.contains("Connected")) {
            return Color.GREEN;
        } else if (status.contains("error")) {
            return Color.RED;
        } else if (status.contains("Disconnected")) {
            return Color.ORANGE;
        } else {
            return Color.GRAY;
        }
    }
}
