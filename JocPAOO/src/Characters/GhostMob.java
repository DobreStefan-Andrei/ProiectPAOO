package Characters;

import Graphics.TileBlock;
import Graphics.Assets;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class GhostMob implements SavableEnemy {
    public int x, y;
    public int width = 64;
    public int height = 64;

    private boolean dead = false;
    private int health = 3;

    private double speed = 1.5;
    private boolean facingRight = false;

    public Rectangle enemyBounds;
    private BufferedImage[] sprites = Assets.getInstance().ghostSprites;
    private int frameCounter = 0;
    private int frameDuration = 10;
    private int currentFrame = 0;

    private int id;

    public GhostMob(int x, int y) {
        this.x = x;
        this.y = y;
        this.enemyBounds = new Rectangle(x, y, width, height);
    }

    public void update(Player player, ArrayList<TileBlock> platforms, ArrayList<TileBlock> ground) {
        if (dead) return;

        int playerX = player.getX();
        int playerY = player.getY();

        if (playerX > x) { x += speed; facingRight = true; }
        else if (playerX < x) { x -= speed; facingRight = false; }

        if (playerY > y) y += speed;
        else if (playerY < y) y -= speed;

        frameCounter ++;
        if(frameCounter >= frameDuration){
            frameCounter = 0;
            currentFrame = (currentFrame + 1) % sprites.length;
        }

        enemyBounds.x = x;
        enemyBounds.y = y;

        if (enemyBounds.intersects(player.playerBounds)) {
            player.damage(1);
        }
    }




    public void draw(Graphics g) {
        if (!dead) {
            //g.setColor(new Color(150, 150, 255, 150));
            //g.fillRect(x, y, width, height);
            //g.setColor(Color.BLUE);
            //g.drawRect(x, y, width, height);
            if(!facingRight)
                g.drawImage(sprites[currentFrame],x,y,width,height,null);
            else
                g.drawImage(sprites[currentFrame],x+width,y,-width,height,null);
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
