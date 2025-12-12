package kfu.itis.maslennikov.squares_shooter.client.model.entity;

public class RoomInfo {
    private String roomId;
    private String roomName;
    private int playerCount;
    private int maxPlayers;
    private int port;

    public RoomInfo(String roomId, String roomName, int playerCount, int maxPlayers, int port) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.playerCount = playerCount;
        this.maxPlayers = maxPlayers;
        this.port = port;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getPlayers() {
        return playerCount + "/" + maxPlayers;
    }

    public int getPort() {
        return port;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }
}
