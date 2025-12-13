package kfu.itis.maslennikov.squares_shooter.master_server.model;

import java.util.*;
import kfu.itis.maslennikov.squares_shooter.master_server.model.entity.Bullet;
import kfu.itis.maslennikov.squares_shooter.master_server.model.entity.GameMap;
import kfu.itis.maslennikov.squares_shooter.master_server.model.entity.PlatformTile;
import kfu.itis.maslennikov.squares_shooter.master_server.model.entity.Player;

public class GameState {
    private Player player1;
    private Player player2;
    private List<Bullet> bullets;
    private GameMap currentMap;
    private boolean roundActive;
    private int roundsToWin = 2; // Количество раундов для победы в цикле

    public GameState() {
        player1 = new Player(0, 240, 900);  // было 100, 500
        player2 = new Player(1, 1680, 900); // было 700, 500
        bullets = new ArrayList<>();
        roundActive = false;
    }

    public void resetRound(String mapName) {
        this.currentMap = new GameMap(mapName);
        player1.reset(240, 900);   // было 100, 500
        player2.reset(1680, 900);  // было 700, 500
        bullets.clear();
        roundActive = true;
    }

    public void update() {
        List<PlatformTile> platforms = currentMap.getPlatforms();
        player1.update(platforms);
        player2.update(platforms);

        Iterator<Bullet> bulletIter = bullets.iterator();
        while (bulletIter.hasNext()) {
            Bullet bullet = bulletIter.next();
            bullet.update();

            if (bullet.getOwnerId() != 0 && checkCollision(bullet, player1)) {
                player1.takeDamage(bullet.getDamage());
                bulletIter.remove();
                continue;
            }

            if (bullet.getOwnerId() != 1 && checkCollision(bullet, player2)) {
                player2.takeDamage(bullet.getDamage());
                bulletIter.remove();
                continue;
            }

            // Проверка коллизии с платформами
            if (checkBulletPlatformCollision(bullet, platforms)) {
                bulletIter.remove();
                continue;
            }

            if (bullet.isOutOfBounds()) {
                bulletIter.remove();
            }
        }

        bullets.addAll(player1.getAndClearNewBullets());
        bullets.addAll(player2.getAndClearNewBullets());
    }

    private boolean checkBulletPlatformCollision(Bullet bullet, List<PlatformTile> platforms) {
        float bulletX = bullet.getX();
        float bulletY = bullet.getY();

        for (PlatformTile platform : platforms) {
            if (bulletX >= platform.getX()
                    && bulletX <= platform.getX() + platform.getWidth()
                    && bulletY >= platform.getY()
                    && bulletY <= platform.getY() + platform.getHeight()) {
                return true;
            }
        }
        return false;
    }

    private boolean checkCollision(Bullet bullet, Player player) {
        return bullet.getX() >= player.getX()
                && bullet.getX() <= player.getX() + player.getSize()
                && bullet.getY() >= player.getY()
                && bullet.getY() <= player.getY() + player.getSize();
    }

    public String serialize() {
        StringBuilder sb = new StringBuilder();

        // Данные игрока 1
        sb.append(player1.getX())
                .append(",")
                .append(player1.getY())
                .append(",")
                .append(player1.getHealth())
                .append(",")
                .append(player1.getSize())
                .append(",")
                .append(player1.getReloadProgress())
                .append(";");

        // Данные игрока 2
        sb.append(player2.getX())
                .append(",")
                .append(player2.getY())
                .append(",")
                .append(player2.getHealth())
                .append(",")
                .append(player2.getSize())
                .append(",")
                .append(player2.getReloadProgress())
                .append(";");

        // Пули
        for (int i = 0; i < bullets.size(); i++) {
            Bullet b = bullets.get(i);
            if (i > 0) sb.append("|");
            sb.append(b.getX())
                    .append(",")
                    .append(b.getY())
                    .append(",")
                    .append(b.getVx())
                    .append(",")
                    .append(b.getVy());
        }

        return sb.toString();
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    public String getCurrentMapName() {
        return currentMap.getTypeName();
    }

    public boolean isRoundActive() {
        return roundActive;
    }

    public void setRoundActive(boolean active) {
        this.roundActive = active;
    }

    public int getRoundsToWin() {
        return roundsToWin;
    }

    public void setRoundsToWin(int rounds) {
        this.roundsToWin = rounds;
    }
}