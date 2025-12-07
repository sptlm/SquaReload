package kfu.itis.maslennikov.model;

import kfu.itis.maslennikov.model.entity.GameMap;
import kfu.itis.maslennikov.model.entity.PlatformTile;

import java.util.*;

/**
 * Клиентская версия состояния игры
 */
public class ClientGameState {
    private float player1X, player1Y, player1Health, player1Size;
    private float player2X, player2Y, player2Health, player2Size;
    private List<float[]> bullets = new ArrayList<>();
    private GameMap currentMap;
    
    /**
     * Загрузка карты по имени
     */
    public void loadMap(String mapName) {
        this.currentMap = new GameMap(mapName);
    }
    
    /**
     * Десериализация состояния от сервера
     */
    public void deserialize(String data) {
        String[] parts = data.split(";");
        
        if (parts.length > 0) {
            String[] p1 = parts[0].split(",");
            player1X = Float.parseFloat(p1[0]);
            player1Y = Float.parseFloat(p1[1]);
            player1Health = Float.parseFloat(p1[2]);
            player1Size = Float.parseFloat(p1[3]);
        }
        
        if (parts.length > 1) {
            String[] p2 = parts[1].split(",");
            player2X = Float.parseFloat(p2[0]);
            player2Y = Float.parseFloat(p2[1]);
            player2Health = Float.parseFloat(p2[2]);
            player2Size = Float.parseFloat(p2[3]);
        }
        
        bullets.clear();
        if (parts.length > 2 && !parts[2].isEmpty()) {
            String[] bulletsData = parts[2].split("\\|");
            for (String bulletStr : bulletsData) {
                String[] b = bulletStr.split(",");
                if (b.length >= 4) {
                    bullets.add(new float[]{
                        Float.parseFloat(b[0]),
                        Float.parseFloat(b[1]),
                        Float.parseFloat(b[2]),
                        Float.parseFloat(b[3])
                    });
                }
            }
        }
    }
    
    // Getters
    public float getPlayer1X() { return player1X; }
    public float getPlayer1Y() { return player1Y; }
    public float getPlayer1Health() { return player1Health; }
    public float getPlayer1Size() { return player1Size; }
    
    public float getPlayer2X() { return player2X; }
    public float getPlayer2Y() { return player2Y; }
    public float getPlayer2Health() { return player2Health; }
    public float getPlayer2Size() { return player2Size; }
    
    public List<float[]> getBullets() { return bullets; }
    public List<PlatformTile> getPlatforms() {
        return currentMap != null ? currentMap.getPlatforms() : new ArrayList<>(); 
    }
}
