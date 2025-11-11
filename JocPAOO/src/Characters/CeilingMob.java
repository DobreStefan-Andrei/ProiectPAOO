package Characters;

import Graphics.TileBlock;
import Graphics.Assets;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import Main.Game;

public class CeilingMob implements SavableEnemy {
    public int x, y;
    public int width = 32, height = 32;
    private int tongueLength = 160;
    private boolean tongueVisible = false;
    private int tongueTimer = 0;
    private int tongueCooldown = 120;

    private int health = 50;
    private boolean dead = false;

    private int id;

    public Rectangle enemyBounds;
    public Rectangle tongueHitbox;
    public BufferedImage[] snatcherSprites = Assets.getInstance().snatcherSprites;

    public CeilingMob(int x, int y) {
        this.x = x;
        this.y = y;
        this.enemyBounds = new Rectangle(x, y, width, height);
    }

    public void update(Player player, ArrayList<TileBlock> platforms, ArrayList<TileBlock> ground) {
        if (dead) return;

        tongueTimer++;
        if (tongueTimer >= tongueCooldown) {
            tongueTimer = 0;
            tongueVisible = !tongueVisible;
        }

        if (tongueVisible) {
            int tongueWidth = 10;
            int tongueX = x + width / 2 - tongueWidth / 2;
            int tongueY = y + height;
            tongueHitbox = new Rectangle(tongueX, tongueY, tongueWidth, tongueLength);

            if (tongueHitbox.intersects(player.playerBounds)) {
                player.damage(2);
            }
        } else {
            tongueHitbox = null;
        }

        enemyBounds.x=x;
        enemyBounds.y=y;

    }

    public void draw(Graphics g) {
        if (!dead) {
            if (tongueVisible) {
                //g.setColor(Color.RED);
                //int tongueX = x + width / 2 - 5;
                //int tongueY = y + height;
                //g.fillRect(tongueX, tongueY, 10, tongueLength);
                g.drawImage(snatcherSprites[1],x,y-16,width,width+tongueLength + 16,null);
            }
            else g.drawImage(snatcherSprites[0],x,y-16,width,width+tongueLength + 16,null);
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

    public Rectangle getTongueBounds() {
        return tongueVisible ? tongueHitbox : new Rectangle(0, 0, 0, 0);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean isDead() {
        return dead;
    }

    public int getX() { return x; }
    public int getY() { return y; }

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
