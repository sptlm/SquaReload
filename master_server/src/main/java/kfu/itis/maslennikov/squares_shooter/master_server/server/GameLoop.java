package kfu.itis.maslennikov.squares_shooter.master_server.server;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import kfu.itis.maslennikov.squares_shooter.master_server.model.GameState;

/**
 * Класс для управления игровым циклом. Запускает периодическое обновление состояния игры и проверку условий окончания
 * раунда.
 */
public class GameLoop {

    // Executor для игрового цикла
    private ScheduledExecutorService gameLoopExecutor;

    // Состояние игры
    private final GameState gameState;

    // Callback при окончании раунда
    private Runnable onRoundEnd;

    // Callback для отправки обновлений состояния
    private Runnable onStateUpdate;

    // Частота обновления (миллисекунды)
    private static final int UPDATE_RATE_MS = 16; // ~60 FPS

    public GameLoop(GameState gameState) {
        this.gameState = gameState;
    }

    public void start() {
        if (gameLoopExecutor != null && !gameLoopExecutor.isShutdown()) {
            System.out.println("Game loop is already running");
            return;
        }

        gameLoopExecutor = Executors.newScheduledThreadPool(1);

        // Планируем периодическое выполнение игрового цикла
        gameLoopExecutor.scheduleAtFixedRate(
                this::updateGameState,
                0, // Начальная задержка
                UPDATE_RATE_MS, // Период обновления
                TimeUnit.MILLISECONDS);

        System.out.println("Game loop started");
    }

    private void updateGameState() {
        try {
            // Обновляем состояние только если раунд активен
            if (gameState.isRoundActive()) {
                // Обновляем физику, коллизии и т.д.
                gameState.update();

                // Проверяем условия окончания раунда
                boolean player1Dead = gameState.getPlayer1().getHealth() <= 0;
                boolean player2Dead = gameState.getPlayer2().getHealth() <= 0;

                if (player1Dead || player2Dead) {
                    // Раунд завершён
                    if (onRoundEnd != null) {
                        onRoundEnd.run();
                    }
                }
            }

            // Отправляем обновлённое состояние клиентам
            if (onStateUpdate != null) {
                onStateUpdate.run();
            }

        } catch (Exception e) {
            System.err.println("Error in game loop: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void stop() {
        if (gameLoopExecutor == null || gameLoopExecutor.isShutdown()) {
            return;
        }

        System.out.println("Stopping game loop...");
        gameLoopExecutor.shutdownNow();

        try {
            if (!gameLoopExecutor.awaitTermination(2, TimeUnit.SECONDS)) {
                System.out.println("Game loop didn't terminate in time");
            } else {
                System.out.println("Game loop stopped successfully");
            }
        } catch (InterruptedException e) {
            System.out.println("Interrupted while waiting for game loop termination");
            gameLoopExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    // Сеттеры для callback'ов

    /** Устанавливает callback для окончания раунда */
    public void setOnRoundEnd(Runnable callback) {
        this.onRoundEnd = callback;
    }

    /** Устанавливает callback для отправки обновлений состояния */
    public void setOnStateUpdate(Runnable callback) {
        this.onStateUpdate = callback;
    }
}
