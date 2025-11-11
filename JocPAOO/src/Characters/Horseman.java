package Characters;

import Graphics.TileBlock;
import Graphics.Assets;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public abstract class Horseman implements SavableEnemy {
    public int x, y;
    public int width = 150;
    public int height = 150;

    protected double velocityX = 0;
    protected double velocityY = 0;
    protected int patrolMin, patrolMax;
    protected boolean onGround = false;
    protected boolean facingRight = false;
    protected boolean isMoving = false;

    protected int currentFrame = 0;
    protected int frameCounter = 0;
    protected int frameSwitchRate = 8;

    protected boolean isAttacking = false;
    protected int attackFrameCounter = 0;
    protected int currentAttackFrame = 0;
    protected int attackFrameDuration = 1;
    protected int attackAnimationLength = 40;

    protected final double GRAVITY = 0.25;

    private int id;

    protected boolean dead = false;
    protected boolean isDefending = false;
    protected int shieldFrameCounter = 0;
    protected int currentShieldFrame = 0;
    protected int shieldFrameDuration = 1;
    protected int shieldAnimationLength = 54;

    protected int health = 1200;
    protected final int attackDamage = 3;

    protected int aggroRange = 400;
    protected boolean aggro = false;
    protected int stateTimer = 0;
    protected final int defendDuration = 120;
    protected final int attackDuration = 180;
    protected int speed = 2;

    protected int contactDamageCooldown = 0;
    protected final int contactDamageInterval = 30;

    public Rectangle enemyBounds;
    BufferedImage idle;
    BufferedImage[] movingFrames;
    BufferedImage[] attackFrames = Assets.getInstance().loadBossAttackSprites();
    BufferedImage[] shieldFrames = Assets.getInstance().loadShieldSprites("boss");


    public abstract void update(Player player, ArrayList<TileBlock> platforms, ArrayList<TileBlock> ground);

    public void checkAggro(int playerX, int playerY) {
        int centerX = x + width / 2;
        int centerY = y + height / 2;
        double distance = Math.hypot(playerX - centerX, playerY - centerY);

        if(distance <= aggroRange)
            aggro = true;
        else
            aggro = false;
    }

    public abstract void draw(Graphics g);

    public void takeDamage(int amount) {
        if (!dead && !isDefending) {
            health -= amount;
            if (health <= 0) {
                dead = true;
            }
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean isDead() {
        return dead;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getHealth() {
        return health;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public void setID(int id) {
        this.id = id;
    }

    public int getID() {
        return id;
    }
}
