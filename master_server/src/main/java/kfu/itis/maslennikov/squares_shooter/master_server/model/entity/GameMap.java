package kfu.itis.maslennikov.squares_shooter.master_server.model.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameMap {

    public enum MapType {
        MULTILAYER,
        TOWERS,
        BRIDGE,
        LABYRINTH,
        FORTRESS,
        ARENA,
        SKYSCRAPER,
        CANYON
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
            case MULTILAYER:
                // Земля
                platforms.add(new PlatformTile(0, 1044, 1920, 20));

                // Нижний ярус - широкие платформы
                platforms.add(new PlatformTile(200, 900, 300, 20));
                platforms.add(new PlatformTile(700, 900, 300, 20));
                platforms.add(new PlatformTile(1200, 900, 300, 20));
                platforms.add(new PlatformTile(1600, 900, 300, 20));

                // Средне-нижний ярус
                platforms.add(new PlatformTile(100, 750, 250, 20));
                platforms.add(new PlatformTile(450, 750, 200, 20));
                platforms.add(new PlatformTile(800, 750, 250, 20));
                platforms.add(new PlatformTile(1150, 750, 200, 20));
                platforms.add(new PlatformTile(1450, 750, 250, 20));
                platforms.add(new PlatformTile(1750, 750, 150, 20));

                // Средний ярус
                platforms.add(new PlatformTile(250, 600, 200, 20));
                platforms.add(new PlatformTile(600, 600, 180, 20));
                platforms.add(new PlatformTile(920, 600, 200, 20));
                platforms.add(new PlatformTile(1250, 600, 180, 20));
                platforms.add(new PlatformTile(1550, 600, 200, 20));

                // Средне-верхний ярус
                platforms.add(new PlatformTile(150, 450, 180, 20));
                platforms.add(new PlatformTile(450, 450, 150, 20));
                platforms.add(new PlatformTile(750, 450, 180, 20));
                platforms.add(new PlatformTile(1050, 450, 150, 20));
                platforms.add(new PlatformTile(1350, 450, 180, 20));
                platforms.add(new PlatformTile(1650, 450, 150, 20));

                // Верхний ярус
                platforms.add(new PlatformTile(300, 300, 150, 20));
                platforms.add(new PlatformTile(650, 300, 150, 20));
                platforms.add(new PlatformTile(960, 300, 180, 20));
                platforms.add(new PlatformTile(1350, 300, 150, 20));
                platforms.add(new PlatformTile(1650, 300, 150, 20));

                // Топ платформы
                platforms.add(new PlatformTile(500, 150, 120, 20));
                platforms.add(new PlatformTile(850, 150, 220, 20));
                platforms.add(new PlatformTile(1300, 150, 120, 20));
                break;

            case TOWERS:
                // Земля - три отдельных участка
                platforms.add(new PlatformTile(0, 1044, 600, 20));
                platforms.add(new PlatformTile(850, 1044, 220, 20));
                platforms.add(new PlatformTile(1320, 1044, 600, 20));

                // Левая башня
                platforms.add(new PlatformTile(50, 900, 200, 20));
                platforms.add(new PlatformTile(100, 750, 250, 20));
                platforms.add(new PlatformTile(50, 600, 200, 20));
                platforms.add(new PlatformTile(100, 450, 250, 20));
                platforms.add(new PlatformTile(50, 300, 200, 20));
                platforms.add(new PlatformTile(100, 150, 250, 20));

                // Соединительные платформы слева
                platforms.add(new PlatformTile(400, 850, 150, 20));
                platforms.add(new PlatformTile(450, 700, 180, 20));
                platforms.add(new PlatformTile(400, 550, 150, 20));
                platforms.add(new PlatformTile(450, 400, 180, 20));
                platforms.add(new PlatformTile(400, 250, 150, 20));

                // Центральная колонна
                platforms.add(new PlatformTile(850, 900, 220, 20));
                platforms.add(new PlatformTile(880, 750, 160, 20));
                platforms.add(new PlatformTile(850, 600, 220, 20));
                platforms.add(new PlatformTile(880, 450, 160, 20));
                platforms.add(new PlatformTile(850, 300, 220, 20));
                platforms.add(new PlatformTile(880, 150, 160, 20));

                // Соединительные платформы справа
                platforms.add(new PlatformTile(1290, 850, 150, 20));
                platforms.add(new PlatformTile(1240, 700, 180, 20));
                platforms.add(new PlatformTile(1290, 550, 150, 20));
                platforms.add(new PlatformTile(1240, 400, 180, 20));
                platforms.add(new PlatformTile(1290, 250, 150, 20));

                // Правая башня
                platforms.add(new PlatformTile(1570, 900, 200, 20));
                platforms.add(new PlatformTile(1520, 750, 250, 20));
                platforms.add(new PlatformTile(1570, 600, 200, 20));
                platforms.add(new PlatformTile(1520, 450, 250, 20));
                platforms.add(new PlatformTile(1570, 300, 200, 20));
                platforms.add(new PlatformTile(1520, 150, 250, 20));
                break;

            case BRIDGE:
                // Земля - по краям
                platforms.add(new PlatformTile(0, 1044, 400, 20));
                platforms.add(new PlatformTile(1520, 1044, 400, 20));

                // Левый подъем
                platforms.add(new PlatformTile(100, 950, 250, 20));
                platforms.add(new PlatformTile(150, 850, 200, 20));
                platforms.add(new PlatformTile(100, 750, 250, 20));
                platforms.add(new PlatformTile(200, 650, 200, 20));
                platforms.add(new PlatformTile(150, 550, 250, 20));

                // Главный мост
                platforms.add(new PlatformTile(450, 500, 1020, 20));

                // Опоры моста
                platforms.add(new PlatformTile(600, 700, 150, 20));
                platforms.add(new PlatformTile(890, 750, 150, 20));
                platforms.add(new PlatformTile(1170, 700, 150, 20));

                // Правый подъем
                platforms.add(new PlatformTile(1570, 550, 250, 20));
                platforms.add(new PlatformTile(1620, 650, 200, 20));
                platforms.add(new PlatformTile(1570, 750, 250, 20));
                platforms.add(new PlatformTile(1670, 850, 200, 20));
                platforms.add(new PlatformTile(1620, 950, 250, 20));

                // Верхние платформы над мостом
                platforms.add(new PlatformTile(500, 350, 200, 20));
                platforms.add(new PlatformTile(860, 250, 200, 20));
                platforms.add(new PlatformTile(1220, 350, 200, 20));

                // Самый верх
                platforms.add(new PlatformTile(810, 120, 300, 20));
                break;

            case LABYRINTH:
                // Земля
                platforms.add(new PlatformTile(0, 1044, 1920, 20));

                // Нижний уровень
                platforms.add(new PlatformTile(200, 950, 200, 20));
                platforms.add(new PlatformTile(600, 900, 250, 20));
                platforms.add(new PlatformTile(1050, 950, 200, 20));
                platforms.add(new PlatformTile(1450, 900, 250, 20));

                // Стенки
                platforms.add(new PlatformTile(100, 800, 150, 20));
                platforms.add(new PlatformTile(450, 850, 120, 20));
                platforms.add(new PlatformTile(900, 800, 150, 20));
                platforms.add(new PlatformTile(1300, 850, 120, 20));
                platforms.add(new PlatformTile(1650, 800, 150, 20));

                // Средний уровень
                platforms.add(new PlatformTile(250, 650, 250, 20));
                platforms.add(new PlatformTile(650, 650, 200, 20));
                platforms.add(new PlatformTile(1050, 650, 250, 20));
                platforms.add(new PlatformTile(1450, 650, 200, 20));

                // Переходы
                platforms.add(new PlatformTile(150, 500, 180, 20));
                platforms.add(new PlatformTile(500, 550, 200, 20));
                platforms.add(new PlatformTile(900, 500, 180, 20));
                platforms.add(new PlatformTile(1250, 550, 200, 20));
                platforms.add(new PlatformTile(1600, 500, 180, 20));

                // Верхний уровень
                platforms.add(new PlatformTile(300, 350, 250, 20));
                platforms.add(new PlatformTile(700, 400, 200, 20));
                platforms.add(new PlatformTile(1100, 350, 250, 20));
                platforms.add(new PlatformTile(1500, 400, 200, 20));

                // Топ
                platforms.add(new PlatformTile(200, 250, 150, 20));
                platforms.add(new PlatformTile(550, 200, 200, 20));
                platforms.add(new PlatformTile(950, 250, 150, 20));
                platforms.add(new PlatformTile(1300, 200, 200, 20));
                platforms.add(new PlatformTile(1650, 250, 150, 20));
                break;

            case FORTRESS:
                // Земля
                platforms.add(new PlatformTile(0, 1044, 1920, 20));

                // Левая стена
                platforms.add(new PlatformTile(200, 950, 180, 20));
                platforms.add(new PlatformTile(200, 800, 180, 20));
                platforms.add(new PlatformTile(200, 650, 180, 20));
                platforms.add(new PlatformTile(200, 500, 180, 20));
                platforms.add(new PlatformTile(200, 350, 180, 20));
                platforms.add(new PlatformTile(200, 200, 180, 20));

                // Правая стена
                platforms.add(new PlatformTile(1540, 950, 180, 20));
                platforms.add(new PlatformTile(1540, 800, 180, 20));
                platforms.add(new PlatformTile(1540, 650, 180, 20));
                platforms.add(new PlatformTile(1540, 500, 180, 20));
                platforms.add(new PlatformTile(1540, 350, 180, 20));
                platforms.add(new PlatformTile(1540, 200, 180, 20));

                // Внутренние платформы - левая сторона
                platforms.add(new PlatformTile(500, 850, 200, 20));
                platforms.add(new PlatformTile(500, 650, 200, 20));
                platforms.add(new PlatformTile(500, 450, 200, 20));
                platforms.add(new PlatformTile(500, 250, 200, 20));

                // Внутренние платформы - правая сторона
                platforms.add(new PlatformTile(1220, 850, 200, 20));
                platforms.add(new PlatformTile(1220, 650, 200, 20));
                platforms.add(new PlatformTile(1220, 450, 200, 20));
                platforms.add(new PlatformTile(1220, 250, 200, 20));

                // Центральные платформы
                platforms.add(new PlatformTile(750, 950, 420, 20));
                platforms.add(new PlatformTile(820, 800, 280, 20));
                platforms.add(new PlatformTile(820, 650, 280, 20));
                platforms.add(new PlatformTile(820, 500, 280, 20));
                platforms.add(new PlatformTile(820, 350, 280, 20));

                // Переходы
                platforms.add(new PlatformTile(400, 750, 80, 20));
                platforms.add(new PlatformTile(400, 550, 80, 20));
                platforms.add(new PlatformTile(1440, 750, 80, 20));
                platforms.add(new PlatformTile(1440, 550, 80, 20));

                // Верхние башни
                platforms.add(new PlatformTile(250, 100, 80, 20));
                platforms.add(new PlatformTile(920, 150, 80, 20));
                platforms.add(new PlatformTile(1590, 100, 80, 20));
                break;

            case ARENA:
                // Земля - сплошная
                platforms.add(new PlatformTile(0, 1044, 1920, 20));

                // Нижний ярус - две длинные платформы по краям
                platforms.add(new PlatformTile(50, 900, 700, 20));
                platforms.add(new PlatformTile(1170, 900, 700, 20));

                // Средний ярус - центральная длинная платформа
                platforms.add(new PlatformTile(400, 720, 1120, 20));

                // Верхний ярус - две длинные платформы
                platforms.add(new PlatformTile(200, 540, 600, 20));
                platforms.add(new PlatformTile(1120, 540, 600, 20));

                // Центральная верхняя платформа
                platforms.add(new PlatformTile(660, 360, 600, 20));

                // Две маленькие боковые на самом верху
                platforms.add(new PlatformTile(100, 200, 300, 20));
                platforms.add(new PlatformTile(1520, 200, 300, 20));
                break;

            case SKYSCRAPER:
                // Земля - узкие участки по краям (можно упасть в пропасть)
                platforms.add(new PlatformTile(0, 1044, 300, 20));
                platforms.add(new PlatformTile(1620, 1044, 300, 20));

                // Уровень 1 - разделен туннелем
                platforms.add(new PlatformTile(250, 900, 610, 20));   // Левая часть
                platforms.add(new PlatformTile(1060, 900, 610, 20));  // Правая часть
                // Туннель между 860 и 1060 (ширина 200)

                // Уровень 2 - разделен туннелем
                platforms.add(new PlatformTile(350, 750, 510, 20));   // Левая часть
                platforms.add(new PlatformTile(1060, 750, 410, 20));  // Правая часть
                // Туннель между 910 и 1110 (ширина 200)

                // Уровень 3 - разделен туннелем
                platforms.add(new PlatformTile(300, 600, 560, 20));   // Левая часть
                platforms.add(new PlatformTile(1060, 600, 560, 20));  // Правая часть
                // Туннель между 860 и 1060 (ширина 200)

                // Уровень 4 - разделен туннелем (более узкий туннель)
                platforms.add(new PlatformTile(560, 450, 300, 20));   // Левая часть
                platforms.add(new PlatformTile(1060, 450, 300, 20));  // Правая часть
                // Туннель между 860 и 1060 (ширина 200)

                // Уровень 5 - разделен туннелем
                platforms.add(new PlatformTile(450, 300, 410, 20));   // Левая часть
                platforms.add(new PlatformTile(1060, 300, 410, 20));  // Правая часть
                // Туннель между 860 и 1060 (ширина 200)

                // Крыша - сплошная платформа (туннель заканчивается)
                platforms.add(new PlatformTile(710, 150, 500, 20));
                break;

            case CANYON:
                // Земля - разделена пропастью посередине
                platforms.add(new PlatformTile(0, 1044, 750, 20));
                platforms.add(new PlatformTile(1170, 1044, 750, 20));

                // Левая сторона каньона - длинные платформы
                platforms.add(new PlatformTile(50, 900, 650, 20));
                platforms.add(new PlatformTile(100, 750, 550, 20));
                platforms.add(new PlatformTile(150, 600, 450, 20));
                platforms.add(new PlatformTile(200, 450, 350, 20));

                // Правая сторона каньона - длинные платформы
                platforms.add(new PlatformTile(1220, 900, 650, 20));
                platforms.add(new PlatformTile(1270, 750, 550, 20));
                platforms.add(new PlatformTile(1320, 600, 450, 20));
                platforms.add(new PlatformTile(1370, 450, 350, 20));

                // Мост через каньон - центральные длинные платформы
                platforms.add(new PlatformTile(800, 800, 300, 20));
                platforms.add(new PlatformTile(760, 550, 400, 20));

                // Верхняя центральная платформа
                platforms.add(new PlatformTile(710, 300, 500, 20));

                // Самый верх - короткая платформа
                platforms.add(new PlatformTile(810, 150, 300, 20));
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
