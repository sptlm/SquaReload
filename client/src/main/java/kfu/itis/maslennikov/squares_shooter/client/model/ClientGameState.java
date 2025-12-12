package kfu.itis.maslennikov.squares_shooter.client.model;

import java.util.*;
import kfu.itis.maslennikov.squares_shooter.client.model.entity.GameMap;
import kfu.itis.maslennikov.squares_shooter.client.model.entity.PlatformTile;

public class ClientGameState {
    private float player1X, player1Y, player1Health, player1Size, player1Reload;
    private float player2X, player2Y, player2Health, player2Size, player2Reload;

    // Пули: [x, y, vx, vy]
    private List<float[]> bullets = new ArrayList<>();
    private GameMap currentMap;

    // Формат: p1_x,p1_y,p1_health,p1_size,p1_reload;p2_x,p2_y,p2_health,p2_size,p2_reload;bullets
    public void deserialize(String data) {
        String[] parts = data.split(";");

        // Данные игрока 1
        String[] p1Data = parts[0].split(",");
        player1X = Float.parseFloat(p1Data[0]);
        player1Y = Float.parseFloat(p1Data[1]);
        player1Health = Float.parseFloat(p1Data[2]);
        player1Size = Float.parseFloat(p1Data[3]);
        player1Reload = p1Data.length > 4 ? Float.parseFloat(p1Data[4]) : 1.0f;

        // Данные игрока 2
        String[] p2Data = parts[1].split(",");
        player2X = Float.parseFloat(p2Data[0]);
        player2Y = Float.parseFloat(p2Data[1]);
        player2Health = Float.parseFloat(p2Data[2]);
        player2Size = Float.parseFloat(p2Data[3]);
        player2Reload = p2Data.length > 4 ? Float.parseFloat(p2Data[4]) : 1.0f;

        // Пули
        bullets.clear();
        if (parts.length > 2 && !parts[2].isEmpty()) {
            String[] bulletsData = parts[2].split("\\|");
            for (String bulletStr : bulletsData) {
                String[] bulletData = bulletStr.split(",");
                float[] bullet = new float[4];
                bullet[0] = Float.parseFloat(bulletData[0]); // x
                bullet[1] = Float.parseFloat(bulletData[1]); // y
                bullet[2] = Float.parseFloat(bulletData[2]); // vx
                bullet[3] = Float.parseFloat(bulletData[3]); // vy
                bullets.add(bullet);
            }
        }
    }

    public void loadMap(String mapName) {
        this.currentMap = new GameMap(mapName);
    }

    public float getPlayer1X() {
        return player1X;
    }

    public float getPlayer1Y() {
        return player1Y;
    }

    public float getPlayer1Health() {
        return player1Health;
    }

    public float getPlayer1Size() {
        return player1Size;
    }

    public float getPlayer1Reload() {
        return player1Reload;
    }

    public float getPlayer2X() {
        return player2X;
    }

    public float getPlayer2Y() {
        return player2Y;
    }

    public float getPlayer2Health() {
        return player2Health;
    }

    public float getPlayer2Size() {
        return player2Size;
    }

    public float getPlayer2Reload() {
        return player2Reload;
    }

    public List<float[]> getBullets() {
        return bullets;
    }

    public List<PlatformTile> getPlatforms() {
        return currentMap != null ? currentMap.getPlatforms() : new ArrayList<>();
    }
}
