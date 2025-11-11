package LevelEditing;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import Characters.*;
import Camera.Camera;
import Characters.EnemyFactory.EnemyFactory;
import Characters.EnemyFactory.Level1EnemyFactory;
import Graphics.ImageLoader;
import Graphics.TileBlock;
import Graphics.DecoSprite;
import Main.Game;
import Graphics.Assets;

import static Audio.AudioPlayer.stopMusic;


public class Level1 extends Level{

    private ArrayList<Horseman> bosses = new ArrayList<>();
    private Rectangle portalZone;
    public BufferedImage bg1, bg2, bg3, bg4, bg5;
    public BufferedImage craneSprite;

    public Level1(){
        portalZone = new Rectangle(242 * T, 14* T,   T, 4 * T);
        platforms = new ArrayList<>();
        ground_pieces = new ArrayList<>();
        deco = new ArrayList<DecoSprite>();
        deathZones = new ArrayList<>();
        spawnX = 100;
        spawnY = 100;

        enemyFactory = new Level1EnemyFactory();

        deathZones.add(new Rectangle(52*T,30*T,13*T,5*T));


        bg1 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level1/bg1.png"));
        bg2 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level1/bg2.png"));
        bg3 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level1/bg3.png"));
        bg4 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level1/bg4.png"));
        bg5 = ImageLoader.scaleToScreen(ImageLoader.LoadImage("/textures/level1/bg5.png"));
        setMusic("music/lvl1_bgMusic.wav");


        loadLevelMap(ground_pieces,platforms,"/leveldata/level1.txt");
        loadLevelDeco(deco,"/leveldata/level1_deco.txt","/textures/level1/level1_deco.png");
        tiles = Assets.getInstance().initTiles("/textures/level1/level1_tilemap.png");
        craneSprite = ImageLoader.LoadImage("/textures/level1/lvl1_crane.png");
    }

    @Override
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
        mobs.add(enemyFactory.createSmallEnemy(34*T, 0,34*T,50*T));
        mobs.add(enemyFactory.createSmallEnemy(87*T, 0,86*T,96*T));
        mobs.add(enemyFactory.createSmallEnemy(94*T,0,86*T,96*T));
        mobs.add(enemyFactory.createBigEnemy(107*T,-10*T,106*T,112*T));
        mobs.add(enemyFactory.createSmallEnemy(122*T,-8*T,115*T,132*T));
        mobs.add(enemyFactory.createSmallEnemy(147*T,4*T,146*T,158*T));
        mobs.add(enemyFactory.createBigEnemy(158*T,15*T,155*T,195*T));
        return mobs;
    }

    public void update() {
        for (Rectangle d : deathZones)
            if(d.intersects(Game.pc.playerBounds)){
                Game.pc.setHealth(0);
            }
    }

    public ArrayList<ExplodingEnemy> addExploding() {
        ArrayList<ExplodingEnemy> explodingEnemies = new ArrayList<>();

        explodingEnemies.add(new ExplodingEnemy(134*T, -7*T));
        explodingEnemies.add(new ExplodingEnemy(194*T, 18*T));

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
        return ghostMobs;
    }

    public ArrayList<Horseman> addBoss() {
        bosses = new ArrayList<>();
        bosses.add(new War(232 * T, -5 * T, 223 * T, 242 * T));
        return bosses;
    }

    public ArrayList<CagedNPC> addCage() {
        ArrayList<CagedNPC> cagedNPC = new ArrayList<>();
        cagedNPC.add(new CagedNPC(92*T,-11*T));
        cagedNPC.add(new CagedNPC(170*T,16*T));

        return cagedNPC;
    }


    public void drawBackground(Graphics g, Camera cam){
        createBackground(g,bg1,0.5,0,cam);
        createBackground(g,bg2,0.6,0,cam);
        createBackground(g,bg3,0.7,0,cam);
        createBackground(g,bg4,0.8,0,cam);
        createBackground(g,bg5,0.9,200,cam);
    }

    //doar pentru testing;
    public void drawRectangles(Graphics g){
        for(TileBlock ground : ground_pieces){
            g.setColor(Color.GRAY);
            g.fillRect(ground.rect.x,ground.rect.y,ground.rect.width,ground.rect.height);
        }
    }

    public void drawTiles(Graphics g){

        int camX = (int) Game.cam.x;
        int camY = (int) Game.cam.y;
        int viewWidth = (int) (Game.wndWidth / Game.cam.scale);
        int viewHeight = (int) (Game.wndHeight / Game.cam.scale);
        Rectangle viewport = new Rectangle(camX, camY, viewWidth, viewHeight);

        int k = 0;// contor pt a da cycle prin diferitele tile-uri de sol;
        int k_drain = 0;// contor pt a pune o suprafata cu sewer drain din loc in loc;
        for (TileBlock block : ground_pieces){
            if(!block.rect.intersects(viewport)) continue;
            for (int x = 0, wndR = 0; x < block.rect.width; x += T, wndR += 1) {
                for (int y = 0; y < block.rect.height; y += T) {
                    if (block.tileID == 7 || block.tileID == 21) { // cu privire la blocuri:
                        if (x == 0) { // left edge
                            if (y == 0)
                                g.drawImage(tiles[block.tileID + 7],block.rect.x + x, block.rect.y + y,null);
                            else if(y==block.rect.height - T)
                                g.drawImage(tiles[block.tileID],block.rect.x + x, block.rect.y + y, null);
                            else
                                g.drawImage(tiles[block.tileID + 3],block.rect.x + x, block.rect.y + y, null);
                        }
                        else if(x == block.rect.width - T){ // right edge
                            if (y == 0)
                                g.drawImage(tiles[block.tileID + 9],block.rect.x + x, block.rect.y + y,null);
                            else if(y==block.rect.height - T)
                                g.drawImage(tiles[block.tileID + 2],block.rect.x + x, block.rect.y + y, null);
                            else
                                g.drawImage(tiles[block.tileID + 5],block.rect.x + x, block.rect.y + y, null);
                        }
                        else{
                            if(y == 0)
                                g.drawImage(tiles[block.tileID + 8],block.rect.x + x, block.rect.y + y,null);
                            else if(y == block.rect.height - T)
                                g.drawImage(tiles[block.tileID + 1],block.rect.x + x, block.rect.y + y,null);
                            else{
                                if(wndR % 2 != 0 && y % 64 == 0)
                                    g.drawImage(tiles[block.tileID + 10],block.rect.x + x, block.rect.y + y,null);
                                else
                                    g.drawImage(tiles[block.tileID + 4],block.rect.x + x, block.rect.y + y,null);
                            }
                        }
                    }
                    else if(block.tileID == 4){
                        if(y == 0) { // la suprafata;
                            if(k_drain == 6) {
                                g.drawImage(tiles[5], block.rect.x + x, block.rect.y + y, null);
                                k_drain = 0;
                            }else
                                g.drawImage(tiles[4], block.rect.x + x, block.rect.y + y, null);
                            k_drain++;
                        }
                        else { // in subteran;
                            if (k == 3)
                                k = 0;
                            g.drawImage(tiles[k], block.rect.x + x, block.rect.y + y, null);
                            k++;
                        }
                    } else if(block.tileID == 3){ // strada
                        if(y == 0){
                            g.drawImage(tiles[3],block.rect.x + x, block.rect.y + y, null);
                        }
                        else{
                            if(k==3)
                                k = 0;
                            g.drawImage(tiles[k], block.rect.x + x, block.rect.y + y, null);
                            k++;
                        }
                    } else if(block.tileID == 6){ // grass
                        if(y==0){
                            if(k==3)
                                k = 0;
                            g.drawImage(tiles[k+46], block.rect.x + x, block.rect.y + y, null);
                            k++;
                        }
                        else{
                            if(k==3)
                                k = 0;
                            g.drawImage(tiles[k], block.rect.x + x, block.rect.y + y, null);
                            k++;
                        }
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

        DecoSprite crane = new DecoSprite(craneSprite,"B",4250,-954);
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
