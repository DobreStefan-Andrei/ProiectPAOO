package LevelEditing;

import Audio.AudioPlayer;
import Camera.Camera;
import Characters.*;
import Characters.EnemyFactory.EnemyFactory;
import Graphics.TileBlock;
import Graphics.ImageLoader;
import Graphics.DecoSprite;
import Graphics.Assets;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Objects;
import javax.swing.*;

import static Graphics.Assets.TILE_WIDTH;


public abstract class Level extends JPanel{
    public ArrayList<TileBlock> platforms;
    public ArrayList<TileBlock> ground_pieces;
    public ArrayList<DecoSprite> deco;
    public ArrayList<Rectangle> deathZones;
    public EnemyFactory enemyFactory;
    public String bgMusicPath;
    public int spawnX, spawnY;
    public int wndWidth = 1920;
    public int T = TILE_WIDTH;
    public BufferedImage[] tiles;
    public BufferedImage portalSprite = Assets.getInstance().portal;


    public void loadLevelMap(ArrayList<TileBlock> ground_pieces, ArrayList<TileBlock> platforms, String path) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream(path))))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] tokens = line.split(" ");
                if (tokens.length != 6) continue;

                String type = tokens[0];
                int tileID = Integer.parseInt(tokens[1]);
                int x = Integer.parseInt(tokens[2]) * T;
                int y = Integer.parseInt(tokens[3]) * T;
                int width = Integer.parseInt(tokens[4]) * T;
                int height = Integer.parseInt(tokens[5]) * T;

                TileBlock block = new TileBlock(new Rectangle(x, y, width, height), tileID);
                if (type.equals("G")) {
                    ground_pieces.add(block);
                } else if (type.equals("P")) {
                    platforms.add(block);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void loadLevelDeco(ArrayList<DecoSprite> deco, String path_txt, String path_img){
        BufferedImage decoSpriteSheet = ImageLoader.LoadImage(path_img);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream(path_txt))))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] tokens = line.split(" ");
                if (tokens.length != 7) continue;

                String psp = tokens[0];
                int x_img = Integer.parseInt(tokens[1]) * T;
                int y_img = Integer.parseInt(tokens[2]) * T;
                int width_img = Integer.parseInt(tokens[3]) * T;
                int height_img = Integer.parseInt(tokens[4]) * T;
                int x = Integer.parseInt(tokens[5]) * T;
                int y = Integer.parseInt(tokens[6]) * T;

                BufferedImage sprite = decoSpriteSheet.getSubimage(x_img, y_img, width_img, height_img);
                deco.add(new DecoSprite(sprite,psp,x,y));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void createBackground(Graphics g, BufferedImage bg, double parallax, int offsetP, Camera cam) {
        int bgWidth = bg.getWidth();

        int scrollX = (int) (-cam.x * parallax);

        scrollX %= bgWidth;
        if(scrollX > 0) scrollX -= bgWidth;

        for (int x = scrollX; x < wndWidth; x += bgWidth) {
            g.drawImage(bg, x, offsetP, null);
        }
    }

    public void setMusic(String bgMusicPath) {
        this.bgMusicPath = bgMusicPath;
    }

    public void playBackgroundMusic() {
        AudioPlayer.playMusic(bgMusicPath, -10.0f); // Loop level music
    }

    public static void stopMusic() { AudioPlayer.stopMusic(); };

    public abstract boolean levelComplete();
    public abstract ArrayList<Enemy> addEnemies();
    public abstract ArrayList<ExplodingEnemy> addExploding();
    public abstract ArrayList<CeilingMob> addCeiling();
    public abstract ArrayList<TentacleMob> addTentacle();
    public abstract ArrayList<GhostMob> addGhost();
    public abstract ArrayList<Horseman> addBoss();
    public abstract ArrayList<CagedNPC> addCage();
    public abstract void update();
    public abstract void drawBackground(Graphics g, Camera cam);
    public abstract void drawBackgroundDetail(Graphics g);
    public abstract void drawForegroundDetail(Graphics g);
    public abstract void drawTiles(Graphics g);
    public abstract void drawRectangles(Graphics g);
    public abstract void draw(Graphics g);

}

