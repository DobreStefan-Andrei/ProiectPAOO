package Main;

import Characters.*;
import DataBase.DatabaseManager;
import Graphics.Assets;
import LevelEditing.Level;
import Camera.Camera;
import LevelEditing.Level2;
import LevelEditing.Level4;
import LevelEditing.LevelManager;
import Score.Score;
import Characters.CeilingMob;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferStrategy;
import java.lang.reflect.Array;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;

import Characters.TentacleMob;
import Characters.Horseman;
import Characters.CagedNPC;

import javax.swing.*;

import static LevelEditing.LevelManager.currentLevel;

public class Game extends Canvas implements Runnable {
    private Thread gameThread;
    private boolean running = false;
    private LevelManager levelManager;
    private boolean playerJustDied = false;
    private int deathCounter = 0; // numără frame-uri
    private final int DEATH_WAIT_FRAMES = 300; // 3 secunde la 60 FPS
    private int startScore = 0;


    public static int wndWidth, wndHeight;
    public static Player pc;
    public static Level lvl;
    public static Camera cam;
    public static ArrayList<Enemy> mobs;
    public static ArrayList<ExplodingEnemy> explodingEnemies;
    public static ArrayList<CeilingMob> ceilingMobs;
    public static ArrayList<Projectiles> projectiles;
    public static ArrayList<TentacleMob> tentacleMobs;
    public static ArrayList<GhostMob> ghostMobs;
    public static ArrayList<Horseman> bosses;
    public static ArrayList<CagedNPC> cagedNPC;
    public static Score score;

    private int currentID;


    public static int currentSaveID = -1;

    public void setCurrentSaveId(int id) {
        this.currentSaveID = id;
    }

    public int getCurrentSaveId() {
        return currentSaveID;
    }

    private DatabaseManager dbManager;

    static boolean loadGameRequested = false;

    public static void requestLoadGame() {
        loadGameRequested = true;
    }

    private void saveCurrentGameState() {
        assignIDs();
        int currentScore = score.getValue();

        dbManager.saveGame(new DatabaseManager.GameData(
                currentSaveID,
                levelManager.getCurrentLevelIndex(),
                currentScore,
                pc.getX(),
                pc.getY(),
                pc.getHealth(),
                pc.getStamina(),
                pc.getHealCharges()
        ));

        dbManager.saveEnemiesAndNPCs(currentSaveID, mobs, explodingEnemies, ceilingMobs, tentacleMobs, ghostMobs, bosses, cagedNPC);


        dbManager.saveMetadata(currentSaveID, "Save " + currentSaveID, "Saved at " + LocalDateTime.now().toString());


        try {
            dbManager.updateLeaderboard(currentSaveID, currentScore);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private void assignIDs() {
        currentID = 0;
        for (Enemy e : mobs)
            e.setID(currentID++);
        for (ExplodingEnemy e : explodingEnemies)
            e.setID(currentID++);
        for (CeilingMob e : ceilingMobs)
            e.setID(currentID++);
        for (TentacleMob e : tentacleMobs)
            e.setID(currentID++);
        for (GhostMob e : ghostMobs)
            e.setID(currentID++);
        for (Horseman e : bosses)
            e.setID(currentID++);
        for (CagedNPC e : cagedNPC)
            e.setID(currentID++);
    }

    private <T> void filterEntitiesBySavedData(ArrayList<T> entities, ArrayList<DatabaseManager.EnemyData> savedEnemyData) {
        entities.removeIf(entity -> {
            int entityID = -1;
            if (entity instanceof Enemy) entityID = ((Enemy) entity).getID();
            else if (entity instanceof ExplodingEnemy) entityID = ((ExplodingEnemy) entity).getID();
            else if (entity instanceof CeilingMob) entityID = ((CeilingMob) entity).getID();
            else if (entity instanceof TentacleMob) entityID = ((TentacleMob) entity).getID();
            else if (entity instanceof GhostMob) entityID = ((GhostMob) entity).getID();
            else if (entity instanceof Horseman) entityID = ((Horseman) entity).getID();
            else if (entity instanceof CagedNPC) entityID = ((CagedNPC) entity).getID();
            else return true;


            for (DatabaseManager.EnemyData ed : savedEnemyData) {
                if (ed.id == entityID) {
                    return false;
                }
            }

            return true;
        });
    }

    public boolean loadFromSaveId(int saveId) {
        DatabaseManager.GameData data = dbManager.loadGame(saveId);
        if (data == null) return false;

        ArrayList<DatabaseManager.EnemyData> enemyDataList = DatabaseManager.loadEnemiesAndNPCs(saveId);
        if (enemyDataList == null) return false;

        if (lvl != null) {
            lvl.stopMusic();
        }


        levelManager.setCurrentLevel(data.level);
        lvl = levelManager.getCurrentLevel();
        lvl.playBackgroundMusic();


        mobs = lvl.addEnemies();
        explodingEnemies = lvl.addExploding();
        ceilingMobs = lvl.addCeiling();
        tentacleMobs = lvl.addTentacle();
        ghostMobs = lvl.addGhost();
        bosses = lvl.addBoss();
        cagedNPC = lvl.addCage();

        assignIDs();


        filterEntitiesBySavedData(mobs, enemyDataList);
        filterEntitiesBySavedData(explodingEnemies, enemyDataList);
        filterEntitiesBySavedData(ceilingMobs, enemyDataList);
        filterEntitiesBySavedData(tentacleMobs, enemyDataList);
        filterEntitiesBySavedData(ghostMobs, enemyDataList);
        filterEntitiesBySavedData(bosses, enemyDataList);
        filterEntitiesBySavedData(cagedNPC, enemyDataList);

        updateEnemies(mobs, enemyDataList);
        updateExplodingEnemies(explodingEnemies, enemyDataList);
        updateCeilingMobs(ceilingMobs, enemyDataList);
        updateTentacleMobs(tentacleMobs, enemyDataList);
        updateGhostMobs(ghostMobs, enemyDataList);
        updateBosses(bosses, enemyDataList);
        updateCagedNPCs(cagedNPC, enemyDataList);


        pc.setEnemyLists(mobs, explodingEnemies, ceilingMobs, tentacleMobs, ghostMobs, bosses, cagedNPC);

        pc.setX(data.x);
        pc.setY(data.y);
        pc.setHealth(data.health);
        pc.setStamina(data.stamina);
        pc.setHealthCharges(data.healCharges);

        score.setScore(data.score);

        return true;

    }

    private void updateEnemies(ArrayList<Enemy> mobs, ArrayList<DatabaseManager.EnemyData> enemyDataList) {
        for (int i = 0; i < mobs.size(); i++) {
            Enemy e = mobs.get(i);
            for (DatabaseManager.EnemyData ed : enemyDataList) {
                if (ed.saveID == currentSaveID && ed.category.equals("enemy") &&
                        ed.id == e.getID()) {

                    e.setHealth(ed.health);
                    e.setPosition(ed.x, ed.y);
                    break;
                }
            }
        }
    }

    private void updateExplodingEnemies(ArrayList<ExplodingEnemy> explodingEnemies, ArrayList<DatabaseManager.EnemyData> enemyDataList) {
        for (ExplodingEnemy e : explodingEnemies) {
            for (DatabaseManager.EnemyData ed : enemyDataList) {
                if (ed.saveID == currentSaveID && ed.category.equals("enemy") &&
                        ed.id == e.getID()) {

                    e.setHealth(ed.health);
                    e.setPosition(ed.x, ed.y);
                    break;
                }
            }
        }
    }

    private void updateCeilingMobs(ArrayList<CeilingMob> ceilingMobs, ArrayList<DatabaseManager.EnemyData> enemyDataList) {
        for (CeilingMob e : ceilingMobs) {
            for (DatabaseManager.EnemyData ed : enemyDataList) {
                if (ed.saveID == currentSaveID && ed.category.equals("enemy") &&
                        ed.id == e.getID()) {

                    e.setHealth(ed.health);
                    e.setPosition(ed.x, ed.y);
                    break;
                }
            }
        }
    }

    private void updateTentacleMobs(ArrayList<TentacleMob> tentacleMobs, ArrayList<DatabaseManager.EnemyData> enemyDataList) {
        for (TentacleMob e : tentacleMobs) {
            for (DatabaseManager.EnemyData ed : enemyDataList) {
                if (ed.saveID == currentSaveID && ed.category.equals("enemy") &&
                        ed.id == e.getID()) {

                    e.setHealth(ed.health);
                    e.setPosition(ed.x, ed.y);
                    break;
                }
            }
        }
    }

    private void updateGhostMobs(ArrayList<GhostMob> ghostMobs, ArrayList<DatabaseManager.EnemyData> enemyDataList) {
        for (GhostMob e : ghostMobs) {
            for (DatabaseManager.EnemyData ed : enemyDataList) {
                if (ed.saveID == currentSaveID && ed.category.equals("enemy") &&
                        ed.id == e.getID()) {

                    e.setHealth(ed.health);
                    e.setPosition(ed.x, ed.y);
                    break;
                }
            }
        }
    }

    private void updateBosses(ArrayList<Horseman> bosses, ArrayList<DatabaseManager.EnemyData> enemyDataList) {
        for (Horseman e : bosses) {
            for (DatabaseManager.EnemyData ed : enemyDataList) {
                if (ed.saveID == currentSaveID && ed.category.equals("enemy") &&
                        ed.id == e.getID()) {

                    e.setHealth(ed.health);
                    e.setPosition(ed.x, ed.y);
                    break;
                }
            }
        }
    }

    private void updateCagedNPCs(ArrayList<CagedNPC> cagedNPCs, ArrayList<DatabaseManager.EnemyData> enemyDataList) {
        for (CagedNPC npc : cagedNPCs) {
            for (DatabaseManager.EnemyData ed : enemyDataList) {
                if (ed.saveID == currentSaveID && ed.category.equals("npc") &&
                        ed.id == npc.getID()) {

                    npc.setPosition(ed.x, ed.y);
                    npc.setHealth(ed.isFreed); // asigură-te că metoda există și parametrul e boolean
                    break;
                }
            }
        }
    }

    public Game() throws SQLException {
        wndWidth = 1920;
        wndHeight = 1080;
        setPreferredSize(new Dimension(wndWidth, wndHeight));
        this.setFocusable(true);
        requestFocus();

        cam = new Camera(0, 0, wndWidth, wndHeight);
        cam.setScale(3);

        projectiles = new ArrayList<>();
        dbManager = DatabaseManager.getInstance();
        score = new Score();

        pc = new Player();

        levelManager = new LevelManager();

        lvl = levelManager.getCurrentLevel();
        lvl.playBackgroundMusic();
        pc.setPosition(lvl.spawnX,lvl.spawnY);

        mobs = lvl.addEnemies();
        explodingEnemies = lvl.addExploding();
        ceilingMobs = lvl.addCeiling();
        tentacleMobs = lvl.addTentacle();
        ghostMobs = lvl.addGhost();
        bosses = lvl.addBoss();
        cagedNPC = lvl.addCage();

        assignIDs();

        pc.setEnemyLists(mobs, explodingEnemies, ceilingMobs, tentacleMobs, ghostMobs, bosses, cagedNPC);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();
                boolean isLocked = pc.blocking || pc.shooting || pc.attacking;

                if (!isLocked) {
                    if (key == KeyEvent.VK_A) {
                        pc.leftPressed = true;
                        pc.facingLeft = true;
                        pc.facingRight = false;
                        pc.isMoving = true;
                    }
                    if (key == KeyEvent.VK_D) {
                        pc.rightPressed = true;
                        pc.facingRight = true;
                        pc.facingLeft = false;
                        pc.isMoving = true;
                    }
                    if (key == KeyEvent.VK_S && pc.onGround) {
                        pc.isCrouching = true;
                        pc.leftPressed = false;
                        pc.rightPressed = false;
                        pc.isMoving = false;
                    }
                    if (key == KeyEvent.VK_W && !pc.isCrouching) {
                        pc.jump();
                    }
                    if (key == KeyEvent.VK_SHIFT && pc.isMoving) {
                        pc.dash();
                    }
                }


                if (key == KeyEvent.VK_J && !pc.blocking && !pc.shooting && !pc.isCrouching && pc.onGround) {
                    pc.attack();
                }
                if (key == KeyEvent.VK_K && !pc.blocking && !pc.attacking && !pc.isCrouching && pc.onGround) {
                    pc.shoot();
                }
                if (key == KeyEvent.VK_L && !pc.shooting && !pc.attacking && !pc.isCrouching && pc.onGround) {
                    pc.block();
                }
                if (key == KeyEvent.VK_H) {
                    pc.heal();
                }

                if (key == KeyEvent.VK_ESCAPE) {
                    Window parentWindow = SwingUtilities.getWindowAncestor(Game.this);
                    if (parentWindow instanceof GameWindow) {
                        try {
                            ((GameWindow) parentWindow).returnToMainMenuFromGame();
                        } catch (SQLException ex) {
                            throw new RuntimeException(ex);
                        }
                    }
                }


                if (key == KeyEvent.VK_M) {
                    pc.setX(467 * 32);
                    pc.setY(-500);
                }
                if (key == KeyEvent.VK_F5) {
                    try {
                        if (currentSaveID == -1) {
                            int newSaveId = dbManager.createNewSaveId();
                            if (newSaveId == -1) {
                                JOptionPane.showMessageDialog(null, "Nu s-a putut crea un nou save!", "Eroare", JOptionPane.ERROR_MESSAGE);
                                return;
                            }
                            currentSaveID = newSaveId;
                            Game.currentSaveID = newSaveId;  // dacă folosești variabila statică
                            dbManager.updateLastUsedSaveId(newSaveId);
                        }

                        int currentScore = score.getValue(); // scorul actual

                        dbManager.saveGame(new DatabaseManager.GameData(
                                currentSaveID,
                                levelManager.getCurrentLevelIndex(),
                                currentScore,
                                pc.getX(),
                                pc.getY(),
                                pc.getHealth(),
                                pc.getStamina(),
                                pc.getHealCharges()
                        ));

                        dbManager.saveEnemiesAndNPCs(currentSaveID, mobs, explodingEnemies, ceilingMobs, tentacleMobs, ghostMobs, bosses, cagedNPC);


                        dbManager.saveMetadata(currentSaveID, "Save " + currentSaveID, "Saved at " + LocalDateTime.now().toString());


                        try {
                            dbManager.updateLeaderboard(currentSaveID, currentScore);
                        } catch (SQLException e1) {
                            e1.printStackTrace();
                        }

                        System.out.println("Game saved!");
                    } catch (SQLException e1) {
                        e1.printStackTrace();
                        JOptionPane.showMessageDialog(null, "Eroare la salvarea jocului!", "Eroare", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int key = e.getKeyCode();
                boolean isLocked = pc.blocking || pc.shooting || pc.attacking;

                if (!isLocked) {
                    if (key == KeyEvent.VK_A) {
                        pc.leftPressed = false;
                        pc.isMoving = pc.rightPressed;
                    }
                    if (key == KeyEvent.VK_D) {
                        pc.rightPressed = false;
                        pc.isMoving = pc.leftPressed;
                    }
                    if (key == KeyEvent.VK_S) {
                        pc.isCrouching = false;
                        pc.playerBounds.height = pc.CHARACTER_HEIGHT;
                        pc.playerBounds.y -= (pc.CHARACTER_HEIGHT - pc.CROUCH_HEIGHT);
                    }
                }


                if (key == KeyEvent.VK_L) {
                    pc.blocking = false;
                }
            }
        });
    }
    public void stopGameLoop() {
        running = false;
        try {
            if (gameThread != null) {
                gameThread.join();
                gameThread = null;
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        lvl.stopMusic();
    }

    void startGameLoop()
    {
        createBufferStrategy(3);
        running = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        final double drawInterval = 1_000_000_000.0 / 60.0;
        double delta = 0;
        long lastTime = System.nanoTime();
        long now;

        while (running) {
            now = System.nanoTime();
            delta += (now - lastTime) / drawInterval;
            lastTime = now;

            while (delta >= 1) {
                update();
                delta--;
            }

            render();
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void update() {
        if (loadGameRequested) {
            loadFromSaveId(currentSaveID);
            loadGameRequested = false;
            return;
        }

        lvl.update();
        pc.update(lvl);

        ArrayList<Enemy> mobsToRemove = new ArrayList<>();
        ArrayList<ExplodingEnemy> explodingToRemove = new ArrayList<>();
        ArrayList<CeilingMob> ceilingToRemove = new ArrayList<>();
        ArrayList<TentacleMob> tentacleToRemove = new ArrayList<>();
        ArrayList<GhostMob> ghostToRemove = new ArrayList<>();
        ArrayList<Horseman> bossToRemove = new ArrayList<>();
        ArrayList<Projectiles> projectilesToRemove = new ArrayList<>();


        for (Projectiles p : projectiles) {
            p.update();


            for (Enemy m : mobs) {
                if (p.getBounds().intersects(new Rectangle(m.x, m.y, m.width, m.height))) {
                    m.takeDamage(75);
                    if (m.isDead()) {
                        mobsToRemove.add(m);
                        score.increase();
                    }
                    projectilesToRemove.add(p);
                    break;
                }
            }


            for (ExplodingEnemy e : explodingEnemies) {
                if (p.getBounds().intersects(new Rectangle(e.x, e.y, e.width, e.height))) {
                    e.takeDamage(75);
                    if (e.isDead()) {
                        explodingToRemove.add(e);
                        score.increase();
                    }
                    projectilesToRemove.add(p);
                    break;
                }
            }


            for (CeilingMob c : ceilingMobs) {
                if (p.getBounds().intersects(new Rectangle(c.x, c.y, c.width, c.height))) {
                    c.takeDamage(75);
                    if (c.isDead()) {
                        ceilingToRemove.add(c);
                        score.increase();
                    }
                    projectilesToRemove.add(p);
                    break;
                }
            }


            for (TentacleMob t : tentacleMobs) {
                if (p.getBounds().intersects(new Rectangle(t.x, t.y, t.width, t.height))) {
                    t.takeDamage(75);
                    if (t.isDead()) {
                        tentacleToRemove.add(t);
                        score.increase();
                    }
                    projectilesToRemove.add(p);
                    break;
                }
            }

            for (GhostMob g : ghostMobs) {
                if (p.getBounds().intersects(new Rectangle(g.x, g.y, g.width, g.height))) {
                    g.takeDamage(75);
                    if (g.isDead()) {
                        ghostToRemove.add(g);
                        score.increase();
                    }
                    projectilesToRemove.add(p);
                    break;
                }
            }

            for (Horseman boss : bosses) {
                if (p.getBounds().intersects(new Rectangle(boss.x, boss.y, boss.width, boss.height))) {
                    boss.takeDamage(75);
                    if (boss.isDead()) {
                        bossToRemove.add(boss);
                        score.increase();
                    }
                    projectilesToRemove.add(p);
                    break;
                }
            }


            if (p.isOffScreen()) projectilesToRemove.add(p);
        }

        mobs.removeAll(mobsToRemove);
        explodingEnemies.removeAll(explodingToRemove);
        ceilingMobs.removeAll(ceilingToRemove);
        tentacleMobs.removeAll(tentacleToRemove);
        ghostMobs.removeAll(ghostToRemove);
        bosses.removeAll(bossToRemove);
        projectiles.removeAll(projectilesToRemove);


        if (pc.getHealth() <= 0) {
            if (!playerJustDied) {
                playerJustDied = true;
                deathCounter = 0;


            } else {
                deathCounter++;

                if (deathCounter >= DEATH_WAIT_FRAMES) {
                    playerJustDied = false;
                    deathCounter = 0;

                    lvl.stopMusic();
                    lvl = levelManager.getCurrentLevel();
                    lvl.playBackgroundMusic();
                    projectiles = new ArrayList<>();
                    score.setScore(startScore);
                    mobs = lvl.addEnemies();
                    explodingEnemies = lvl.addExploding();
                    ceilingMobs = lvl.addCeiling();
                    tentacleMobs = lvl.addTentacle();
                    ghostMobs = lvl.addGhost();
                    bosses = lvl.addBoss();
                    cagedNPC = lvl.addCage();

                    assignIDs();
                    pc.resetNewLevel(lvl, mobs, explodingEnemies, ceilingMobs, tentacleMobs, ghostMobs, bosses, cagedNPC);
                    pc.rightPressed = false;
                    pc.setPosition(lvl.spawnX, lvl.spawnY);
                }
            }

            return;
        }



        if (levelManager.getCurrentLevel().levelComplete()) {
            if (levelManager.hasNextLevel()) {
                lvl.stopMusic();
                levelManager.nextLevel();
                lvl = levelManager.getCurrentLevel();
                lvl.playBackgroundMusic();
                projectiles = new ArrayList<>();
                startScore = score.getValue();
                mobs = lvl.addEnemies();
                explodingEnemies = lvl.addExploding();
                ceilingMobs = lvl.addCeiling();
                tentacleMobs = lvl.addTentacle();
                ghostMobs = lvl.addGhost();
                bosses = lvl.addBoss();
                cagedNPC = lvl.addCage();

                assignIDs();

                pc.resetNewLevel(lvl, mobs, explodingEnemies, ceilingMobs, tentacleMobs, ghostMobs, bosses, cagedNPC);
                pc.rightPressed = false;
                pc.setPosition(lvl.spawnX,lvl.spawnY);
            } else {
                System.out.println("Game complete!");
            }
        }


        double halfWidth = getWidth() / (2*cam.scale);
        double halfHeight = getHeight() / (2*cam.scale);

        cam.setPosition(pc.playerBounds.x + pc.playerBounds.width/2.0 - halfWidth, pc.playerBounds.y + pc.playerBounds.height / 2.0 - halfHeight);
    }

    private void render(){
        BufferStrategy bs = getBufferStrategy();
        if(bs == null)
        {
            createBufferStrategy(3);
            return;
        }

        Graphics2D g2 = (Graphics2D) bs.getDrawGraphics();
        g2.setColor(Color.BLACK);
        g2.fillRect(0,0,getWidth(),getHeight());

        lvl.drawBackground(g2,cam);

        AffineTransform oldTransform = g2.getTransform();

        cam.apply(g2);
        lvl.draw(g2);
        pc.draw(g2);
        lvl.drawForegroundDetail(g2);
        for (Enemy enemy : mobs) enemy.draw(g2);
        for (ExplodingEnemy e : explodingEnemies) e.draw(g2);
        for (CeilingMob f : ceilingMobs) f.draw(g2);
        for (TentacleMob t : tentacleMobs) t.draw(g2);
        for (GhostMob g: ghostMobs) g.draw(g2);
        for (Horseman a: bosses) a.draw(g2);
        for (CagedNPC b: cagedNPC) b.draw(g2);
        for (Projectiles projectile : projectiles)
            projectile.draw(g2);


        if (lvl instanceof Level2) {
            Level2 level2 = (Level2) lvl;

            boolean bossAlive = false;
            for (Horseman boss : level2.getBosses()) {
                if (!boss.isDead()) {
                    bossAlive = true;
                    break;
                }
            }

            if (bossAlive) {
                level2.drawFogOfWar(g2, (int) cam.getX(), (int) cam.getY(), getWidth(), getHeight());
            }
        }

        if (lvl instanceof Level4) {
            Level4 level4 = (Level4) lvl;

            boolean bossAlive = false;
            for (Horseman boss : level4.getBosses()) {
                if (!boss.isDead()) {
                    bossAlive = true;
                    break;
                }
            }

            if (bossAlive) {
                level4.drawFogOfWar(g2, (int) cam.getX(), (int) cam.getY(), getWidth(), getHeight());
            }
        }


        g2.setTransform(oldTransform);
        score.draw(g2, getWidth());
        if(pc.getHealth()<=0)
        {
            pc.drawDeathScreen(g2);
        }
        if(pc.getHealth()>0)
        pc.drawUI(g2);


        g2.dispose();
        bs.show();
        Toolkit.getDefaultToolkit().sync();
    }



}