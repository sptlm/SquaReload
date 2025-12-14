package kfu.itis.maslennikov.squares_shooter.master_server.model.entity;

import java.util.*;

public class Player {
    private int id;
    private float x, y;
    private float vx, vy;

    private float health;
    private float maxHealth = 100;
    private float size = 60;
    private float speed = 6;

    private float bulletSpeed = 13;
    private float fireRate = 2f;
    private float damage = 20;

    private String movement = "STOP";
    private boolean onGround = false;
    private final float JUMP_FORCE = 18;
    private final float GRAVITY = 0.9f;
    private final float ACCELERATION = 0.1f;
    private final float FRICTION = 0.15f;

    private static final float SCREEN_WIDTH = 1920f;
    private static final float SCREEN_HEIGHT = 1080f;

    private long lastShotTime = 0;
    private List<Bullet> newBullets = new ArrayList<>();

    private int totalWins = 0; // Общее количество побед в циклах

    public Player(int id, float x, float y) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.health = maxHealth;
    }

    public void reset(float x, float y) {
        this.x = x;
        this.y = y;
        this.vx = 0;
        this.vy = 0;
        this.health = maxHealth;
        this.movement = "STOP";
        this.onGround = false;
    }

    public void update(List<PlatformTile> platformTiles) {
        // Горизонтальное движение
        if (movement.equals("LEFT")) {
            vx = Math.max(vx - speed * ACCELERATION, -speed);
        } else if (movement.equals("RIGHT")) {
            vx = Math.min(vx + speed * ACCELERATION, speed);
        } else {
            if (vx != 0) {
                vx = vx / Math.abs(vx) * Math.max(Math.abs(vx) - speed * FRICTION, 0);
            }
        }

        vy += GRAVITY;

        x += vx;
        y += vy;

        if (x < 0) x = 0;
        if (x > SCREEN_WIDTH - size) x = SCREEN_WIDTH - size;

        // Проверка коллизии с платформами
        onGround = false;
        for (PlatformTile platformTile : platformTiles) {
            if (checkPlatformCollision(platformTile)) {
                onGround = true;
                break;
            }
        }

        // Падение за пределы карты
        if (y > SCREEN_HEIGHT) {
            health = 0;
        }
    }

    private boolean checkPlatformCollision(PlatformTile platformTile) {
        if (x + size > platformTile.getX() && x < platformTile.getX() + platformTile.getWidth()) {
            if (y + size >= platformTile.getY()
                    && y + size - vy <= platformTile.getY() + platformTile.getHeight()
                    && vy >= 0) {
                y = platformTile.getY() - size;
                vy = 0;
                return true;
            }
        }
        return false;
    }

    public void jump() {
        if (onGround) {
            vy = -JUMP_FORCE;
            onGround = false;
        }
    }

    public void shoot(float targetX, float targetY) {
        long currentTime = System.currentTimeMillis();
        long cooldown = (long) (1000 / fireRate);

        if (currentTime - lastShotTime < cooldown) {
            return;
        }

        lastShotTime = currentTime;

        float centerX = x + size / 2;
        float centerY = y + size / 2;
        float dx = targetX - centerX;
        float dy = targetY - centerY;
        float length = (float) Math.sqrt(dx * dx + dy * dy);

        if (length > 0) {
            dx /= length;
            dy /= length;
        }

        Bullet bullet = new Bullet(centerX, centerY, dx * bulletSpeed, dy * bulletSpeed, damage, id);
        newBullets.add(bullet);
    }

    public void takeDamage(float damage) {
        health -= damage;
        if (health < 0) health = 0;
    }

    public void applyPowerup(Powerup powerup) {
        for (Map.Entry<Powerup.StatType, Float> effect : powerup.getEffects().entrySet()) {
            applySingleEffect(effect.getKey(), effect.getValue());
        }
    }

    private void applySingleEffect(Powerup.StatType stat, float multiplier) {
        switch (stat) {
            case SIZE:
                size *= multiplier;
                break;
            case SPEED:
                speed *= multiplier;
                break;
            case HEALTH:
                maxHealth *= multiplier;
                health = maxHealth;
                break;
            case BULLET_SPEED:
                bulletSpeed *= multiplier;
                break;
            case FIRE_RATE:
                fireRate *= multiplier;
                break;
            case DAMAGE:
                damage *= multiplier;
                break;
        }
    }

    public float getReloadProgress() {
        long currentTime = System.currentTimeMillis();
        long cooldown = (long) (1000 / fireRate);
        long timeSinceShot = currentTime - lastShotTime;

        if (timeSinceShot >= cooldown) {
            return 1.0f;
        }

        return (float) timeSinceShot / cooldown;
    }

    public void setMovement(String movement) {
        this.movement = movement;
    }

    public List<Bullet> getAndClearNewBullets() {
        List<Bullet> result = new ArrayList<>(newBullets);
        newBullets.clear();
        return result;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getHealth() {
        return health;
    }

    public float getMaxHealth() {
        return maxHealth;
    }

    public float getSize() {
        return size;
    }

    public int getTotalWins() {
        return totalWins;
    }

    public void incrementWins() {
        totalWins++;
    }

    public void setTotalWins(int wins) {
        this.totalWins = wins;
    }

    public float getFireRate() {
        return fireRate;
    }
}
