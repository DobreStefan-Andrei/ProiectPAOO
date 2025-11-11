package Camera;

import static java.awt.geom.Point2D.distance;

public class FogOfWar {
    private boolean[][] visible;
    public int width, height;

    private int minTileX, minTileY; // coordonatele de start din harta
    private int playerX, playerY;
    private final int visibilityRadius;

    public FogOfWar(int minTileX, int minTileY, int maxTileX, int maxTileY, int playerX, int playerY, int radius) {
        this.minTileX = minTileX;
        this.minTileY = minTileY;

        this.width = maxTileX - minTileX + 1;
        this.height = maxTileY - minTileY + 1;

        visible = new boolean[width][height];
        this.visibilityRadius = radius;

        setPlayerPosition(playerX, playerY); // setam pozitia si actualizam vizibilitatea
    }

    private void updateVisibility() {
        // Resetam toata ceata (invalidează vizibilitatea anterioara)
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                visible[x][y] = false;

        // Actualizam zona vizibila in jurul jucatorului
        for (int dx = -visibilityRadius; dx <= visibilityRadius; dx++) {
            for (int dy = -visibilityRadius; dy <= visibilityRadius; dy++) {
                int tileX = playerX + dx;
                int tileY = playerY + dy;

                if (distance(0, 0, dx, dy) <= visibilityRadius && isWithinBounds(tileX, tileY)) {
                    int vx = tileX - minTileX;
                    int vy = tileY - minTileY;
                    visible[vx][vy] = true;
                }
            }
        }
    }

    private boolean isWithinBounds(int tileX, int tileY) {
        int vx = tileX - minTileX;
        int vy = tileY - minTileY;
        return vx >= 0 && vx < width && vy >= 0 && vy < height;
    }

    public void setPlayerPosition(int playerTileX, int playerTileY) {
        this.playerX = playerTileX;
        this.playerY = playerTileY;
        updateVisibility();
    }

    public boolean isVisible(int x, int y) {
        int vx = x - minTileX;
        int vy = y - minTileY;
        if (vx < 0 || vx >= width || vy < 0 || vy >= height)
            return false;
        return visible[vx][vy];
    }

    public int getOffsetX() {
        return -minTileX;
    }

    public int getOffsetY() {
        return -minTileY;
    }
}