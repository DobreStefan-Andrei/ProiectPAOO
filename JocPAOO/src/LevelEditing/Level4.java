package LevelEditing;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import Camera.Camera;
import Characters.*;
import Characters.EnemyFactory.Level4EnemyFactory;
import Graphics.ImageLoader;
import Graphics.TileBlock;
import Graphics.DecoSprite;
import Graphics.Assets;
import LevelEditing.Portal;
import Main.Game;
import static Audio.AudioPlayer.stopMusic;
import static Main.Game.pc;

import Camera.FogOfWar;

public class Level4 extends Level{
    private ArrayList<Horseman> bosses = new ArrayList<>();
    private Rectangle portalZone;
    public BufferedImage bg1, bg2, bg3,bg4,bg5,bg6,bg7;
    public ArrayList<Portal> portals;
    public BufferedImage churchSprite;
    private FogOfWar fog;

    public Level4(){
        portalZone = new Rectangle(600*T,200);
        ground_pieces = new ArrayList<>();
        platforms = new ArrayList<>();
        deco = new ArrayList<DecoSprite>();
        deathZones = new ArrayList<>();
        portals = new ArrayList<Portal>(1);

        spawnX = 50;
        spawnY = 0;

        enemyFactory = new Level4EnemyFactory();

        portals.add(new Portal(new Rectangle(222*T,6*T,1*T,1*T),322*T,-2*T));

        bg1 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level4/bg1.png"));
        bg2 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level4/bg2.png"));
        bg3 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level4/bg3.png"));
        bg4 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level4/bg4.png"));
        bg5 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level4/bg5.png"));
        bg6 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level4/bg6.png"));
        bg7 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level4/bg7.png"));
        setMusic("music/lvl4_bgMusic.wav");

        loadLevelMap(ground_pieces,platforms,"/leveldata/level4.txt");
        loadLevelDeco(deco,"/leveldata/level4_deco.txt","/textures/level4/level4_deco.png");
        tiles = Assets.getInstance().initTiles("/textures/level4/level4_tilemap.png");
        churchSprite = Assets.getInstance().church;

        // Calculează min/max pentru X și Y
        int minTileX = Integer.MAX_VALUE;
        int minTileY = Integer.MAX_VALUE;
        int maxTileX = Integer.MIN_VALUE;
        int maxTileY = Integer.MIN_VALUE;

        for (TileBlock block : ground_pieces) {
            int blockMinX = block.rect.x / T;
            int blockMaxX = (block.rect.x + block.rect.width) / T;
            int blockMinY = block.rect.y / T;
            int blockMaxY = (block.rect.y + block.rect.height) / T;

            minTileX = Math.min(minTileX, blockMinX);
            minTileY = Math.min(minTileY, blockMinY);
            maxTileX = Math.max(maxTileX, blockMaxX);
            maxTileY = Math.max(maxTileY, blockMaxY);
        }

        for (TileBlock block : platforms) {
            int blockMinX = block.rect.x / T;
            int blockMaxX = (block.rect.x + block.rect.width) / T;
            int blockMinY = block.rect.y / T;
            int blockMaxY = (block.rect.y + block.rect.height) / T;

            minTileX = Math.min(minTileX, blockMinX);
            minTileY = Math.min(minTileY, blockMinY);
            maxTileX = Math.max(maxTileX, blockMaxX);
            maxTileY = Math.max(maxTileY, blockMaxY);
        }

        int playerPixelX = spawnX * T;
        int playerPixelY = spawnY;

        pc.setX(playerPixelX);
        pc.setY(playerPixelY);
        pc.syncBounds();

        int playerTileX = spawnX;
        int playerTileY = Math.floorDiv(spawnY, T);
        fog = new FogOfWar(minTileX, minTileY, maxTileX, maxTileY, playerTileX, playerTileY,7);
    }

    public boolean levelComplete() {

        return false;
    }

    public ArrayList<Enemy> addEnemies(){
        ArrayList<Enemy> mobs = new ArrayList<Enemy>();

        mobs.add(enemyFactory.createSmallEnemy(45*T, -3*T,44*T,58*T));
        mobs.add(enemyFactory.createSmallEnemy(105*T, -6*T,105*T,114*T));
        mobs.add(enemyFactory.createBigEnemy(92*T,19*T,92*T,105*T));
        mobs.add(enemyFactory.createSmallEnemy(101*T, 19*T,101*T,107*T));

        mobs.add(enemyFactory.createSmallEnemy(164*T, 6*T,160*T,170*T));
        mobs.add(enemyFactory.createSmallEnemy(174*T, 6*T,170*T,180*T));
        mobs.add(enemyFactory.createBigEnemy(184*T,5*T,180*T,190*T));
        mobs.add(enemyFactory.createSmallEnemy(194*T, 6*T,190*T,200*T));
        mobs.add(enemyFactory.createSmallEnemy(204*T, 6*T,200*T,209*T));

        mobs.add(enemyFactory.createSmallEnemy(315*T, -22*T,314*T,328*T));
        mobs.add(enemyFactory.createSmallEnemy(358*T, -31*T,357*T,370*T));
        mobs.add(enemyFactory.createBigEnemy(358*T,-17*T,356*T,362*T));
        mobs.add(enemyFactory.createBigEnemy(400*T,-10*T,395*T,409*T));

        return mobs;
    }

    public void update() {
        for (Portal portal : portals) {
            if (pc.playerBounds.intersects(portal.rect)) {
                pc.x = portal.x;
                pc.y = portal.y;
                pc.syncBounds();
            }
        }

        pc.syncBounds();

        Point center = pc.getWorldCenter();
        int tileX = center.x / T;
        int tileY = center.y / T;

        fog.setPlayerPosition(tileX, tileY);
    }

    public ArrayList<ExplodingEnemy> addExploding() {
        ArrayList<ExplodingEnemy> explodingEnemies = new ArrayList<>();
        return explodingEnemies;
    }

    public ArrayList<CeilingMob> addCeiling() {
        ArrayList<CeilingMob> ceilingMobs = new ArrayList<>();
        return ceilingMobs;
    }


    public ArrayList<TentacleMob> addTentacle() {
        ArrayList<TentacleMob> tentacleMobs = new ArrayList<>();
        return tentacleMobs;
    }


    public ArrayList<GhostMob> addGhost() {
        ArrayList<GhostMob> ghostMobs = new ArrayList<>();

        ghostMobs.add(new GhostMob(118*T,-14*T));
        ghostMobs.add(new GhostMob(309*T,-31*T));
        ghostMobs.add(new GhostMob(482*T,-16*T));

        return ghostMobs;
    }

    public ArrayList<Horseman> addBoss() {
        bosses = new ArrayList<>();
        bosses.add(new Death(467*T,-500,462*T,482*T));
        return bosses;
    }

    public ArrayList<CagedNPC> addCage() {
        ArrayList<CagedNPC> cagedNPC = new ArrayList<>();

        cagedNPC.add(new CagedNPC(100*T,19*T));
        cagedNPC.add(new CagedNPC(347*T,-18*T));

        return cagedNPC;
    }

    public void drawBackground(Graphics g, Camera cam){
        createBackground(g,bg1,0.3,0,cam);
        createBackground(g,bg2,0.4,0,cam);
        createBackground(g,bg3,0.5,0,cam);
        createBackground(g,bg4,0.6,0,cam);
        createBackground(g,bg5,0.7,0,cam);
        createBackground(g,bg6,0.8,0,cam);
        createBackground(g,bg7,0.9,0,cam);
    }

    public void drawRectangles(Graphics g) {
        for (TileBlock ground : ground_pieces) {
            g.setColor(Color.GRAY);
            g.fillRect(ground.rect.x, ground.rect.y, ground.rect.width, ground.rect.height);
        }

        for (TileBlock platform : platforms) {
            g.setColor(Color.BLUE);
            g.fillRect(platform.rect.x, platform.rect.y, platform.rect.width, platform.rect.height);
        }

        for(Portal portal: portals){
            g.setColor(Color.YELLOW);
            g.fillRect(portal.rect.x, portal.rect.y, portal.rect.width, portal.rect.height);
        }
    }

    public void drawTiles(Graphics g){
        int camX = (int) Game.cam.x;
        int camY = (int) Game.cam.y;
        int viewWidth = (int) (Game.wndWidth / Game.cam.scale);
        int viewHeight = (int) (Game.wndHeight / Game.cam.scale);
        Rectangle viewport = new Rectangle(camX, camY, viewWidth, viewHeight);

        int k = 0;
        for(TileBlock block : ground_pieces) {
            if(!block.rect.intersects(viewport)) continue;
            if(block.tileID == -1) continue;
            for (int y = 0; y < block.rect.height; y += T) {
                for (int x = 0; x < block.rect.width; x += T) {
                    if (y == 0) {
                        if (k == 3)
                            k = 0;
                        g.drawImage(tiles[7 + k], block.rect.x + x, block.rect.y + y, null);
                        k++;
                    } else {
                        if (k == 3)
                            k = 0;
                        g.drawImage(tiles[k], block.rect.x + x, block.rect.y + y, null);
                        k++;
                    }
                }
            }
        }

        for(TileBlock block : platforms) {
            if(!block.rect.intersects(viewport)) continue;
            for (int x = 0; x < block.rect.width; x += T) {
                if(block.tileID != -1) {
                    if (x == 0)
                        g.drawImage(tiles[block.tileID - 1], block.rect.x + x, block.rect.y, null);
                    else if (x == block.rect.width - T)
                        g.drawImage(tiles[block.tileID + 1], block.rect.x + x, block.rect.y, null);
                    else
                        g.drawImage(tiles[block.tileID], block.rect.x + x, block.rect.y, null);
                }
            }
        }
    }


    public void drawBackgroundDetail(Graphics g){
        int camX = (int) Game.cam.x;
        int camY = (int) Game.cam.y;
        int camW = (int) (Game.wndWidth / Game.cam.scale);
        int camH = (int) (Game.wndHeight / Game.cam.scale);
        Rectangle viewport = new Rectangle(camX,camY,camW,camH);

        DecoSprite crane = new DecoSprite(churchSprite,"B",375*T,-1162);
        Rectangle craneBounds = new Rectangle(crane.x,crane.y,crane.sprite.getWidth(),crane.sprite.getHeight());
        if(craneBounds.intersects(viewport))
            g.drawImage(crane.sprite,crane.x,crane.y,null);

        for(DecoSprite dsprite : deco){
            if(dsprite.psp.equals("B")){
                Rectangle spriteBounds = new Rectangle(dsprite.x,dsprite.y,dsprite.sprite.getWidth(),dsprite.sprite.getHeight());
                if(spriteBounds.intersects(viewport))
                    g.drawImage(dsprite.sprite, dsprite.x, dsprite.y, null);
            }
        }
    }

    public void drawForegroundDetail(Graphics g){
        int camX = (int) Game.cam.x;
        int camY = (int) Game.cam.y;
        int camW = (int) (Game.wndWidth / Game.cam.scale);
        int camH = (int) (Game.wndHeight / Game.cam.scale);
        Rectangle viewport = new Rectangle(camX,camY,camW,camH);

        for(DecoSprite dsprite : deco){
            if(dsprite.psp.equals("F")){
                Rectangle spriteBounds = new Rectangle(dsprite.x,dsprite.y,dsprite.sprite.getWidth(),dsprite.sprite.getHeight());
                if(spriteBounds.intersects(viewport))
                    g.drawImage(dsprite.sprite, dsprite.x, dsprite.y, null);
            }
        }
    }

    public void draw(Graphics g) {
        drawBackgroundDetail(g);
        //drawRectangles(g);
        drawTiles(g);

        if (bosses != null) {
            boolean bossDead = true;
            for (Horseman boss : bosses) {
                if (!boss.isDead()) {
                    bossDead = false;
                    break;
                }
            }

            if (!bossDead) {
                drawFogOfWar(g, (int) Game.cam.getX(), (int) Game.cam.getY(), getWidth(), getHeight());
            } else {
                g.drawImage(Assets.getInstance().bossDefeatedSprite, 471*T, -142,null);
            }
        }
    }


    public void drawFogOfWar(Graphics g, int cameraX, int cameraY, int screenWidth, int screenHeight) {
        Color fogColor = new Color(0, 0, 0, 220);
        Graphics2D g2d = (Graphics2D) g;

        int buffer = 2;

        int tileStartX = (cameraX / T) - buffer;
        int tileEndX = (cameraX + screenWidth) / T + buffer;
        int tileStartY = (cameraY / T) - buffer;
        int tileEndY = (cameraY + screenHeight) / T + buffer;

        Point center = Game.pc.getWorldCenter();
        int playerTileX = center.x / T;
        int playerTileY = center.y / T;

        fog.setPlayerPosition(playerTileX, playerTileY);

        for (int x = tileStartX; x <= tileEndX; x++) {
            for (int y = tileStartY; y <= tileEndY; y++) {


                int worldX = x * T;
                int worldY = y * T;

                if (!fog.isVisible(x, y)) {
                    g2d.setColor(fogColor);
                    g2d.fillRect(worldX, worldY, T, T);
                }
            }
        }
    }
    public ArrayList<Horseman> getBosses() {
        return bosses;
    }

}
