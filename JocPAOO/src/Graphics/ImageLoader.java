package Graphics;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class ImageLoader {
    public static int wndWidth = 1920;
    public static int wndHeight = 1080;

    public static BufferedImage LoadImage(String path) {
        try (var stream = ImageLoader.class.getResourceAsStream(path)) {
            if (stream == null) {
                System.err.println("Image not found: " + path);
                return null;
            }
            return ImageIO.read(stream);
        } catch (IOException e) {
            System.err.println("Failed to load image: " + path);
            e.printStackTrace();
            return null;
        }
    }
    public static BufferedImage scaleToScreen(BufferedImage img){
        Image scaled  = img.getScaledInstance(wndWidth,wndHeight,Image.SCALE_SMOOTH);
        BufferedImage result = new BufferedImage(wndWidth,wndHeight,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = result.createGraphics();
        g2.drawImage(scaled,0,0,null);
        g2.dispose();
        return result;
    }
}
