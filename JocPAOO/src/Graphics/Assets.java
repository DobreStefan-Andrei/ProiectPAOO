package Graphics;

import java.awt.image.BufferedImage;

public class Assets {
    private static Assets instance;

    public static final int TILE_WIDTH = 32, TILE_HEIGHT = 32;

    public BufferedImage playerIdle;
    public BufferedImage playerCrouch;
    public BufferedImage playerShoot;
    public BufferedImage playerDash;
    public BufferedImage[] playerMovement = new BufferedImage[4];
    public BufferedImage[] playerJump = new BufferedImage[5];
    public BufferedImage[] playerAttack = new BufferedImage[7];


    public BufferedImage healthBarFrame;
    public BufferedImage playerIcon;
    public BufferedImage potion;
    public BufferedImage bullet;

    public BufferedImage[] snatcherSprites;
    public BufferedImage sludgeIdle;
    public BufferedImage[] sludgeAttack;
    public BufferedImage[] sludgeExit;
    public BufferedImage[] ghostSprites;
    public BufferedImage[] kamikazeSprites;
    public BufferedImage[] kamikazeBoom;

    public BufferedImage[] famineVortexAttack;
    public BufferedImage famineSpikeAttack;
    public BufferedImage[] deathVortexAttack;
    public BufferedImage deathSpikeAttack;
    public BufferedImage[] warFireAttack;
    public BufferedImage[] deathFireAttack;
    public BufferedImage pestilenceArrowAttack;
    public BufferedImage deathArrowAttack;

    public BufferedImage cage, cage_freed;
    public BufferedImage crane;
    public BufferedImage church;
    public BufferedImage bossDefeatedSprite;
    public BufferedImage portal;
    public BufferedImage Meniu;


    private Assets() {
        healthBarFrame = ImageLoader.LoadImage("/sprites/player/viata.png");
        playerIcon = ImageLoader.LoadImage("/sprites/player/icon.png");
        potion = ImageLoader.LoadImage("/sprites/player/medkit.png");
        bullet = ImageLoader.LoadImage("/sprites/player/bullet.png");

        cage = ImageLoader.LoadImage("/sprites/misc/cage.png");
        cage_freed = ImageLoader.LoadImage("/sprites/misc/cage-freed.png");
        crane = ImageLoader.LoadImage("/textures/level1/lvl1_crane.png");
        church = ImageLoader.LoadImage("/textures/level4/lvl4_church.png");
        portal = ImageLoader.LoadImage("/sprites/misc/portal.png");

        loadSnatcherSprites();
        loadSludgeSprites();
        loadKamikazeSprites();
        loadGhostSprites();

        famineVortexAttack = loadVortexSpecial("famine");
        famineSpikeAttack = ImageLoader.LoadImage("/sprites/bosses/famineSpike.png");
        deathVortexAttack = loadVortexSpecial("death");
        deathSpikeAttack = ImageLoader.LoadImage("/sprites/bosses/deathSpike.png");
        warFireAttack = loadFireSpecial("war");
        deathFireAttack = loadFireSpecial("death");
        pestilenceArrowAttack = ImageLoader.LoadImage("/sprites/bosses/pestilenceArrow.png");
        deathArrowAttack = ImageLoader.LoadImage("/sprites/bosses/deathArrow.png");
        bossDefeatedSprite = ImageLoader.LoadImage("/sprites/misc/steag.png");
        Meniu = ImageLoader.LoadImage("/sprites/misc/Meniu.png");

    }

    public static Assets getInstance(){
        if(instance == null){
            instance = new Assets();
        }
        return instance;
    }


    public void loadPlayerSprites(){
        BufferedImage sheet = ImageLoader.LoadImage("/sprites/player/nobody-spritesheet.png");

        playerIdle = sheet.getSubimage(0,0,64,64);
        playerCrouch = sheet.getSubimage(64,0,64,64);
        playerShoot = sheet.getSubimage(128,0,64,64);
        playerDash = sheet.getSubimage(192,0,96,64);
        for (int i = 0; i < 4; i++) {
            playerMovement[i] = sheet.getSubimage(i * 64, 64, 64, 64);
        }
        for(int i=0; i<5; i++){
            playerJump[i] = sheet.getSubimage(i*96,128,96,64);
        }
        for(int i=0; i<7; i++){
            playerAttack[i] = sheet.getSubimage(i*128,192,128,96);
        }
    }

    public MonsterSprites loadEnemySprites(String type, int size){
        BufferedImage sheet = ImageLoader.LoadImage("/sprites/enemies/" + type + "-spritesheet.png");

        BufferedImage idle = sheet.getSubimage(0,0,size,size);
        BufferedImage[] movement = new BufferedImage[4];
        for(int i=0; i < 4; i++){
            movement[i] = sheet.getSubimage(i*size,size,size,size);
        }
        BufferedImage[] attack = new BufferedImage[5];
        for(int i=0;i<5;i++){
            attack[i] = sheet.getSubimage(i*(size+32),2*size,size + 32,size);
        }

        return new MonsterSprites(idle,movement,attack);
    }

    public MonsterSprites loadBossSprites(String type){
        BufferedImage sheet = ImageLoader.LoadImage("/sprites/bosses/"+type+"-spritesheet.png");

        BufferedImage idle = sheet.getSubimage(0,0,160,160);
        BufferedImage[] movement = new BufferedImage[7];
        for(int i=0; i<7; i++){
            movement[i] = sheet.getSubimage(i*182,160,182,160);
        }

        return new MonsterSprites(idle,movement,null);
    }

    public BufferedImage[] loadBossAttackSprites(){
        BufferedImage sheet = ImageLoader.LoadImage("/sprites/bosses/boss_attack-spritesheet.png");

        BufferedImage[] attack = new BufferedImage[40];
        int k = 0;
        for(int j=0; j<4; j++) {
            for (int i = 0; i < 10; i++) {
                attack[k] = sheet.getSubimage(i * 128, j * 128,128,128);
                k++;
            }
        }
        return attack;
    }

    public BufferedImage[] loadShieldSprites(String type){
        if(type == "player")
            type = "player/"+type;
        else
            type = "bosses/"+type;
        BufferedImage sheet = ImageLoader.LoadImage("/sprites/"+type+"Shield-spritesheet.png");

        BufferedImage[] shield = new BufferedImage[54];
        int k = 0;
        for(int j=0; j<6; j++) {
            for (int i = 0; i < 9; i++) {
                shield[k] = sheet.getSubimage(i * 421, j * 425,421,425);
                k++;
            }
        }
        return shield;
    }

    public BufferedImage[] loadVortexSpecial(String type){
        BufferedImage sheet = ImageLoader.LoadImage("/sprites/bosses/"+type+"Vortex-spritesheet.png");

        BufferedImage[] special = new BufferedImage[17];
        int k = 0;
        for (int i = 0; i < 17; i++) {
            special[k] = sheet.getSubimage(i * 64, 0,64,64);
            k++;
        }
        return special;
    }

    public BufferedImage[] loadFireSpecial(String type){
        BufferedImage sheet = ImageLoader.LoadImage("/sprites/bosses/"+type+"Fire-spritesheet.png");

        BufferedImage[] special = new BufferedImage[54];
        int k = 0;
        for(int j=0; j < 6; j++) {
            for (int i = 0; i < 9; i++) {
                special[k] = sheet.getSubimage(i * 517, j * 246,517,246);
                k++;
            }
        }
        return special;
    }

    public void loadSnatcherSprites(){
        BufferedImage sheet = ImageLoader.LoadImage("/sprites/enemies/snatcher-spritesheet.png");
        snatcherSprites = new BufferedImage[2];

        snatcherSprites[0] = sheet.getSubimage(0,0,32,208);
        snatcherSprites[1] = sheet.getSubimage(32,0,32,208);
    }

    public void loadSludgeSprites(){
        BufferedImage sheet = ImageLoader.LoadImage("/sprites/enemies/sludge-spritesheet.png");

        sludgeAttack = new BufferedImage[4];
        sludgeExit = new BufferedImage[3];
        sludgeIdle = sheet.getSubimage(0,0,278,42);

        int k=0;
        for(int i=3; i<7; i++) {
            sludgeAttack[k] = sheet.getSubimage(0, i * 42, 278, 42);
            k++;
        }

        k = 0;
        for(int i=7; i<10; i++){
            sludgeExit[k] = sheet.getSubimage(0,i*42,278,42);
            k++;
        }
    }

    public void loadKamikazeSprites(){
        BufferedImage sheet = ImageLoader.LoadImage("/sprites/enemies/kamikaze-spritesheet.png");
        BufferedImage explosion = ImageLoader.LoadImage("/sprites/enemies/kamikazeBoom.png");
        kamikazeSprites = new BufferedImage[4];
        kamikazeBoom = new BufferedImage[10];

        for(int i=0; i<4; i++){
            kamikazeSprites[i] = sheet.getSubimage(i*64,0,64,32);
        }
        for(int i=0;i<10;i++){
            kamikazeBoom[i] = explosion.getSubimage(i*64,0,64,64);
        }
    }

    public void loadGhostSprites(){
        BufferedImage sheet = ImageLoader.LoadImage("/sprites/enemies/ghost-spritesheet.png");
        ghostSprites = new BufferedImage[2];

        for(int i=0; i<2; i++){
            ghostSprites[i] = sheet.getSubimage(64*i,0,64,64);
        }
    }

    public BufferedImage[] initTiles(String path){
        BufferedImage tilemap = ImageLoader.LoadImage(path);
        int mapCols = tilemap.getWidth() / TILE_WIDTH;
        int mapRows = tilemap.getHeight() / TILE_HEIGHT;
        int totalTiles = mapCols * mapRows;
        BufferedImage[] tiles = new BufferedImage[totalTiles];

        int k = 0;
        for (int i = 0; i < mapRows; i++)
            for (int j = 0; j < mapCols; j++) {
                tiles[k] = tilemap.getSubimage(j * TILE_WIDTH, i * TILE_HEIGHT, TILE_WIDTH, TILE_HEIGHT);
                k++;
            }
        return tiles;
    }
}
