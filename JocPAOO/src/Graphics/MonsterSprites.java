package Graphics;

import java.awt.image.BufferedImage;

public class MonsterSprites {
    public BufferedImage idle;
    public BufferedImage[] movement;
    public BufferedImage[] attack;

    public MonsterSprites(BufferedImage idle, BufferedImage[] movement, BufferedImage[] attack){
        this.idle = idle;
        this.movement = movement;
        this.attack = attack;
    }
}
