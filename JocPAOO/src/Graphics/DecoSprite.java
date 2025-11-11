package Graphics;

import java.awt.image.BufferedImage;

public class DecoSprite {
    public BufferedImage sprite;
    public String psp;
    public int x;
    public int y;

    public DecoSprite(BufferedImage img, String c, int xc, int yc){
        sprite = img;
        psp= c;
        x = xc;
        y = yc;

    }
}
