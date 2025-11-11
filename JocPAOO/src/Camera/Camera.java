package Camera;
import java.awt.*;
import java.awt.geom.AffineTransform;

public class Camera {
    private Rectangle bounds; // limitele vizibile ale camerei
    public double x; //coordonata x a camerei
    public double y; //coordonata y a camerei
    public double scale; // factorul de scalare al camerei

    public Camera(double x, double y, double width, double height) {
        this.bounds = new Rectangle((int) x, (int) y, (int) width, (int) height);
        this.x = x;
        this.y = y;
        this.scale = 1.0;
    }

    // metoda prin care se seteaza poziția camerei
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }


    // metoda prin care se seteaza factorul de scalare
    public void setScale(double scale) {
        this.scale = scale;
    }

    public void apply(Graphics2D g2d) {
        AffineTransform transform = new AffineTransform();
        transform.scale(scale, scale); // aplicarea factorului de scala
        transform.translate(-x, -y);
        g2d.setTransform(transform);
    }

    // metoda returneaza limitele vizibile ale camerei
    public Rectangle getBounds() {
        return bounds;
    }
    public double getX() {
        return x;
    }
    public double getY() {
        return y;
    }

}