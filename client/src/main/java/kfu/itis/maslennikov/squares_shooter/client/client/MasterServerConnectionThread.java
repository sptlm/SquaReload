package kfu.itis.maslennikov.squares_shooter.client.client;

import java.io.*;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import javafx.application.Platform;

public class MasterServerConnectionThread extends Thread {
    private final String host;
    private final int port;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private final AtomicBoolean intentionalDisconnect = new AtomicBoolean(false);
    private final AtomicBoolean running = new AtomicBoolean(true);

    // Callback'и для событий
    private Consumer<String> onMessageReceived;
    private Runnable onConnected;
    private Consumer<String> onError;
    private Runnable onDisconnected;

    public MasterServerConnectionThread(String host, int port) {
        this.host = host;
        this.port = port;
        setDaemon(true);
        setName("MasterServer-Connection");
    }

    public void setOnMessageReceived(Consumer<String> callback) {
        this.onMessageReceived = callback;
    }

    public void setOnConnected(Runnable callback) {
        this.onConnected = callback;
    }

    public void setOnError(Consumer<String> callback) {
        this.onError = callback;
    }

    public void setOnDisconnected(Runnable callback) {
        this.onDisconnected = callback;
    }

    @Override
    public void run() {
        try {
            // Подключение к серверу
            socket = new Socket(host, port);
            socket.setSoTimeout(1000);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Уведомляем о успешном подключении
            if (onConnected != null) {
                Platform.runLater(onConnected);
            }

            // Слушаем сообщения от сервера
            String message;
            while (running.get()) {
                try {
                    message = in.readLine();
                    if (message == null) {
                        // Сервер закрыл соединение
                        break;
                    }

                    if (onMessageReceived != null) {
                        String finalMessage = message;
                        Platform.runLater(() -> onMessageReceived.accept(finalMessage));
                    }
                } catch (SocketTimeoutException e) {
                    // Таймаут - проверяем флаг running и продолжаем
                    continue;
                }
            }

        } catch (SocketException e) {
            if (!intentionalDisconnect.get() && running.get()) {
                if (onError != null) {
                    Platform.runLater(() -> onError.accept("Connection lost: " + e.getMessage()));
                }
            }
        } catch (IOException e) {
            if (running.get() && !intentionalDisconnect.get() && onError != null) {
                Platform.runLater(() -> onError.accept("Could not connect: " + e.getMessage()));
            }

        } finally {
            closeConnection();

            // Уведомляем об отключении (только если это не было преднамеренное отключение)
            if (running.get() && onDisconnected != null && !intentionalDisconnect.get()) {
                Platform.runLater(onDisconnected);
            }
        }
    }

    public void sendMessage(String message) {
        if (out != null && !socket.isClosed()) {
            out.println(message);
        }
    }

    public void disconnect() {
        intentionalDisconnect.set(true);
        running.set(false);
        closeConnection();
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed() && running.get();
    }

    private void closeConnection() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
