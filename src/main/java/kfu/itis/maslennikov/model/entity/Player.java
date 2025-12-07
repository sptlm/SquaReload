package kfu.itis.maslennikov.model.entity;

import java.util.*;


public class Player {
    private int id;
    private float x, y;
    private float vx, vy; // Скорость
    private float health;
    private float maxHealth = 100;
    private float size = 40; // Размер персонажа
    private float speed = 5; // Скорость движения
    private float bulletSpeed = 10; // Скорость пуль
    private float fireRate = 1f; // Выстрелов в секунду
    private float damage = 20; // Урон
    
    private String movement = "STOP"; // LEFT, RIGHT, STOP
    private boolean onGround = false;
    private float jumpForce = 15;
    private float gravity = 0.8f;
    private final float acceleration = 0.1f;
    private final float friction = 0.15f;
    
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
            vx = Math.max(vx - speed * acceleration, -speed);
        } else if (movement.equals("RIGHT")) {
            vx = Math.min(vx + speed * acceleration, speed);;
        } else {
            if (vx != 0) {
                vx = vx / Math.abs(vx) * Math.max(Math.abs(vx) - speed * friction, 0);
            }
        }
        
        // Гравитация
        vy += gravity;
        
        // Обновление позиции
        x += vx;
        y += vy;
        
        // Ограничение по горизонтали
        if (x < 0) x = 0;
        if (x > 800 - size) x = 800 - size;
        
        // Проверка коллизии с платформами
        onGround = false;
        for (PlatformTile platformTile : platformTiles) {
            if (checkPlatformCollision(platformTile)) {
                onGround = true;
                break;
            }
        }
        
        // Падение за пределы карты
        if (y > 600) {
            health = 0; // Смерть от падения
        }
    }

    private boolean checkPlatformCollision(PlatformTile platformTile) {
        // Проверяем, находится ли игрок над платформой
        if (x + size > platformTile.getX() && x < platformTile.getX() + platformTile.getWidth()) {
            // Приземление сверху
            if (y + size >= platformTile.getY() && y + size - vy <= platformTile.getY() + platformTile.getHeight() && vy >= 0) {
                y = platformTile.getY() - size;
                vy = 0;
                return true;
            }
        }
        return false;
    }

    public void jump() {
        if (onGround) {
            vy = -jumpForce;
            onGround = false;
        }
    }

    public void shoot(float targetX, float targetY) {
        long currentTime = System.currentTimeMillis();
        long cooldown = (long)(1000 / fireRate); // Задержка между выстрелами
        
        if (currentTime - lastShotTime < cooldown) {
            return; // Еще не можем стрелять
        }
        
        lastShotTime = currentTime;
        
        // Вычисляем направление
        float centerX = x + size / 2;
        float centerY = y + size / 2;
        float dx = targetX - centerX;
        float dy = targetY - centerY;
        float length = (float)Math.sqrt(dx * dx + dy * dy);
        
        if (length > 0) {
            dx /= length;
            dy /= length;
        }
        
        // Создаем пулю
        Bullet bullet = new Bullet(centerX, centerY, dx * bulletSpeed, dy * bulletSpeed, damage, id);
        newBullets.add(bullet);
    }

    public void takeDamage(float damage) {
        health -= damage;
        if (health < 0) health = 0;
    }

    public void applyPowerup(String type, float multiplier) {
        switch (type) {
            case "SIZE":
                size *= multiplier;
                break;
            case "SPEED":
                speed *= multiplier;
                break;
            case "HEALTH":
                maxHealth *= multiplier;
                health = maxHealth;
                break;
            case "BULLET_SPEED":
                bulletSpeed *= multiplier;
                break;
            case "FIRE_RATE":
                fireRate *= multiplier;
                break;
            case "DAMAGE":
                damage *= multiplier;
                break;
        }
    }
    
    public void setMovement(String movement) {
        this.movement = movement;
    }
    
    public List<Bullet> getAndClearNewBullets() {
        List<Bullet> result = new ArrayList<>(newBullets);
        newBullets.clear();
        return result;
    }
    
    // Getters
    public float getX() { return x; }
    public float getY() { return y; }
    public float getHealth() { return health; }
    public float getMaxHealth() { return maxHealth; }
    public float getSize() { return size; }
    public int getTotalWins() { return totalWins; }
    public void incrementWins() { totalWins++; }
    public void setTotalWins(int wins) {this.totalWins = wins;}
}
