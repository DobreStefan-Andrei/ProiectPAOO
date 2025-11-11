package Score;
import java.awt.*;

public class Score {
    private int value;

    public Score() {
        value = 0;
    }

    public void increase() {
        value += 50;
    }

    public void setScore(int s) {
        this.value = s;
    }

    public int getValue() {
        return value;
    }

    public void increase(int value) { this.value += value; }

    public void draw(Graphics g, int windowWidth) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + value, windowWidth - 150, 30);
    }
}