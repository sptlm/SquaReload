package kfu.itis.maslennikov.squares_shooter.client.app.scene;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import kfu.itis.maslennikov.squares_shooter.client.app.SceneManager;
import kfu.itis.maslennikov.squares_shooter.client.client.MasterServerConnectionThread;
import kfu.itis.maslennikov.squares_shooter.client.model.ConnectionConfig;
import kfu.itis.maslennikov.squares_shooter.client.model.entity.RoomInfo;
import kfu.itis.maslennikov.squares_shooter.client.protocol.MessageType;

public class NetworkLobbyScene {
    private static final String MASTER_SERVER_HOST = "localhost"; // IP центрального сервера
    private static final int MASTER_SERVER_PORT = 54545;

    private final SceneManager sceneManager;
    private MasterServerConnectionThread connectionThread;
    private TableView<RoomInfo> roomTable;
    private Label statusLabel;

    public NetworkLobbyScene(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Заголовок
        VBox topBox = new VBox(10);
        topBox.setAlignment(Pos.CENTER);
        Label titleLabel = new Label("Network Lobby");
        titleLabel.setFont(Font.font(28));
        statusLabel = new Label("Connecting to master server...");
        statusLabel.setTextFill(Color.GRAY);
        topBox.getChildren().addAll(titleLabel, statusLabel);
        root.setTop(topBox);

        // Таблица комнат
        roomTable = new TableView<>();
        TableColumn<RoomInfo, String> nameCol = new TableColumn<>("Room Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("roomName"));
        nameCol.setPrefWidth(300);

        TableColumn<RoomInfo, String> playersCol = new TableColumn<>("Players");
        playersCol.setCellValueFactory(new PropertyValueFactory<>("players"));
        playersCol.setPrefWidth(100);

        roomTable.getColumns().addAll(nameCol, playersCol);
        roomTable.setPlaceholder(new Label("No rooms available"));
        root.setCenter(roomTable);

        // Кнопки
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(15, 0, 0, 0));

        Button createButton = new Button("Create Room");
        createButton.setPrefWidth(150);
        createButton.setOnAction(e -> showCreateRoomDialog());

        Button joinButton = new Button("Join Room");
        joinButton.setPrefWidth(150);
        joinButton.setOnAction(e -> joinSelectedRoom());
        joinButton.setDisable(true);

        Button refreshButton = new Button("Refresh");
        refreshButton.setPrefWidth(150);
        refreshButton.setOnAction(e -> refreshRoomList());

        Button backButton = new Button("Back");
        backButton.setPrefWidth(150);
        backButton.setOnAction(e -> {
            disconnect();
            sceneManager.showMainMenu();
        });

        roomTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            joinButton.setDisable(newVal == null);
        });

        buttonBox.getChildren().addAll(createButton, joinButton, refreshButton, backButton);
        root.setBottom(buttonBox);

        // Подключаемся к центральному серверу
        connectToMasterServer();

        return new Scene(root, 600, 600);
    }

    private void connectToMasterServer() {
        connectionThread = new MasterServerConnectionThread(MASTER_SERVER_HOST, MASTER_SERVER_PORT);

        // Callback для успешного подключения
        connectionThread.setOnConnected(() -> {
            statusLabel.setText("Connected to master server");
            statusLabel.setTextFill(Color.GREEN);
        });

        // Callback для получения сообщений
        connectionThread.setOnMessageReceived(this::handleServerMessage);

        // Callback для ошибок
        connectionThread.setOnError(error -> {
            statusLabel.setText("Connection error");
            statusLabel.setTextFill(Color.RED);
            showError(
                    "Connection Error",
                    "Could not connect to master server:\n" + error + "\n\nMake sure the master server is running on "
                            + MASTER_SERVER_HOST
                            + ":" + MASTER_SERVER_PORT);
        });

        // Callback для отключения
        connectionThread.setOnDisconnected(() -> {
            statusLabel.setText("Disconnected from master server");
            statusLabel.setTextFill(Color.ORANGE);
        });

        // Запускаем поток
        connectionThread.start();
    }

    private void handleServerMessage(String message) {
        MessageType messageType = MessageType.fromString(message);
        String data = MessageType.getData(message);

        switch (messageType) {
            case ROOM_LIST:
                updateRoomList(data);
                break;
            case ROOM_CREATED:
                // Формат: roomId:port
                String[] roomInfo = data.split(":");
                String roomId = roomInfo[0];
                int port = Integer.parseInt(roomInfo[1]);
                // Подключаемся к созданной комнате
                disconnect();
                ConnectionConfig config = new ConnectionConfig(MASTER_SERVER_HOST, port);
                sceneManager.startGame(config);
                break;
        }
    }

    private void updateRoomList(String data) {
        roomTable.getItems().clear();
        if (data.equals("EMPTY")) {
            return;
        }

        String[] rooms = data.split("\\|");
        for (String roomData : rooms) {
            String[] parts = roomData.split(";");
            if (parts.length >= 5) {
                String roomId = parts[0];
                String roomName = parts[1];
                int playerCount = Integer.parseInt(parts[2]);
                int maxPlayers = Integer.parseInt(parts[3]);
                int port = Integer.parseInt(parts[4]);
                roomTable.getItems().add(new RoomInfo(roomId, roomName, playerCount, maxPlayers, port));
            }
        }
    }

    private void showCreateRoomDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create Room");
        dialog.setHeaderText("Create a new game room");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField roomNameField = new TextField("My Room");
        TextField cyclesField = new TextField("3");
        TextField roundsField = new TextField("2");
        TextField powerupsField = new TextField("3");

        grid.add(new Label("Room Name:"), 0, 0);
        grid.add(roomNameField, 1, 0);
        grid.add(new Label("Total Cycles:"), 0, 1);
        grid.add(cyclesField, 1, 1);
        grid.add(new Label("Rounds per Cycle:"), 0, 2);
        grid.add(roundsField, 1, 2);
        grid.add(new Label("Powerups per Cycle:"), 0, 3);
        grid.add(powerupsField, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    String roomName = roomNameField.getText();
                    int totalCycles = Integer.parseInt(cyclesField.getText());
                    int roundsPerCycle = Integer.parseInt(roundsField.getText());
                    int powerupsPerCycle = Integer.parseInt(powerupsField.getText());

                    // Валидация
                    if (roomName.trim().isEmpty()) {
                        showError("Invalid Input", "Room name cannot be empty");
                        return;
                    }

                    // Отправляем запрос на создание комнаты
                    String request = MessageType.CREATE_ROOM + ":" + roomName + ";" + totalCycles + ";" + roundsPerCycle
                            + ";" + powerupsPerCycle;
                    if (connectionThread != null && connectionThread.isConnected()) {
                        connectionThread.sendMessage(request);
                    } else {
                        showError("Connection Error", "Not connected to master server");
                    }
                } catch (NumberFormatException e) {
                    showError("Invalid Input", "Please enter valid numbers");
                }
            }
        });
    }

    private void joinSelectedRoom() {
        RoomInfo selected = roomTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            disconnect();
            Platform.runLater(() -> {
                ConnectionConfig config = new ConnectionConfig(MASTER_SERVER_HOST, selected.getPort());
                sceneManager.startGame(config);
            });
        }
    }

    private void refreshRoomList() {
        if (connectionThread != null && connectionThread.isConnected()) {
            connectionThread.sendMessage(MessageType.GET_ROOMS + ":");
        } else {
            showError("Connection Error", "Not connected to master server");
        }
    }

    private void disconnect() {
        if (connectionThread != null) {
            connectionThread.disconnect();
            connectionThread = null;
        }
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
