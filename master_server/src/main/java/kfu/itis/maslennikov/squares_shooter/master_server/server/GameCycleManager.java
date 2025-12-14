package kfu.itis.maslennikov.squares_shooter.master_server.server;

import java.util.List;
import java.util.function.BiConsumer;
import kfu.itis.maslennikov.squares_shooter.master_server.model.GameState;
import kfu.itis.maslennikov.squares_shooter.master_server.model.PowerupRegistry;
import kfu.itis.maslennikov.squares_shooter.master_server.model.entity.GameMap;
import kfu.itis.maslennikov.squares_shooter.master_server.model.entity.Powerup;
import kfu.itis.maslennikov.squares_shooter.master_server.protocol.MessageType;

/**
 * Класс для управления игровыми циклами и раундами. Отвечает за логику начала/окончания циклов, подсчёт побед и выбор
 * усилений.
 */
public class GameCycleManager {

    // Параметры игры
    private final int totalCycles;
    private final int roundsPerCycle;
    private final int powerupsPerCycle;

    // Текущее состояние
    private int currentCycle = 0;
    private final int[] winsInCycle = new int[2]; // Победы в текущем цикле
    private final int[] totalCycleWins = new int[2]; // Общее количество выигранных циклов

    // Состояние игры
    private final GameState gameState;

    // Callback'и для событий
    private BiConsumer<MessageType, String> onBroadcast;
    private TriConsumer<Integer, MessageType, String> onSendToPlayer;
    private Runnable onGameFinished;

    /**
     * Конструктор
     *
     * @param totalCycles Общее количество циклов
     * @param roundsPerCycle Раундов для победы в цикле
     * @param powerupsPerCycle Усилений для выбора после цикла
     * @param gameState Состояние игры
     */
    public GameCycleManager(int totalCycles, int roundsPerCycle, int powerupsPerCycle, GameState gameState) {
        this.totalCycles = totalCycles;
        this.roundsPerCycle = roundsPerCycle;
        this.powerupsPerCycle = Math.max(1, powerupsPerCycle);
        this.gameState = gameState;

        gameState.setRoundsToWin(roundsPerCycle);
    }

    public void startNewCycle() {
        currentCycle++;

        // Сбрасываем счёт раундов
        winsInCycle[0] = 0;
        winsInCycle[1] = 0;

        // Выбираем случайную карту
        GameMap map = GameMap.getRandomMap();

        System.out.println("Starting cycle " + currentCycle + " on map " + map.getTypeName());

        // Отправляем информацию о новом цикле клиентам
        if (onBroadcast != null) {
            String cycleData = currentCycle + ":" + map.getTypeName() + ":" + roundsPerCycle;
            onBroadcast.accept(MessageType.NEW_CYCLE, cycleData);
        }

        // Запускаем первый раунд
        startNewRound(map.getTypeName());
    }

    public void startNewRound(String mapName) {
        System.out.println("Starting new round on map " + mapName);

        // Сбрасываем состояние раунда
        gameState.resetRound(mapName);

        // Уведомляем клиентов
        if (onBroadcast != null) {
            onBroadcast.accept(MessageType.NEW_ROUND, mapName);
            onBroadcast.accept(MessageType.GAME_STATE, gameState.serialize());
        }
    }

    public void handleRoundEnd() {
        gameState.setRoundActive(false);

        // Определяем победителя раунда
        int winner = gameState.getPlayer1().getHealth() > 0 ? 0 : 1;
        winsInCycle[winner]++;

        System.out.println("Round ended. Winner: Player " + winner);
        System.out.println("Current score: " + winsInCycle[0] + " - " + winsInCycle[1]);

        // Отправляем результат раунда
        if (onBroadcast != null) {
            onBroadcast.accept(MessageType.GAME_STATE, gameState.serialize());

            String roundResult = winner + ":" + winsInCycle[0] + ":" + winsInCycle[1];
            onBroadcast.accept(MessageType.ROUND_END, roundResult);
        }

        // Проверяем, не закончился ли цикл
        if (winsInCycle[winner] >= roundsPerCycle) {
            handleCycleEnd(winner);
        } else {
            // Запускаем следующий раунд с задержкой
            scheduleNextRound();
        }
    }

    private void scheduleNextRound() {
        new Thread(() -> {
                    try {
                        Thread.sleep(3000); // Пауза 3 секунды
                        startNewRound(gameState.getCurrentMapName());
                    } catch (InterruptedException e) {
                        System.err.println("Interrupted while waiting for next round");
                    }
                })
                .start();
    }

    public void handleCycleEnd(int winner) {
        totalCycleWins[winner]++;

        // Обновляем счётчики побед у игроков
        gameState.getPlayer1().setTotalWins(totalCycleWins[0]);
        gameState.getPlayer2().setTotalWins(totalCycleWins[1]);

        System.out.println("Cycle ended. Winner: Player " + winner);
        System.out.println("Total cycles won: " + totalCycleWins[0] + " - " + totalCycleWins[1]);

        // Отправляем результат цикла
        if (onBroadcast != null) {
            onBroadcast.accept(MessageType.CYCLE_END, String.valueOf(winner));
        }

        // Проверяем, не закончилась ли игра
        if (currentCycle >= totalCycles) {
            handleGameEnd();
        } else {
            // Предлагаем выбор усилений
            offerPowerups();
        }
    }

    private void offerPowerups() {
        new Thread(() -> {
                    try {
                        Thread.sleep(2000); // Пауза 2 секунды

                        // Генерируем случайные усиления для каждого игрока
                        List<Powerup> powerups1 = PowerupRegistry.getRandomPowerups(powerupsPerCycle);
                        List<Powerup> powerups2 = PowerupRegistry.getRandomPowerups(powerupsPerCycle);

                        String powerupsData1 = serializePowerups(powerups1);
                        String powerupsData2 = serializePowerups(powerups2);

                        System.out.println("Offering powerups to players");

                        // Отправляем усиления каждому игроку
                        if (onSendToPlayer != null) {
                            onSendToPlayer.accept(0, MessageType.POWERUP_CHOICE, powerupsData1);
                            onSendToPlayer.accept(1, MessageType.POWERUP_CHOICE, powerupsData2);
                        }

                    } catch (InterruptedException e) {
                        System.err.println("Interrupted while offering powerups");
                    }
                })
                .start();
    }

    /**
     * Сериализует список усилений в строку
     *
     * @param powerups Список усилений
     * @return Строка вида "powerup1;powerup2;powerup3"
     */
    private String serializePowerups(List<Powerup> powerups) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < powerups.size(); i++) {
            if (i > 0) sb.append(";");
            sb.append(powerups.get(i).serialize());
        }
        return sb.toString();
    }

    public void onBothPlayersChosePowerups() {
        System.out.println("Both players chose powerups, starting new cycle");

        new Thread(() -> {
                    try {
                        Thread.sleep(2000); // Пауза 2 секунды
                        startNewCycle();
                    } catch (InterruptedException e) {
                        System.err.println("Interrupted while starting new cycle");
                    }
                })
                .start();
    }

    private void handleGameEnd() {
        System.out.println("Game finished!");
        System.out.println("Final score: " + totalCycleWins[0] + " - " + totalCycleWins[1]);

        new Thread(() -> {
                    try {
                        Thread.sleep(2000); // Пауза 2 секунды

                        int finalScore1 = totalCycleWins[0];
                        int finalScore2 = totalCycleWins[1];

                        // Отправляем финальный счёт
                        if (onBroadcast != null) {
                            onBroadcast.accept(MessageType.GAME_END, finalScore1 + ":" + finalScore2);
                        }

                        Thread.sleep(3000); // Даём время клиентам отобразить результат

                        // Уведомляем о завершении игры
                        if (onGameFinished != null) {
                            onGameFinished.run();
                        }

                    } catch (InterruptedException e) {
                        System.err.println("Interrupted during game end");
                    }
                })
                .start();
    }

    public int getCurrentCycle() {
        return currentCycle;
    }

    public int[] getWinsInCycle() {
        return winsInCycle;
    }

    public int[] getTotalCycleWins() {
        return totalCycleWins;
    }

    // Сеттеры для callback'ов

    /** Устанавливает callback для отправки сообщений всем клиентам */
    public void setOnBroadcast(BiConsumer<MessageType, String> callback) {
        this.onBroadcast = callback;
    }

    /** Устанавливает callback для отправки сообщения конкретному игроку */
    public void setOnSendToPlayer(TriConsumer<Integer, MessageType, String> callback) {
        this.onSendToPlayer = callback;
    }
    /** Устанавливает callback для завершения игры */
    public void setOnGameFinished(Runnable callback) {
        this.onGameFinished = callback;
    }

    @FunctionalInterface
    public interface TriConsumer<T, U, V> {
        void accept(T t, U u, V v);
    }
}
