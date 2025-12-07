package kfu.itis.maslennikov.app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import kfu.itis.maslennikov.model.ConnectionConfig;
import kfu.itis.maslennikov.server.GameServer;

public class Main extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Squares - Main Menu");
        
        Label titleLabel = new Label("SQUARES");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Button hostButton = new Button("Host Game (Start Server)");
        hostButton.setPrefWidth(200);
        Button joinButton = new Button("Join Game (Connect)");
        joinButton.setPrefWidth(200);
        Button exitButton = new Button("Exit");
        exitButton.setPrefWidth(200);
        
        hostButton.setOnAction(e -> showServerSetup(primaryStage));
        joinButton.setOnAction(e -> showClientSetup(primaryStage));
        exitButton.setOnAction(e -> primaryStage.close());
        
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(50));
        layout.getChildren().addAll(titleLabel, hostButton, joinButton, exitButton);
        
        Scene scene = new Scene(layout, 400, 300);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    private void showServerSetup(Stage primaryStage) {
        primaryStage.setTitle("Server Setup");
        
        Label portLabel = new Label("Port:");
        TextField portField = new TextField("55555");
        portField.setMaxWidth(200);
        
        Label cyclesLabel = new Label("Number of Game Cycles:");
        Spinner<Integer> cyclesSpinner = new Spinner<>(1, 99, 3);
        cyclesSpinner.setMaxWidth(200);
        cyclesSpinner.setEditable(true);
        
        Button startButton = new Button("Start Server & Play");
        Button cancelButton = new Button("Cancel");
        
        startButton.setOnAction(e -> {
            try {
                int port = Integer.parseInt(portField.getText());
                int cycles = cyclesSpinner.getValue();
                
                // Запускаем сервер
                GameServer server = new GameServer(port, cycles);
                new Thread(() -> server.start()).start();
                
                // Даем серверу время на запуск
                try {
                    Thread.sleep(500);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
                
                // Создаем клиент и подключаемся
                ConnectionConfig config =
                    new ConnectionConfig("localhost", port);
                GameApplication gameApp = new GameApplication(config);
                gameApp.start(new Stage());
                
                primaryStage.close();
            } catch (NumberFormatException ex) {
                showAlert("Invalid port number!");
            }
        });
        
        cancelButton.setOnAction(e -> start(primaryStage));
        
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.getChildren().addAll(portLabel, portField, cyclesLabel, 
                                     cyclesSpinner, startButton, cancelButton);
        
        Scene scene = new Scene(layout, 400, 300);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    private void showClientSetup(Stage primaryStage) {
        primaryStage.setTitle("Connect to Server");
        
        Label hostLabel = new Label("Server IP:");
        TextField hostField = new TextField("localhost");
        hostField.setMaxWidth(200);

        Label portLabel = new Label("Port:");
        TextField portField = new TextField("55555");
        portField.setMaxWidth(200);
        
        Button connectButton = new Button("Connect");
        Button cancelButton = new Button("Cancel");
        
        connectButton.setOnAction(e -> {
            try {
                String host = hostField.getText();
                int port = Integer.parseInt(portField.getText());
                
                // Создаем клиент и подключаемся
                ConnectionConfig config =
                    new ConnectionConfig(host, port);
                GameApplication gameApp = new GameApplication(config);
                gameApp.start(new Stage());
                
                primaryStage.close();
            } catch (NumberFormatException ex) {
                showAlert("Invalid port number!");
            }
        });
        
        cancelButton.setOnAction(e -> start(primaryStage));
        
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.getChildren().addAll(hostLabel, hostField, portLabel, 
                                     portField, connectButton, cancelButton);
        
        Scene scene = new Scene(layout, 400, 300);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
