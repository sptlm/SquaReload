package kfu.itis.maslennikov.squares_shooter.master_server.model.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameMap {

    public enum MapType {
        CLASSIC,
        FLOATING,
        CHAOS
    }

    private MapType type;
    private List<PlatformTile> platforms;

    public GameMap(MapType type) {
        this.type = type;
        this.platforms = generatePlatforms(type);
    }

    public GameMap(String mapName) {
        this(MapType.valueOf(mapName));
    }

    private List<PlatformTile> generatePlatforms(MapType mapType) {
        List<PlatformTile> platforms = new ArrayList<>();

        switch (mapType) {
            case CLASSIC:
                // Земля
                platforms.add(new PlatformTile(0, 580, 800, 20));
                // Платформы
                platforms.add(new PlatformTile(150, 450, 150, 20));
                platforms.add(new PlatformTile(500, 450, 150, 20));
                platforms.add(new PlatformTile(325, 320, 150, 20));
                break;

            case FLOATING:
                // Небольшие плавающие платформы
                platforms.add(new PlatformTile(0, 580, 150, 20));
                platforms.add(new PlatformTile(650, 580, 150, 20));
                platforms.add(new PlatformTile(200, 450, 100, 20));
                platforms.add(new PlatformTile(500, 450, 100, 20));
                platforms.add(new PlatformTile(350, 320, 100, 20));
                break;

            case CHAOS:
                // Земля
                platforms.add(new PlatformTile(0, 580, 800, 20));
                // 1 слой
                platforms.add(new PlatformTile(520, 500, 80, 20));
                platforms.add(new PlatformTile(200, 500, 80, 20));
                // 2 слой
                platforms.add(new PlatformTile(150, 400, 80, 20));
                platforms.add(new PlatformTile(350, 400, 80, 20));
                platforms.add(new PlatformTile(620, 400, 80, 20));
                // 3 слой
                platforms.add(new PlatformTile(200, 300, 80, 20));
                platforms.add(new PlatformTile(580, 300, 80, 20));
                break;
        }
        return platforms;
    }

    public static GameMap getRandomMap() {
        MapType[] types = MapType.values();
        Random random = new Random();
        return new GameMap(types[random.nextInt(types.length)]);
    }

    public MapType getType() {
        return type;
    }

    public String getTypeName() {
        return type.name();
    }

    public List<PlatformTile> getPlatforms() {
        return new ArrayList<>(platforms);
    }
}
