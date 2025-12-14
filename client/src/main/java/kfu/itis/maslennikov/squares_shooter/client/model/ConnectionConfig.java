package kfu.itis.maslennikov.squares_shooter.client.model;

public class ConnectionConfig {
    private final String host;
    private final int port;

    public ConnectionConfig(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String host() {
        return host;
    }

    public int port() {
        return port;
    }
}
