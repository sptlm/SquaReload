package kfu.itis.maslennikov.squares_shooter.master_server.model.entity;

public class Bullet {
    private float x, y;
    private float vx, vy;
    private float damage;
    private int ownerId;

    private static final float GRAVITY = 0.25f;
    private static final float AIR_FRICTION = 0.002f;

    public Bullet(float x, float y, float vx, float vy, float damage, int ownerId) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
        this.ownerId = ownerId;
    }

    public void update() {
        x += vx;
        y += vy;

        vy += GRAVITY;
    }

    public boolean isOutOfBounds() {
        return x < -10 || x > 810 || y < -10 || y > 610;
    }

    public double getAngle() {
        return Math.toDegrees(Math.atan2(vy, vx));
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getVx() {
        return vx;
    }

    public float getVy() {
        return vy;
    }

    public float getDamage() {
        return damage;
    }

    public int getOwnerId() {
        return ownerId;
    }
}
