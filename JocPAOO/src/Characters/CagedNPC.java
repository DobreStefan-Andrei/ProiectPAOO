package Characters;

import java.awt.*;
import java.awt.image.BufferedImage;

import Graphics.ImageLoader;
import Graphics.Assets;

public class CagedNPC implements SavableEnemy {
    private int x, y;
    private int width = 96, height = 96;
    private boolean freed = false;
    private int id;

    private Rectangle cageBounds;
    public BufferedImage cage_sprite = Assets.getInstance().cage;
    public BufferedImage cage_sprite_freed = Assets.getInstance().cage_freed;

    public CagedNPC(int x, int y) {
        this.x = x;
        this.y = y;
        this.cageBounds = new Rectangle(x, y, width, height);
    }


    public void draw(Graphics g) {
        if (!freed) {
            //g.setColor(Color.DARK_GRAY);
            //g.fillRect(x, y, width, height);
            g.drawImage(cage_sprite,x,y,width,height,null);
        } else {
            //g.setColor(Color.YELLOW);
            //g.fillRect(x, y, width, height);
            g.drawImage(cage_sprite_freed,x,y,width,height,null);
        }
    }

    public void free() {
        if (!freed) {
            freed = true;
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean isFreed() {
        return freed;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getHealth() {
        if(isFreed())
            return 1;
        return 0;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setHealth(Boolean health) {
        this.freed = health;
    }

    public void setID(int id) {
        this.id = id;
    }

    public int getID() {
        return id;
    }
}
