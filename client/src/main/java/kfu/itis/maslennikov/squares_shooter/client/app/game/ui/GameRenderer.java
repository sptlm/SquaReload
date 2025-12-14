package kfu.itis.maslennikov.squares_shooter.client.app.game.ui;

import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import kfu.itis.maslennikov.squares_shooter.client.app.game.TextureManager;
import kfu.itis.maslennikov.squares_shooter.client.model.entity.PlatformTile;

/**
 * Класс для отрисовки игровых объектов (фон, платформы, игроки, пули, прицел). Отвечает за визуализацию всех игровых
 * элементов на canvas.
 */
public class GameRenderer {

    // Константы размеров игрового мира
    private static final double GAME_WIDTH = 1920;
    private static final double GAME_HEIGHT = 1080;

    // Менеджер текстур
    private final TextureManager textureManager;

    // ID текущего игрока для отображения метки "YOU"
    private int myPlayerId = -1;

    // Максимальное здоровье игроков (для отображения полос HP)
    private float player1MaxHealth = 100f;
    private float player2MaxHealth = 100f;

    public GameRenderer(TextureManager textureManager) {
        this.textureManager = textureManager;
    }

    public void setMyPlayerId(int playerId) {
        this.myPlayerId = playerId;
    }

    public void resetMaxHealth() {
        this.player1MaxHealth = 0f;
        this.player2MaxHealth = 0f;
    }

    public void renderBackground(GraphicsContext gc) {
        Image backgroundTexture = textureManager.getBackgroundTexture();

        if (backgroundTexture != null) {
            // Рисуем текстуру фона
            gc.drawImage(backgroundTexture, 0, 0, GAME_WIDTH, GAME_HEIGHT);
        } else {
            // Если текстуры нет, рисуем простой цветной фон
            gc.setFill(Color.LIGHTBLUE);
            gc.fillRect(0, 0, GAME_WIDTH, GAME_HEIGHT);
        }
    }

    public void renderPlatforms(GraphicsContext gc, List<PlatformTile> platforms) {
        Image platformTexture = textureManager.getPlatformTexture();

        for (PlatformTile platform : platforms) {
            if (platformTexture != null) {
                // Рисуем платформу с текстурой (тайлами)
                drawTiledPlatform(gc, platformTexture, platform);
            } else {
                // Рисуем простую платформу без текстуры
                renderPlatformSimple(gc, platform.getX(), platform.getY(), platform.getWidth(), platform.getHeight());
            }
        }
    }

    /**
     * Отрисовывает платформу вручную (если не загрузились текстуры)
     *
     * @param gc Графический контекст
     * @param x X координата
     * @param y Y координата
     * @param width Ширина
     * @param height Высота
     */
    private void renderPlatformSimple(GraphicsContext gc, float x, float y, float width, float height) {
        // Обводка платформы
        gc.setStroke(Color.BROWN.darker());
        gc.setLineWidth(2);
        gc.strokeRect(x, y, width, height);

        // Заливка платформы
        gc.setFill(Color.BROWN);
        gc.fillRect(x, y, width, height);
    }

    /**
     * Отрисовывает платформу с текстурой, повторяя её тайлами
     *
     * @param gc Графический контекст
     * @param texture Текстура для платформы
     * @param platform Объект платформы
     */
    private void drawTiledPlatform(GraphicsContext gc, Image texture, PlatformTile platform) {
        double texWidth = texture.getWidth();
        double texHeight = texture.getHeight();
        double endX = platform.getX() + platform.getWidth();
        double endY = platform.getY() + platform.getHeight();

        // Проходим по всей площади платформы и рисуем тайлы
        for (double y = platform.getY(); y < endY; y += texHeight) {
            for (double x = platform.getX(); x < endX; x += texWidth) {
                // Вычисляем размер для крайних тайлов (чтобы не выходить за границы)
                double drawWidth = Math.min(texWidth, endX - x);
                double drawHeight = Math.min(texHeight, endY - y);

                // Рисуем тайл
                gc.drawImage(
                        texture,
                        0,
                        0,
                        drawWidth,
                        drawHeight, // Исходная область текстуры
                        x,
                        y,
                        drawWidth,
                        drawHeight); // Целевая область на canvas
            }
        }
    }

    /**
     * Отрисовывает игрока
     *
     * @param gc Графический контекст
     * @param x X координата
     * @param y Y координата
     * @param size Размер игрока
     * @param health Текущее здоровье
     * @param reload Прогресс перезарядки (0.0 - 1.0)
     * @param playerColor Цвет игрока (для запасного варианта без текстуры)
     * @param playerId ID игрока (0 или 1)
     */
    public void renderPlayer(
            GraphicsContext gc,
            float x,
            float y,
            float size,
            float health,
            float reload,
            Color playerColor,
            int playerId) {
        // Если игрок мёртв, не рисуем его
        if (health <= 0) {
            return;
        }

        // Обновляем максимальное здоровье при первой отрисовке
        if (playerId == 0 && health > 0 && player1MaxHealth == 0f) {
            player1MaxHealth = health;
        }
        if (playerId == 1 && health > 0 && player2MaxHealth == 0f) {
            player2MaxHealth = health;
        }

        // Выбираем текстуру в зависимости от ID игрока
        Image playerTexture = (playerId == 0) ? textureManager.getPlayer1Texture() : textureManager.getPlayer2Texture();

        if (playerTexture != null) {
            // Рисуем текстуру игрока
            gc.drawImage(playerTexture, x, y, size, size);
        } else {
            // Рисуем простой квадрат с обводкой
            gc.setFill(playerColor.darker());
            gc.fillRect(x - 2, y - 2, size + 4, size + 4);

            gc.setFill(playerColor);
            gc.fillRect(x, y, size, size);
        }

        // Получаем максимальное здоровье
        float maxHealth = (playerId == 0) ? player1MaxHealth : player2MaxHealth;
        if (maxHealth == 0f) {
            maxHealth = 100f; // Значение по умолчанию
        }

        // Рисуем полосу здоровья над игроком
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(x, y - 15, size, 5);

        gc.setFill(Color.LAWNGREEN);
        float healthPercent = health / maxHealth;
        gc.fillRect(x + size / 2 * (1 - healthPercent), y - 15, size * healthPercent, 5);

        // Рисуем полосу перезарядки
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(x, y - 8, size, 3);

        gc.setFill(Color.ORANGE);
        gc.fillRect(x + size / 2 * (1 - reload), y - 8, size * reload, 3);

        // Рисуем надпись "YOU" над своим игроком
        if (playerId == myPlayerId) {
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font(14));
            gc.fillText("YOU", x + size / 2 - 15, y - 20);
        }
    }

    /**
     * Отрисовывает пулю с вращением
     *
     * @param gc Графический контекст
     * @param x X координата
     * @param y Y координата
     * @param vx Скорость по X
     * @param vy Скорость по Y
     */
    public void renderBullet(GraphicsContext gc, float x, float y, float vx, float vy) {
        // Сохраняем текущее состояние canvas
        gc.save();

        // Вычисляем угол поворота пули
        double angle = Math.toDegrees(Math.atan2(vy, vx));

        // Перемещаем начало координат в центр пули и поворачиваем
        gc.translate(x, y);
        gc.rotate(angle);

        Image bulletTexture = textureManager.getBulletTexture();

        if (bulletTexture != null) {
            // Рисуем текстуру пули
            gc.drawImage(bulletTexture, -9, -4, 18, 8);
        } else {
            // Рисуем простую пулю
            gc.setFill(Color.ORANGE.darker());
            gc.fillRect(-9, -4, 18, 8);

            gc.setFill(Color.ORANGE);
            gc.fillRect(-8, -3, 16, 6);
        }

        // Восстанавливаем предыдущее состояние canvas
        gc.restore();
    }

    /**
     * Отрисовывает индикатор перезарядки и прицел
     *
     * @param gc Графический контекст
     * @param mouseX X координата мыши
     * @param mouseY Y координата мыши
     * @param reload Прогресс перезарядки (0.0 - 1.0)
     */
    public void renderReloadIndicator(GraphicsContext gc, double mouseX, double mouseY, float reload) {
        double radius = 16;
        double thickness = 3; // Толщина кольца

        // Если оружие перезаряжается, рисуем прогресс-кольцо
        if (reload < 1.0f) {
            // Чёрная обводка кольца
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(thickness + 2);
            gc.strokeOval(mouseX - radius, mouseY - radius, radius * 2, radius * 2);

            // Фоновое серое кольцо
            gc.setStroke(Color.rgb(80, 80, 80, 0.5));
            gc.setLineWidth(thickness);
            gc.strokeOval(mouseX - radius, mouseY - radius, radius * 2, radius * 2);

            // Плавная смена цвета кольца (от красного к зелёному)
            Color ringColor = Color.rgb(255 - (int) (reload * 100), 100 + (int) (reload * 155), 0);
            gc.setStroke(ringColor);
            gc.setLineWidth(thickness);

            // Рисуем дугу прогресса (начиная с верха, по часовой стрелке)
            double startAngle = 90;
            double arcExtent = -360 * reload; // Отрицательный угол = по часовой
            gc.strokeArc(mouseX - radius, mouseY - radius, radius * 2, radius * 2, startAngle, arcExtent, ArcType.OPEN);
        }

        // Рисуем крестик прицела
        double crossSize = 8;

        // Чёрная обводка крестика
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(4);
        gc.strokeLine(mouseX - crossSize, mouseY, mouseX + crossSize, mouseY);
        gc.strokeLine(mouseX, mouseY - crossSize, mouseX, mouseY + crossSize);

        // Белый крестик
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(3);
        gc.strokeLine(mouseX - crossSize, mouseY, mouseX + crossSize, mouseY);
        gc.strokeLine(mouseX, mouseY - crossSize, mouseX, mouseY + crossSize);
    }
}
