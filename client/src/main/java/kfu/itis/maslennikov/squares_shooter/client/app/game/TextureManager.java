package kfu.itis.maslennikov.squares_shooter.client.app.game;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;

/**
 * Класс для управления загрузкой и хранением текстур игры. Централизованно загружает все текстуры при инициализации и
 * предоставляет доступ к ним через геттеры.
 */
public class TextureManager {

    // Хранилище всех загруженных текстур
    private final Map<String, Image> textures;

    // Константы с именами текстур
    public static final String PLATFORM = "platform";
    public static final String BACKGROUND = "background";
    public static final String PLAYER_1 = "player1";
    public static final String PLAYER_2 = "player2";
    public static final String BULLET = "bullet";

    public TextureManager() {
        this.textures = new HashMap<>();
        loadAllTextures();
    }

    private void loadAllTextures() {
        try {
            // Загрузка текстуры платформы
            loadTexture(PLATFORM, "/textures/wood-tile.png");

            // Загрузка текстуры фона
            loadTexture(BACKGROUND, "/textures/cloud-sky-background.jpg");

            // Загрузка текстур игроков
            loadTexture(PLAYER_1, "/textures/cat-player.png");
            loadTexture(PLAYER_2, "/textures/cat-player-2.png");

            // Загрузка текстуры пули
            loadTexture(BULLET, "/textures/bullet.png");

        } catch (Exception e) {
            System.err.println("Error loading textures: " + e.getMessage());
        }
    }

    private void loadTexture(String key, String path) {
        try {
            InputStream stream = getClass().getResourceAsStream(path);
            if (stream != null) {
                Image image = new Image(stream);
                textures.put(key, image);
                System.out.println("Loaded texture: " + key);
            } else {
                System.err.println("Texture not found: " + path);
            }
        } catch (Exception e) {
            System.err.println("Failed to load texture " + key + ": " + e.getMessage());
        }
    }

    public Image getTexture(String key) {
        return textures.get(key);
    }

    public Image getPlatformTexture() {
        return getTexture(PLATFORM);
    }

    public Image getBackgroundTexture() {
        return getTexture(BACKGROUND);
    }

    public Image getPlayer1Texture() {
        return getTexture(PLAYER_1);
    }

    public Image getPlayer2Texture() {
        return getTexture(PLAYER_2);
    }

    public Image getBulletTexture() {
        return getTexture(BULLET);
    }
}
