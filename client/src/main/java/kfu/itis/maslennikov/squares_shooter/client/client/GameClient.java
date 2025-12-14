package kfu.itis.maslennikov.squares_shooter.client.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import kfu.itis.maslennikov.squares_shooter.client.app.game.GameApplication;
import kfu.itis.maslennikov.squares_shooter.client.protocol.MessageType;

public class GameClient {
    private GameApplication gameApplication;
    private Socket socket;
    private ClientThread clientThread;

    private volatile boolean intentionalDisconnect = false;

    public GameClient(GameApplication gameApplication) {
        this.gameApplication = gameApplication;
    }

    public void send(MessageType type, String data) {
        if (clientThread != null && clientThread.out != null) {
            String message = data.isEmpty() ? type.name() : type.name() + ":" + data;
            clientThread.out.println(message);
        }
    }

    public void send(MessageType type) {
        send(type, "");
    }

    public void start(String host, int port) {
        try {
            socket = new Socket(host, port);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            clientThread = new ClientThread(this, in, out);
            new Thread(clientThread).start();

            gameApplication.onConnected();

        } catch (IOException e) {
            gameApplication.onConnectionError(e.getMessage());
        }
    }

    public void disconnect() {
        intentionalDisconnect = true;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean isConnected() {
        return socket != null && !socket.isClosed() && clientThread != null;
    }

    static class ClientThread implements Runnable {
        private GameClient gameClient;
        private BufferedReader in;
        private PrintWriter out;

        public ClientThread(GameClient gameClient, BufferedReader in, PrintWriter out) {
            this.gameClient = gameClient;
            this.in = in;
            this.out = out;
        }

        @Override
        public void run() {
            try {
                String message;
                while ((message = in.readLine()) != null) {
                    gameClient.gameApplication.handleServerMessage(message);
                }
            } catch (IOException e) {
                if (!gameClient.intentionalDisconnect) {
                    gameClient.gameApplication.onConnectionLost();
                }
            }
        }
    }
}
