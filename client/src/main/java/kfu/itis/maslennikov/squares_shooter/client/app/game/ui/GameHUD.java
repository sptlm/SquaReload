package kfu.itis.maslennikov.squares_shooter.client.app.game.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * Класс для отрисовки HUD-интерфейса игры. Включает: название карты, счёт циклов, здоровье, индикаторы раундов,
 * статусные сообщения.
 */
public class GameHUD {

    // Константы размеров игрового мира
    private static final double GAME_WIDTH = 1920;
    private static final double GAME_HEIGHT = 1080;

    // ID текущего игрока
    private int myPlayerId = -1;

    // Счётчики побед
    private int myCycleWins = 0;
    private int opponentCycleWins = 0;
    private int myRoundWins = 0;
    private int opponentRoundWins = 0;

    // Настройки раундов
    private int roundsToWin = 2;

    // здоровье игроков
    private float player1MaxHealth = 0f;
    private float player2MaxHealth = 0f;
    private float player1Health = 100f;
    private float player2Health = 100f;

    // Информация для отображения
    private String currentMapName = "";
    private String statusMessage = "";

    public void setMyPlayerId(int playerId) {
        this.myPlayerId = playerId;
    }

    public void setCycleWins(int myCycleWins, int opponentCycleWins) {
        this.myCycleWins = myCycleWins;
        this.opponentCycleWins = opponentCycleWins;
    }

    public void setRoundWins(int myRoundWins, int opponentRoundWins) {
        this.myRoundWins = myRoundWins;
        this.opponentRoundWins = opponentRoundWins;
    }

    public void setRoundsToWin(int roundsToWin) {
        this.roundsToWin = roundsToWin;
    }

    public void setHealth(float player1Health, float player2Health) {
        this.player1Health = player1Health;
        this.player2Health = player2Health;
    }

    public void setMaxHealth(float player1MaxHealth, float player2MaxHealth) {
        this.player1MaxHealth = player1MaxHealth;
        this.player2MaxHealth = player2MaxHealth;
    }

    public void resetMaxHealth() {
        this.player1MaxHealth = 0f;
        this.player2MaxHealth = 0f;
    }

    public float getPlayer1MaxHealth() {
        return player1MaxHealth;
    }

    public float getPlayer2MaxHealth() {
        return player2MaxHealth;
    }

    public void setCurrentMapName(String mapName) {
        this.currentMapName = mapName;
    }

    public void setStatusMessage(String message) {
        this.statusMessage = message;
    }

    /**
     * Отрисовывает весь HUD
     *
     * @param gc Графический контекст
     */
    public void renderHUD(GraphicsContext gc) {
        // Определяем цвет текущего игрока
        Color myColor = myPlayerId == 0 ? Color.BLUE : Color.RED;
        Color opponentColor = myPlayerId == 0 ? Color.RED : Color.BLUE;

        // Отрисовываем элементы HUD
        renderMapName(gc);
        renderCycleScore(gc);
        renderHealthBar(gc, myColor);
        renderRoundIndicators(gc, 30, 120, myColor, myRoundWins, roundsToWin, true);
        renderRoundIndicators(gc, GAME_WIDTH - 30, 120, opponentColor, opponentRoundWins, roundsToWin, false);
        renderStatusMessage(gc);
    }

    /** Отрисовывает название карты (вверху по центру) */
    private void renderMapName(GraphicsContext gc) {
        gc.setFont(Font.font("Arial", 24));
        gc.setTextAlign(TextAlignment.CENTER);

        // Тень для текста
        gc.setFill(Color.BLACK);
        gc.fillText(currentMapName, GAME_WIDTH / 2 + 2, 42);

        // Название карты
        gc.setFill(Color.WHITE);
        gc.fillText(currentMapName, GAME_WIDTH / 2, 40);
    }

    /** Отрисовывает счёт циклов (вверху по центру) */
    private void renderCycleScore(GraphicsContext gc) {
        String cycleScore = "You " + myCycleWins + " - " + opponentCycleWins + " Enemy";

        gc.setFont(Font.font("Arial", 32));
        gc.setTextAlign(TextAlignment.CENTER);

        // Тень
        gc.setFill(Color.BLACK);
        gc.fillText(cycleScore, GAME_WIDTH / 2 + 2, 77);

        // Текст
        gc.setFill(Color.WHITE);
        gc.fillText(cycleScore, GAME_WIDTH / 2, 75);

        // Сбрасываем выравнивание
        gc.setTextAlign(TextAlignment.LEFT);
    }

    /**
     * Отрисовывает полосу здоровья игрока (левый нижний угол)
     *
     * @param gc Графический контекст
     * @param playerColor Цвет игрока
     */
    private void renderHealthBar(GraphicsContext gc, Color playerColor) {
        // Фон для HP
        gc.setFill(Color.rgb(0, 0, 0, 0.6));
        gc.fillRoundRect(20, GAME_HEIGHT - 80, 200, 60, 10, 10);

        // Текст "Health"
        gc.setFont(Font.font("Arial", 18));
        gc.setFill(Color.WHITE);
        gc.fillText("Health", 30, GAME_HEIGHT - 60);

        // Фон полосы HP
        gc.setFill(Color.DARKGRAY);
        gc.fillRoundRect(30, GAME_HEIGHT - 55, 180, 20, 5, 5);

        // Полоса HP
        gc.setFill(playerColor);
        float myHealth = myPlayerId == 0 ? player1Health : player2Health;
        float myMaxHealth = myPlayerId == 0 ? player1MaxHealth : player2MaxHealth;
        if (myMaxHealth == 0f) {
            myMaxHealth = 100f;
        }
        float healthPercent = myHealth / myMaxHealth;
        gc.fillRoundRect(30, GAME_HEIGHT - 55, 180 * healthPercent, 20, 5, 5);

        // Значение HP
        gc.setFont(Font.font("Arial", 16));
        gc.setFill(Color.WHITE);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(String.format("%.0f", myHealth), 120, GAME_HEIGHT - 40);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    /**
     * Отрисовывает индикаторы раундов
     *
     * @param gc Графический контекст
     * @param x X координата
     * @param y Y координата
     * @param color Цвет индикаторов
     * @param wins Количество выигранных раундов
     * @param total Всего раундов
     * @param leftAlign true - выравнивание влево, false - вправо
     */
    private void renderRoundIndicators(
            GraphicsContext gc, double x, double y, Color color, int wins, int total, boolean leftAlign) {
        double circleRadius = 15;
        double spacing = 40;

        // Фон для индикаторов
        double bgWidth = total * spacing + 20;
        double bgX = leftAlign ? x - 10 : x - bgWidth + 10;
        gc.setFill(Color.rgb(0, 0, 0, 0.6));
        gc.fillRoundRect(bgX, y - circleRadius - 10, bgWidth, circleRadius * 2 + 20, 10, 10);

        // Надпись "Rounds"
        gc.setFont(Font.font("Arial", 12));
        gc.setFill(Color.WHITE);
        double textX = leftAlign ? x + 5 : x - bgWidth + 15;
        gc.fillText("Rounds", textX, y - circleRadius - 15);

        // Рисуем кружочки для каждого раунда
        for (int i = 0; i < total; i++) {
            double circleX = leftAlign ? x + i * spacing + circleRadius : x - bgWidth + 20 + i * spacing + circleRadius;

            // Обводка кружка
            gc.setStroke(color.darker());
            gc.setLineWidth(3);
            gc.strokeOval(circleX - circleRadius, y - circleRadius, circleRadius * 2, circleRadius * 2);

            // Заливка кружка
            if (i < wins) {
                // Раунд выигран - заливаем цветом игрока
                gc.setFill(color);
                gc.fillOval(
                        circleX - circleRadius + 2, y - circleRadius + 2, circleRadius * 2 - 4, circleRadius * 2 - 4);
            } else {
                // Раунд не выигран - тёмный цвет
                gc.setFill(Color.rgb(50, 50, 50, 0.8));
                gc.fillOval(
                        circleX - circleRadius + 2, y - circleRadius + 2, circleRadius * 2 - 4, circleRadius * 2 - 4);
            }
        }
    }

    /** Отрисовывает статусное сообщение (если есть) */
    private void renderStatusMessage(GraphicsContext gc) {
        if (statusMessage == null || statusMessage.isEmpty()) {
            return;
        }

        gc.setFont(Font.font("Arial", 20));
        gc.setTextAlign(TextAlignment.CENTER);

        // Фон для сообщения
        double messageWidth = statusMessage.length() * 12;
        gc.setFill(Color.rgb(0, 0, 0, 0.7));
        gc.fillRoundRect(GAME_WIDTH / 2 - messageWidth / 2 - 10, 110, messageWidth + 20, 35, 10, 10);

        // Текст сообщения
        gc.setFill(Color.WHITE);
        gc.fillText(statusMessage, GAME_WIDTH / 2, 133);

        gc.setTextAlign(TextAlignment.LEFT);
    }
}
