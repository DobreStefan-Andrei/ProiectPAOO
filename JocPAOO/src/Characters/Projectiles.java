package Characters;

import java.awt.*;
import java.awt.image.BufferedImage;

import Main.Game;
import Graphics.Assets;

public class Projectiles {
    private int x, y;
    private static final int SPEED = 10; // Viteza glontului
    private int direction; // 1 pentru dreapta, -1 pentru stanga
    private static final int WIDTH = 10; // Latimea glontului
    private static final int HEIGHT = 3; // inaltimea glontului
    private boolean active = true; // Indicator daca glontul este activ (nu a lovit nimic)
    private BufferedImage bulletSprite = Assets.getInstance().bullet;

    public Projectiles(int x, int y, int direction) {
        this.x = x;
        this.y = y;
        this.direction = direction;
    }

    public void update() {
        x += SPEED * direction;

        if (isOffScreen()) {
            active = false;
        }

    }

    public void draw(Graphics g) {
        if (active) {
            //g.setColor(Color.ORANGE);
            //g.fillRect(x, y, WIDTH, HEIGHT);
            g.drawImage(bulletSprite,x,y,WIDTH,HEIGHT,null);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    public boolean isActive() {
        return active;
    }

    public boolean isOffScreen() {
        return x < Game.cam.x || x > Game.cam.x + Game.wndWidth;
    }
}