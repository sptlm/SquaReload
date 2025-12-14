package kfu.itis.maslennikov.squares_shooter.client.app.scene.lobby;

import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import kfu.itis.maslennikov.squares_shooter.client.model.entity.RoomInfo;

/** Класс для создания UI сетевого лобби. Отвечает за создание таблицы комнат, кнопок управления и диалоговых окон. */
public class LobbyUI {

    // UI компоненты
    private TableView<RoomInfo> roomTable;
    private Label statusLabel;
    private Button joinButton;

    // Callback'и для взаимодействия с логикой
    private Runnable onCreateRoom;
    private Runnable onJoinRoom;
    private Runnable onRefresh;
    private Runnable onBack;
    private Consumer<RoomCreateParams> onRoomCreateConfirmed;

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // Верхняя панель с заголовком и статусом
        VBox topBox = createTopPanel();
        root.setTop(topBox);

        // Таблица комнат в центре
        roomTable = createRoomTable();
        root.setCenter(roomTable);

        // Панель с кнопками внизу
        HBox buttonBox = createButtonPanel();
        root.setBottom(buttonBox);

        return new Scene(root, 600, 600);
    }

    private VBox createTopPanel() {
        VBox topBox = new VBox(10);
        topBox.setAlignment(Pos.CENTER);

        // Заголовок
        Label titleLabel = new Label("Network Lobby");
        titleLabel.setFont(Font.font(28));

        // Статус подключения
        statusLabel = new Label("Connecting to master server...");
        statusLabel.setTextFill(Color.GRAY);

        topBox.getChildren().addAll(titleLabel, statusLabel);
        return topBox;
    }

    private TableView<RoomInfo> createRoomTable() {
        TableView<RoomInfo> table = new TableView<>();

        // Колонка с названием комнаты
        TableColumn<RoomInfo, String> nameCol = new TableColumn<>("Room Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("roomName"));
        nameCol.setPrefWidth(300);

        // Колонка с количеством игроков
        TableColumn<RoomInfo, String> playersCol = new TableColumn<>("Players");
        playersCol.setCellValueFactory(new PropertyValueFactory<>("players"));
        playersCol.setPrefWidth(100);

        table.getColumns().addAll(nameCol, playersCol);
        table.setPlaceholder(new Label("No rooms available"));

        // Слушатель выбора комнаты (для активации кнопки Join)
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (joinButton != null) {
                joinButton.setDisable(newVal == null);
            }
        });

        return table;
    }

    private HBox createButtonPanel() {
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(15, 0, 0, 0));

        // Кнопка создания комнаты
        Button createButton = new Button("Create Room");
        createButton.setPrefWidth(150);
        createButton.setOnAction(e -> {
            if (onCreateRoom != null) {
                onCreateRoom.run();
            }
        });

        // Кнопка присоединения к комнате
        joinButton = new Button("Join Room");
        joinButton.setPrefWidth(150);
        joinButton.setDisable(true); // Активируется при выборе комнаты
        joinButton.setOnAction(e -> {
            if (onJoinRoom != null) {
                onJoinRoom.run();
            }
        });

        // Кнопка обновления списка
        Button refreshButton = new Button("Refresh");
        refreshButton.setPrefWidth(150);
        refreshButton.setOnAction(e -> {
            if (onRefresh != null) {
                onRefresh.run();
            }
        });

        // Кнопка возврата в главное меню
        Button backButton = new Button("Back");
        backButton.setPrefWidth(150);
        backButton.setOnAction(e -> {
            if (onBack != null) {
                onBack.run();
            }
        });

        buttonBox.getChildren().addAll(createButton, joinButton, refreshButton, backButton);
        return buttonBox;
    }

    public void showCreateRoomDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create Room");
        dialog.setHeaderText("Create a new game room");

        // Создаём форму
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        // Поля ввода
        TextField roomNameField = new TextField("My Room");
        TextField cyclesField = new TextField("3");
        TextField roundsField = new TextField("2");
        TextField powerupsField = new TextField("3");

        // Добавляем поля в форму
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

        // Обработка результата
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

                    // Вызываем callback с параметрами
                    if (onRoomCreateConfirmed != null) {
                        RoomCreateParams params =
                                new RoomCreateParams(roomName, totalCycles, roundsPerCycle, powerupsPerCycle);
                        onRoomCreateConfirmed.accept(params);
                    }

                } catch (NumberFormatException e) {
                    showError("Invalid Input", "Please enter valid numbers");
                }
            }
        });
    }

    public void updateStatus(String status, Color color) {
        if (statusLabel != null) {
            statusLabel.setText(status);
            statusLabel.setTextFill(color);
        }
    }

    public void updateRoomList(java.util.List<RoomInfo> rooms) {
        roomTable.getItems().clear();
        roomTable.getItems().addAll(rooms);
    }

    public void clearRoomList() {
        roomTable.getItems().clear();
    }

    public RoomInfo getSelectedRoom() {
        return roomTable.getSelectionModel().getSelectedItem();
    }

    public void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Сеттеры для callback'ов

    public void setOnCreateRoom(Runnable callback) {
        this.onCreateRoom = callback;
    }

    public void setOnJoinRoom(Runnable callback) {
        this.onJoinRoom = callback;
    }

    public void setOnRefresh(Runnable callback) {
        this.onRefresh = callback;
    }

    public void setOnBack(Runnable callback) {
        this.onBack = callback;
    }

    public void setOnRoomCreateConfirmed(Consumer<RoomCreateParams> callback) {
        this.onRoomCreateConfirmed = callback;
    }

    /** Класс для хранения параметров создаваемой комнаты */
    public static class RoomCreateParams {
        private final String roomName;
        private final int totalCycles;
        private final int roundsPerCycle;
        private final int powerupsPerCycle;

        public RoomCreateParams(String roomName, int totalCycles, int roundsPerCycle, int powerupsPerCycle) {
            this.roomName = roomName;
            this.totalCycles = totalCycles;
            this.roundsPerCycle = roundsPerCycle;
            this.powerupsPerCycle = powerupsPerCycle;
        }

        public String getRoomName() {
            return roomName;
        }

        public int getTotalCycles() {
            return totalCycles;
        }

        public int getRoundsPerCycle() {
            return roundsPerCycle;
        }

        public int getPowerupsPerCycle() {
            return powerupsPerCycle;
        }
    }
}
