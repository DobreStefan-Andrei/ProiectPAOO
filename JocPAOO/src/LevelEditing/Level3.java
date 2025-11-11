package LevelEditing;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import Camera.Camera;
import Characters.*;
import Characters.EnemyFactory.Level3EnemyFactory;
import Graphics.ImageLoader;
import Graphics.TileBlock;
import Graphics.DecoSprite;
import Graphics.Assets;
import LevelEditing.Portal;
import Main.Game;

import static Audio.AudioPlayer.stopMusic;

public class Level3 extends Level{
    public BufferedImage bg1, bg2, bg3,bg4,bg5;
    private ArrayList<Horseman> bosses = new ArrayList<>();
    private Rectangle portalZone;

    public Level3(){
        portalZone = new Rectangle(229 * T, 33 * T,  T, 4 * T);
        ground_pieces = new ArrayList<>();
        platforms = new ArrayList<>();
        deco = new ArrayList<DecoSprite>();
        deathZones = new ArrayList<>();

        spawnX = 0;
        spawnY = 0;

        deathZones.add(new Rectangle(128*T,25*T,36*T,5*T));

        enemyFactory = new Level3EnemyFactory();

        bg1 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level3/bg1.png"));
        bg2 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level3/bg2.png"));
        bg3 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level3/bg3.png"));
        bg4 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level3/bg4.png"));
        bg5 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level3/bg5.png"));
        setMusic("music/lvl3_bgMusic.wav");

        loadLevelMap(ground_pieces,platforms,"/leveldata/level3.txt");
        loadLevelDeco(deco,"/leveldata/level3_deco.txt","/textures/level3/level3_deco.png");
        tiles = Assets.getInstance().initTiles("/textures/level3/level3_tilemap.png");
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

        mobs.add(enemyFactory.createSmallEnemy(66*T, 17*T,66*T,68*T));
        mobs.add(enemyFactory.createSmallEnemy(78*T, 19*T,78*T,84*T));
        mobs.add(enemyFactory.createSmallEnemy(66*T, 10*T,64*T,80*T));
        mobs.add(enemyFactory.createBigEnemy(110*T,16*T,105*T,120*T));
        mobs.add(enemyFactory.createSmallEnemy(110*T, 2*T,108*T,120*T));
        mobs.add(enemyFactory.createBigEnemy(136*T,5*T,135*T,140*T));
        mobs.add(enemyFactory.createBigEnemy(147*T,5*T,146*T,151*T));
        mobs.add(enemyFactory.createSmallEnemy(177*T, 15*T,175*T,180*T));

        return mobs;
    }

    public void update(){
        for (Rectangle d : deathZones)
            if(d.intersects(Game.pc.playerBounds)){
                Game.pc.setHealth(0);
            }
    }

    public ArrayList<ExplodingEnemy> addExploding() {
        ArrayList<ExplodingEnemy> explodingEnemies = new ArrayList<>();
        return explodingEnemies;
    }

    public ArrayList<CeilingMob> addCeiling() {
        ArrayList<CeilingMob> ceilingMobs = new ArrayList<>();

        ceilingMobs.add(new CeilingMob(72*T, 13*T));
        ceilingMobs.add(new CeilingMob(88*T, 15*T));
        ceilingMobs.add(new CeilingMob(130*T, 12*T));
        ceilingMobs.add(new CeilingMob(138*T, 12*T));
        ceilingMobs.add(new CeilingMob(148*T,12*T));
        ceilingMobs.add(new CeilingMob(156*T,12*T));

        return ceilingMobs;
    }

    public ArrayList<TentacleMob> addTentacle() {
        ArrayList<TentacleMob> tentacleMobs = new ArrayList<>();
        return tentacleMobs;
    }

    public ArrayList<GhostMob> addGhost() {
        ArrayList<GhostMob> ghostMobs = new ArrayList<>();
        return ghostMobs;
    }

    public ArrayList<Horseman> addBoss() {
        bosses = new ArrayList<>();
        bosses.add(new Famine(215*T,-5*T,200*T,230*T));
        return bosses;
    }

    public ArrayList<CagedNPC> addCage() {
        ArrayList<CagedNPC> cagedNPC = new ArrayList<>();

        cagedNPC.add(new CagedNPC(142*T,4*T));
        cagedNPC.add(new CagedNPC(142*T,16*T));

        return cagedNPC;
    }

    public void drawBackground(Graphics g, Camera cam){
        createBackground(g,bg1,0.5,0,cam);
        createBackground(g,bg2,0.6,0,cam);
        createBackground(g,bg3,0.7,0,cam);
        createBackground(g,bg4,0.8,0,cam);
        createBackground(g,bg5,0.9,0,cam);

    }

    public void drawRectangles(Graphics g) {
        for (TileBlock ground : ground_pieces) {
            g.setColor(Color.GRAY);
            g.fillRect(ground.rect.x, ground.rect.y, ground.rect.width, ground.rect.height);
        }

        for (TileBlock platform : platforms) {
            g.setColor(Color.GRAY);
            g.fillRect(platform.rect.x, platform.rect.y, platform.rect.width, platform.rect.height);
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
            for (int y = 0; y < block.rect.height; y += T) {
                for (int x = 0; x < block.rect.width; x += T) {
                    if(block.tileID == 0) {
                        if (y == 0) {
                            if (k == 3)
                                k = 0;
                            g.drawImage(tiles[3 + k + block.tileID], block.rect.x + x, block.rect.y + y, null);
                            k++;
                        } else {
                            if (k == 3)
                                k = 0;
                            g.drawImage(tiles[k + block.tileID], block.rect.x + x, block.rect.y + y, null);
                            k++;
                        }
                    } else if(block.tileID == 6) {
                        if(y == 0) {
                            g.drawImage(tiles[block.tileID], block.rect.x + x, block.rect.y + y, null);
                        } else g.drawImage(tiles[block.tileID + 7],block.rect.x + x,block.rect.y + y,null);
                    }
                }
            }
        }

        for(TileBlock block : platforms) {
            for( int x = 0; x < block.rect.width; x+=T){
                if(x == 0) {
                    g.drawImage(tiles[block.tileID - 1],block.rect.x + x,block.rect.y, null);
                }
                else if( x == block.rect.width - T) {
                    g.drawImage(tiles[block.tileID + 1],block.rect.x + x,block.rect.y,null);
                }
                else {
                    g.drawImage(tiles[block.tileID],block.rect.x + x,block.rect.y,null);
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

        for(DecoSprite dsprite : deco) {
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

        for(DecoSprite dsprite : deco) {
            if(dsprite.psp.equals("F")){
                Rectangle spriteBounds = new Rectangle(dsprite.x,dsprite.y,dsprite.sprite.getWidth(),dsprite.sprite.getHeight());
                if(spriteBounds.intersects(viewport))
                    g.drawImage(dsprite.sprite, dsprite.x, dsprite.y, null);
            }
        }

    }

    public void draw(Graphics g){
        //drawRectangles(g);
        drawBackgroundDetail(g);
        drawTiles(g);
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
}
