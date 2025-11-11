package LevelEditing;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import Characters.*;
import Camera.Camera;
import Characters.EnemyFactory.Level2EnemyFactory;
import Graphics.ImageLoader;
import Graphics.TileBlock;
import Graphics.DecoSprite;
import Graphics.Assets;
import LevelEditing.Portal;
import Main.Game;

import Camera.FogOfWar;

import static Audio.AudioPlayer.stopMusic;
import static Main.Game.pc;

public class Level2 extends Level{
    private ArrayList<Horseman> bosses = new ArrayList<>();
    private Rectangle portalZone;
    public BufferedImage bg1, bg2;
    public BufferedImage wall1,wall2,wall3,wall4,wall5,wall6,wall7;
    public ArrayList<Portal> portals;
    private FogOfWar fog;

    public Level2() {
        portalZone = new Rectangle(194 * T, 6* T,   T, 4 * T);
        platforms = new ArrayList<>();
        ground_pieces = new ArrayList<>();
        deco = new ArrayList<DecoSprite>();
        deathZones = new ArrayList<>();
        portals = new ArrayList<>(3);

        spawnX = 4;
        spawnY = -2 * T;

        enemyFactory = new Level2EnemyFactory();

        portals.add(new Portal(new Rectangle(61*T,-9*T,1*T,1*T),-1*T,34*T));
        portals.add(new Portal(new Rectangle(70*T,36*T,1*T,1*T),81*T, -3*T));
        portals.add(new Portal(new Rectangle(126*T,14*T,1*T,1*T),134*T,-3*T));

        deathZones.add(new Rectangle(87*T,21*T,41*T,5*T));

        bg1 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level2/bg1.png"));
        bg2 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level2/bg2.png"));
        setMusic("music/lvl2_bgMusic.wav");

        wall1 = ImageLoader.LoadImage("/textures/level2/lvl2_wall1.png");
        wall2 = ImageLoader.LoadImage("/textures/level2/lvl2_wall2.png");
        wall3 = ImageLoader.LoadImage("/textures/level2/lvl2_wall3.png");
        wall4 = ImageLoader.LoadImage("/textures/level2/lvl2_wall4.png");
        wall5 = ImageLoader.LoadImage("/textures/level2/lvl2_wall5.png");
        wall6 = ImageLoader.LoadImage("/textures/level2/lvl2_wall6.png");
        wall7 = ImageLoader.LoadImage("/textures/level2/lvl2_wall7.png");

        loadLevelMap(ground_pieces, platforms, "/leveldata/level2.txt");
        loadLevelDeco(deco,"/leveldata/level2_deco.txt","/textures/level2/level2_deco.png");
        tiles = Assets.getInstance().initTiles("/textures/level2/level2_tilemap.png");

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
        fog = new FogOfWar(minTileX, minTileY, maxTileX, maxTileY, playerTileX, playerTileY,5);
    }

    public boolean levelComplete() {
        if (bosses == null) return false;

        boolean bossDead = true;
        for (Horseman boss : bosses) {
            if (!boss.isDead()) {
                bossDead = false;
                break;
            }
        }

        if (bossDead && portalZone.intersects(Game.pc.playerBounds)) {
            stopMusic();
            return true;
        }

        return false;
    }

    public ArrayList<Enemy> addEnemies(){
        ArrayList<Enemy> mobs = new ArrayList<Enemy>();

        mobs.add(enemyFactory.createSmallEnemy(30*T, 3*T,22*T,46*T));
        mobs.add(enemyFactory.createSmallEnemy(38*T,3*T,22*T,46*T));
        mobs.add(enemyFactory.createSmallEnemy(61*T,0,61*T,70*T));
        mobs.add(enemyFactory.createBigEnemy(72*T,-10*T,71*T,85*T));
        mobs.add(enemyFactory.createBigEnemy(10*T,36*T,6*T,22*T));
        mobs.add(enemyFactory.createSmallEnemy(36*T,36*T,22*T,42*T));
        mobs.add(enemyFactory.createBigEnemy(10*T,36*T,6*T,22*T));
        mobs.add(enemyFactory.createBigEnemy(62*T,34*T,60*T,63*T));
        mobs.add(enemyFactory.createSmallEnemy(130*T,-1*T,128*T,139*T));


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
        for (Rectangle d : deathZones)
            if(d.intersects(Game.pc.playerBounds)){
                Game.pc.setHealth(0);
            }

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

        tentacleMobs.add(new TentacleMob(100*T,0*T-10));
        tentacleMobs.add(new TentacleMob(80*T,16*T-10));
        tentacleMobs.add(new TentacleMob(10*T,38*T-10));

        return tentacleMobs;
    }

    public ArrayList<GhostMob> addGhost() {
        ArrayList<GhostMob> ghostMobs = new ArrayList<>();
        return ghostMobs;
    }

    public ArrayList<Horseman> addBoss() {
        bosses = new ArrayList<>();
        bosses.add(new Pestilence(183*T,-5*T,175*T,195*T));
        return bosses;
    }

    public ArrayList<CagedNPC> addCage() {
        ArrayList<CagedNPC> cagedNPC = new ArrayList<>();

        cagedNPC.add(new CagedNPC(72*T,14*T));
        cagedNPC.add(new CagedNPC(31*T,35*T));

        return cagedNPC;
    }

    public void drawBackground(Graphics g, Camera cam){
        createBackground(g,bg1,0.5,0,cam);
        createBackground(g,bg2,0.6,0,cam);
    }

    public void drawRectangles(Graphics g){
        for(TileBlock ground : ground_pieces){
            g.setColor(Color.GRAY);
            g.fillRect(ground.rect.x,ground.rect.y,ground.rect.width,ground.rect.height);
        }

        for(TileBlock platform: platforms){
            g.setColor(Color.GRAY);
            g.fillRect(platform.rect.x,platform.rect.y,platform.rect.width,platform.rect.height);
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

        int k=0; //contor pentru variatia de tile;
        for (TileBlock block : ground_pieces){
            if(!block.rect.intersects(viewport)) continue;
            for(int x = 0; x < block.rect.width; x += T){
                for(int y = 0; y < block.rect.height; y += T){
                    if(block.tileID == 2){
                        if(y == 0){
                            if(x == block.rect.width - T)
                                g.drawImage(tiles[block.tileID + 3], block.rect.x + x, block.rect.y + y, null);
                            else
                                g.drawImage(tiles[block.tileID + 2], block.rect.x + x, block.rect.y + y, null);
                        }
                        else{
                            if(y==T)
                                g.drawImage(tiles[block.tileID - 2], block.rect.x + x, block.rect.y + y, null);
                            else{
                                if(k == 19) {
                                    g.drawImage(tiles[block.tileID - 1], block.rect.x + x, block.rect.y + y, null);
                                    k = 0;
                                } else g.drawImage(tiles[block.tileID - 2], block.rect.x + x, block.rect.y + y, null);
                                k++;
                            }
                        }
                    }
                }
            }
        }

        for(TileBlock block : platforms){
            if(!block.rect.intersects(viewport)) continue;
            for(int x = 0; x < block.rect.width; x += T){
                if(x == block.rect.width - T)
                    g.drawImage(tiles[block.tileID + 1], block.rect.x + x, block.rect.y, null);
                else
                    g.drawImage(tiles[block.tileID],block.rect.x + x,block.rect.y,null);
            }
        }
    }

    public void drawBackgroundDetail(Graphics g){
        g.drawImage(wall1,-4*T,-5*T,null);
        g.drawImage(wall2,46*T,-2*T,null);
        g.drawImage(wall3,61*T,-18*T,null);
        g.drawImage(wall4,-4*T,31*T,null);
        g.drawImage(wall5,42*T,31*T,null);
        g.drawImage(wall6,71*T,13*T,null);
        g.drawImage(wall7, 132*T,-19*T,null);

    }
    public void drawForegroundDetail(Graphics g){
        int camX = (int) Game.cam.x;
        int camY = (int) Game.cam.y;
        int camW = (int) (Game.wndWidth / Game.cam.scale);
        int camH = (int) (Game.wndHeight / Game.cam.scale);
        Rectangle viewport = new Rectangle(camX,camY,camW,camH);

        for(DecoSprite dsprite : deco) {
            if(dsprite.psp.equals("F")){
                Rectangle spriteBounds = new Rectangle(dsprite.x,dsprite.y,dsprite.sprite.getWidth(),dsprite.sprite.getHeight());
                if(spriteBounds.intersects(viewport))
                    g.drawImage(dsprite.sprite, dsprite.x + dsprite.sprite.getWidth(), dsprite.y,-dsprite.sprite.getWidth(),dsprite.sprite.getHeight(), null);
            }
        }
    }

    public void draw(Graphics g){
        drawBackgroundDetail(g);
        drawTiles(g);
        drawFogOfWar(g, (int) Game.cam.getX(), (int) Game.cam.getY(), getWidth(), getHeight());
        if (bosses != null) {
            boolean bossDead = true;
            for (Horseman boss : bosses) {
                if (!boss.isDead()) {
                    bossDead = false;
                    break;
                }
            }

            if (bossDead) {
                if (bossDead) {
                    //g.setColor(new Color(0, 255, 200, 180));
                    //g.fillRect(portalZone.x, portalZone.y, portalZone.width, portalZone.height);
                    //g.setColor(Color.BLACK);
                    //g.drawRect(portalZone.x, portalZone.y, portalZone.width, portalZone.height);
                    g.drawImage(portalSprite,portalZone.x,portalZone.y,portalSprite.getWidth(), portalSprite.getHeight(),null);
                }

            }
        }
    }

    public void drawFogOfWar(Graphics g, int cameraX, int cameraY, int screenWidth, int screenHeight) {
        Color fogColor = new Color(0, 0, 0, 220);
        Graphics2D g2d = (Graphics2D) g;

        int buffer = 2; // pentru a preveni "border pop-in"

        // Interval de tile-uri vizibile pe ecran
        int tileStartX = (cameraX / T) - buffer;
        int tileEndX = (cameraX + screenWidth) / T + buffer;
        int tileStartY = (cameraY / T) - buffer;
        int tileEndY = (cameraY + screenHeight) / T + buffer;

        // Obține poziția jucătorului în lume
        Point center = Game.pc.getWorldCenter();
        int playerTileX = center.x / T;
        int playerTileY = center.y / T;

        fog.setPlayerPosition(playerTileX, playerTileY);

        for (int x = tileStartX; x <= tileEndX; x++) {
            for (int y = tileStartY; y <= tileEndY; y++) {

                // Poziție absolută în lume (nu ajustăm manual cu camera)
                int worldX = x * T;
                int worldY = y * T;

                // Desenează ceață doar dacă tile-ul nu e vizibil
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