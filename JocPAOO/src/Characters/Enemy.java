package Characters;

import Graphics.TileBlock;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class Enemy implements SavableEnemy {
    public int x;
    public int y;
    public int width;
    public int height;
    public int size;

    private int speed;
    private int patrolMin, patrolMax;
    private boolean facingRight = true;

    protected double velocityX = 0;
    protected double velocityY = 0;
    protected final double GRAVITY = 1.2;
    protected boolean onGround = false;
    protected boolean isMoving = false;

    public Rectangle enemyBounds;

    public BufferedImage idle;
    public BufferedImage[] movingFrames;
    public int currentFrame = 0;
    public int frameCounter = 0;
    public final int frameSwitchRate = 8;

    public BufferedImage[] attackFrames;
    public int attkFrameCounter = 0;
    public int currentAttkFrame = 0;
    public final int attkFrameSwitchRate = 8;
    private int aggroRange = 175; // raza cercului de detectie
    private boolean aggro = false; // true = l-a detectat pe player
    private int attackRange = 100;
    private boolean attacking = false;
    private int attackCooldown = 60;
    private int attackTimer = 0;
    private int ATTACK_DURATION_MAX = 40;
    private int attackDurationCounter = 0;
    private int attackImpactFrame = 4;
    public boolean isDealingDamage = false;

    private int id;



    private int health;
    private final int MAX_HEALTH;

    public Enemy(int x, int y, int patrolMin, int patrolMax, int size, BufferedImage idle, BufferedImage[] movement, BufferedImage[] attack) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.width = this.size;
        this.height = this.size;
        if(size == 96)
        { this.speed = 1; this.MAX_HEALTH = 200; }
        else
        { this.speed = 2; this.MAX_HEALTH = 100; }
        this.health = MAX_HEALTH;
        this.patrolMin = patrolMin;
        this.patrolMax = patrolMax;
        this.enemyBounds = new Rectangle(x,y,width,height);
        this.idle = idle;
        this.movingFrames = movement;
        this.attackFrames = attack;
        velocityX += speed;
    }

    public Rectangle getBounds() {
        return enemyBounds;
    }

    public void update(Player pc, ArrayList<TileBlock> platforms, ArrayList<TileBlock> ground_pieces) {
        int playerX = pc.getX();
        int playerY = pc.getY();

        velocityY += GRAVITY;
        y += (int) velocityY;
        x += (int) velocityX;


        if (isMoving) {
            frameCounter++;
            if (frameCounter >= frameSwitchRate) {
                frameCounter = 0;
                currentFrame = (currentFrame + 1) % movingFrames.length;
            }
        } else {
            currentFrame = 0;
            frameCounter = 0;
        }

        enemyBounds.x = x;
        enemyBounds.y = y;

        //map collisions
        onGround = false;
        for (TileBlock platform : platforms) {
            if (enemyBounds.intersects(platform.rect)) {
                    if (velocityY > 0 && y + enemyBounds.height - velocityY <= platform.rect.y) {
                        y = platform.rect.y - height;
                        velocityY = 0;
                        onGround = true;
                    }
            }
        }
        for (TileBlock ground : ground_pieces) {
            if (enemyBounds.intersects(ground.rect)) {
                if (velocityY > 0) {
                    y = ground.rect.y - height;
                    onGround = true;
                } else if (velocityY < 0) {
                    y = ground.rect.y + ground.rect.height;
                }
                enemyBounds.y = y;
                velocityY = 0;
            }
        }


        //combat
        checkAggro(playerX, playerY);
        if (aggro) {
            int distanceX = x + width / 2;
            int distanceY = y + height / 2;
            double distance = Math.hypot((playerX+32) - distanceX, (playerY+32) - distanceY);

            if (playerX + 64 < x) {
                velocityX = -speed;
                facingRight = false;
            } else if(playerX > x){
                velocityX = speed;
                facingRight = true;
            }

            if (distance <= attackRange) {
                if (!attacking && attackTimer <= 0) {
                    attacking = true;
                    attackDurationCounter = ATTACK_DURATION_MAX;
                    currentAttkFrame = 0;
                    attkFrameCounter = 0;
                }
                if(attacking) {
                    attackDurationCounter--;
                    attkFrameCounter++;
                    if (attkFrameCounter >= attkFrameSwitchRate) {
                        attkFrameCounter = 0;
                        currentAttkFrame = (currentAttkFrame + 1) % attackFrames.length;
                    }
                    if(currentAttkFrame >= attackImpactFrame && !isDealingDamage)
                        isDealingDamage = true;

                    if (attackDurationCounter <= 0) {
                        attacking = false;
                        attackTimer = attackCooldown;
                        currentAttkFrame = 0;
                        isDealingDamage = false;
                    }
                    velocityX = 0;
                }
            } else {
                attacking = false;
                if (playerX > x) velocityX += speed;
                else velocityX -= speed;
            }
        } else {
            if (x <= patrolMin) {
                velocityX = speed; facingRight = true;
            } else if (x >= patrolMax) {
                velocityX = -speed; facingRight = false;
            }
        }
        if(attackTimer > 0) attackTimer--;

        if(velocityX != 0)
            isMoving = true;
        else
            isMoving = false;

    }

    public void checkAggro(int playerX, int playerY) {
        int centerX = x + width / 2;
        int centerY = y + height / 2;
        double distance = Math.hypot(playerX - centerX, playerY - centerY);

        if(distance <= aggroRange)
            aggro = true;
        else
            aggro = false;
    }

    public Rectangle getAttackBounds() {
        int attackX, attackY, attackWidth = 32, attackHeight = 5;

        if (facingRight) {
            attackX = x + width;
        } else {
            attackX = x - attackWidth;
        }
        attackY = y + (height - 32);

        return new Rectangle(attackX, attackY, attackWidth, attackHeight);
    }

    public void draw(Graphics g) {

        if(!attacking) {
            if (facingRight)
                if (isMoving)
                    g.drawImage(movingFrames[currentFrame], enemyBounds.x, enemyBounds.y, enemyBounds.width, enemyBounds.height, null);
                else
                    g.drawImage(idle, enemyBounds.x, enemyBounds.y, enemyBounds.width, enemyBounds.height, null);
            else if (isMoving)
                g.drawImage(movingFrames[currentFrame], enemyBounds.x + enemyBounds.width, enemyBounds.y, -enemyBounds.width, enemyBounds.height, null);
            else
                g.drawImage(idle, enemyBounds.x + enemyBounds.width, enemyBounds.y, -enemyBounds.width, enemyBounds.height, null);
        }
        if (attacking) {
            //g.setColor(Color.YELLOW);
            //Rectangle attackBounds = getAttackBounds(); // Obține dreptunghiul sabiei
            //g.fillRect(attackBounds.x, attackBounds.y, attackBounds.width, attackBounds.height);
            if(facingRight)
                g.drawImage(attackFrames[currentAttkFrame],enemyBounds.x,enemyBounds.y,enemyBounds.width + 32, enemyBounds.height,null);
            else
                g.drawImage(attackFrames[currentAttkFrame],enemyBounds.x + enemyBounds.width,enemyBounds.y,-enemyBounds.width - 32,enemyBounds.height,null);
        }

        g.setColor(Color.GREEN);
        int barWidth = (int) ((double) health / MAX_HEALTH * width);
        g.fillRect(x,y - 10, barWidth, 5);

        /*
        // Deseneaza cercul de aggro
        g.setColor(new Color(255, 0, 0, 60));
        g.drawOval(x + width/2 - aggroRange, y + height/2 - aggroRange, aggroRange * 2, aggroRange * 2);

        g.setColor(new Color(255, 0, 0, 60));
        g.drawOval(x + width/2 - attackRange, y + height/2 - attackRange, attackRange * 2, attackRange * 2);
        */
    }

    public void takeDamage(int dmg){
        health -= dmg;
    }

    public boolean isDead(){
        if(health <= 0)
            return true;
        else
            return false;
    }

    public boolean isAttacking(){
        return attacking;
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public int getY() {
        return y;
    }

    @Override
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
