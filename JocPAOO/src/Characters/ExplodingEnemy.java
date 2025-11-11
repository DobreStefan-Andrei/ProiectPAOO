package Characters;

import Graphics.TileBlock;
import Graphics.Assets;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class ExplodingEnemy implements SavableEnemy {
    public int x, y;
    public int width = 64;
    public int height = 32;

    private double velocityY = 0;
    private boolean onGround = false;
    private BufferedImage[] sprites = Assets.getInstance().kamikazeSprites;
    private int frameCounter = 0;
    private int frameDuration = 10;
    private int currentFrame = 0;
    private boolean facingRight = false;

    private final double GRAVITY = 0.7;
    private final int EXPLOSION_DAMAGE = 20;
    private boolean explode = false;
    private BufferedImage[] boom = Assets.getInstance().kamikazeBoom;
    private int boomFrameCounter = 0;
    private int boomFrameDuration = 10;
    private int currentBoomFrame = 0;

    private boolean dead = false;

    private int health = 1;

    private int id;

    public Rectangle enemyBounds;

    public ExplodingEnemy(int x, int y) {
        this.x = x;
        this.y = y;
        this.enemyBounds = new Rectangle(x, y, width, height);
    }

    public void update(Player player, ArrayList<TileBlock> platforms, ArrayList<TileBlock> ground) {
        if (dead) return;

        int playerX = player.getX();
        if(!explode) {
            if (playerX > x) {
                x += 3;
                facingRight = true;
            } else if (playerX < x) {
                x -= 3;
                facingRight = false;
            }
        }

        velocityY += GRAVITY;
        y += (int) velocityY;

        enemyBounds.x = x;
        enemyBounds.y = y;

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

        for (TileBlock groundPiece : ground) {
            if (enemyBounds.intersects(groundPiece.rect)) {
                if (velocityY > 0) {
                    y = groundPiece.rect.y - height;
                    onGround = true;
                } else if (velocityY < 0) {
                    y = groundPiece.rect.y + groundPiece.rect.height;
                }
                enemyBounds.y = y;
                velocityY = 0;
            }
        }


        if (enemyBounds.intersects(player.playerBounds)) {
            if(explode == false) player.damage(EXPLOSION_DAMAGE);
            explode = true;
        }

        if(explode == true){
            boomFrameCounter ++;
            if(boomFrameCounter >= boomFrameDuration){
                boomFrameCounter = 0;
                currentBoomFrame++;
                if (currentBoomFrame >= boom.length) {
                    explode = false; dead = true;
                }
            }
        }

        frameCounter ++;
        if(frameCounter >= frameDuration){
            frameCounter = 0;
            currentFrame = (currentFrame + 1) % sprites.length;
        }
    }

    public void draw(Graphics g) {
        if(!dead) {
            if (!explode) {
                //g.setColor(Color.ORANGE);
                //g.fillRect(x, y, width, height);
                if (facingRight)
                    g.drawImage(sprites[currentFrame], x, y, width, height, null);
                else
                    g.drawImage(sprites[currentFrame], x + width, y, -width, height, null);
            } else {
                g.drawImage(boom[currentBoomFrame], x, y - 32, width, height + 32, null);
            }
        }
    }



    public void takeDamage(int amount) {
        if (!dead) {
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

    public int getX() { return x; }
    public int getY() { return y; }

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
