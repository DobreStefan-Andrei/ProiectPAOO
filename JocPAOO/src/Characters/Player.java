package Characters;
import Characters.CeilingMob;
import Graphics.TileBlock;
import Graphics.ImageLoader;
import LevelEditing.Level;
import Main.Game;
import Graphics.Assets;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import Characters.TentacleMob;

import static Graphics.Assets.*;


public class Player extends JPanel {
    public int x = 100;
    public int y = 100;
    private final int SPEED = 5;
    private final int JUMP_STRENGTH = -15;

    public double velocityX = 0;
    public double velocityY = 0;
    private final double GRAVITY = 1.2;
    public boolean onGround = false;

    public boolean leftPressed = false;
    public boolean rightPressed = false;
    public boolean facingLeft = false;
    public boolean facingRight = true;

    public boolean isCrouching = false;
    public final int CHARACTER_WIDTH = 64;
    public final int CHARACTER_HEIGHT = 64;
    public final int CROUCH_HEIGHT = 32;

    // dash
    public BufferedImage dash;
    public boolean dashing = false;
    private final int dashSpeed = 15;
    private int dashTime = 0;
    private final int DASH_DURATION = 10;

    // atac
    public BufferedImage[] attackFrames;
    public boolean attacking = false;
    private int attackTime = 0;
    private final int ATTACK_DURATION = 20;
    protected int attackFrameCounter = 0;
    protected int currentAttackFrame = 0;
    protected int attackFrameDuration = 3;
    protected int attackAnimationLength = 7;

    // block
    public BufferedImage[] shieldFrames;
    public boolean blocking = false;
    private int blockCooldown = 0;
    protected int shieldFrameCounter = 0;
    protected int currentShieldFrame = 0;
    protected int shieldFrameDuration = 1;
    protected int shieldAnimationLength = 54;

    // Movement frames
    public BufferedImage[] movingFrames;
    public BufferedImage[] jumpingFrames;
    public int currentFrame = 0;
    public int frameCounter = 0;
    public final int frameSwitchRate = 8;
    public boolean isMoving = false;
    public int currentJmpFrame = 0;
    public int jmpFrameCounter = 0;
    public final int jmpFrameSwitchRate = 6;

    private int health = 100;
    private int stamina = 100;
    private final int MAX_HEALTH = 100;
    private final int MAX_STAMINA = 100;
    private final int STAMINA_COST_DASH = 20;
    private final int STAMINA_REGEN = 1;
    private int staminaRegenCounter = 0;
    private final int STAMINA_REGEN_DELAY = 5;
    private final int MAX_HEAL_CHARGES = 5;
    private int healCharges = MAX_HEAL_CHARGES;

    public BufferedImage shoot;
    private boolean canShoot = true;
    private long lastShotTime = 0;
    private final long shootCooldown = 1000;
    public int shootDuration = 0;
    public final int SHOOT_DURATION = 30;
    public boolean shooting = false;


    BufferedImage idle;
    BufferedImage crouch;
    BufferedImage healthBarFrame = Assets.getInstance().healthBarFrame;
    BufferedImage playerIcon = Assets.getInstance().playerIcon;
    BufferedImage potion = Assets.getInstance().potion;
    public Rectangle playerBounds;

    public ArrayList<Enemy> enemies;
    public ArrayList<ExplodingEnemy> explodingEnemies;
    public ArrayList<CeilingMob> ceilingMobs;
    public ArrayList<TentacleMob> tentacleMobs;
    public ArrayList<GhostMob> ghostMobs;
    public ArrayList<Horseman> bosses;
    public ArrayList<CagedNPC> cagedNPC;

    private ArrayList<Projectiles> projectiles = new ArrayList<>();

    public Player() {
        Assets.getInstance().loadPlayerSprites();
        shieldFrames = Assets.getInstance().loadShieldSprites("player");
        idle = Assets.getInstance().playerIdle;
        crouch = Assets.getInstance().playerCrouch;
        shoot = Assets.getInstance().playerShoot;
        dash = Assets.getInstance().playerDash;
        movingFrames = Assets.getInstance().playerMovement;
        jumpingFrames = Assets.getInstance().playerJump;
        attackFrames = Assets.getInstance().playerAttack;

        this.enemies = new ArrayList<>();
        this.explodingEnemies = new ArrayList<>();
        this.ceilingMobs = new ArrayList<>();
        this.tentacleMobs = new ArrayList<>();
        this.ghostMobs = new ArrayList<>();
        this.bosses = new ArrayList<>();
        this.cagedNPC = new ArrayList<>();

        playerBounds = new Rectangle(x, y, CHARACTER_WIDTH, CHARACTER_HEIGHT);
    }

    public Player(ArrayList<Enemy> enemies, ArrayList<ExplodingEnemy> explodingEnemies, ArrayList<CeilingMob> ceilingMobs, ArrayList<TentacleMob> tentacleMobs, ArrayList<GhostMob> ghostMobs, ArrayList<Horseman> bosses,ArrayList<CagedNPC> cagedNPC) {
        this();
        this.enemies = enemies;
        this.explodingEnemies = explodingEnemies;
        this.ceilingMobs = ceilingMobs;
        this.tentacleMobs = tentacleMobs;
        this.ghostMobs= ghostMobs;
        this.bosses= bosses;
        this.cagedNPC= cagedNPC;
    }

    public void setEnemyLists(
            ArrayList<Enemy> enemies,
            ArrayList<ExplodingEnemy> explodingEnemies,
            ArrayList<CeilingMob> ceilingMobs,
            ArrayList<TentacleMob> tentacleMobs,
            ArrayList<GhostMob> ghostMobs,
            ArrayList<Horseman> bosses,
            ArrayList<CagedNPC> cagedNPC) {
        this.enemies = enemies;
        this.explodingEnemies = explodingEnemies;
        this.ceilingMobs = ceilingMobs;
        this.tentacleMobs = tentacleMobs;
        this.ghostMobs = ghostMobs;
        this.bosses = bosses;
        this.cagedNPC = cagedNPC;
    }


    public void update(Level level) {
        velocityX = 0;
        playerBounds.height = 64;

        if(health < 0)
            health = 0;

        boolean isAnimationLocked = blocking || shooting || attacking;

        if (isAnimationLocked) {
            velocityX = 0;
            isMoving = false;
            leftPressed = false;
            rightPressed = false;
        }



        if (dashing) {
            if (leftPressed && !isCrouching && !blocking) velocityX -= dashSpeed;
            if (rightPressed && !isCrouching && !blocking) velocityX += dashSpeed;
            dashTime--;
            if (dashTime <= 0) {
                dashing = false;
            }
        } else {
            if (leftPressed && !isCrouching) velocityX -= SPEED;
            if (rightPressed && !isCrouching) velocityX += SPEED;
        }

        if(blocking)
        {
            shieldFrameCounter++;
            if(shieldFrameCounter >= shieldFrameDuration){
                shieldFrameCounter = 0;
                currentShieldFrame = (currentShieldFrame + 1) % shieldAnimationLength;
            }
        }else{
            shieldFrameCounter = 0;
            currentShieldFrame = 0;
        }

        if(isCrouching && onGround) {
            playerBounds.height = CROUCH_HEIGHT;
            y = playerBounds.y + 32;
        }


        if (shooting) {
            shootDuration--;
            if (shootDuration <= 0) {
                shooting = false;
            }

            velocityX = 0;
            isMoving = false;
            leftPressed = false;
            rightPressed = false;
        }


        if (attacking) {
            attackTime--;

            attackFrameCounter ++;
            if(attackFrameCounter >= attackFrameDuration){
                attackFrameCounter = 0;
                currentAttackFrame++;
                if (currentAttackFrame >= attackAnimationLength) {
                    currentAttackFrame = 0;
                }
            }

            if (attackTime <= 0) {
                attacking = false;
            }
        }else{
            attackFrameCounter = 0;
            currentAttackFrame = 0;
        }

        x += (int) velocityX;
        playerBounds.x = x;
        for (TileBlock ground : level.ground_pieces) {
            if (playerBounds.intersects(ground.rect)) {
                if (velocityX > 0) {
                    x = ground.rect.x - playerBounds.width;
                } else if (velocityX < 0) {
                    x = ground.rect.x + ground.rect.width;
                }
                playerBounds.x = x;
                velocityX = 0;
            }
        }

        velocityY += GRAVITY;
        y += (int) velocityY;
        playerBounds.y = y;
        onGround = false;
        for (TileBlock platform : level.platforms) {
            if (playerBounds.intersects(platform.rect)) {
                if (!isCrouching) {
                    if (velocityY > 0 && y + playerBounds.height - velocityY <= platform.rect.y) {
                        y = platform.rect.y - playerBounds.height;
                        velocityY = 0;
                        onGround = true;
                    }
                }
            }
        }
        for (TileBlock ground : level.ground_pieces) {
            if (playerBounds.intersects(ground.rect)) {
                if (velocityY > 0) {
                    y = ground.rect.y - playerBounds.height;
                    onGround = true;
                } else if (velocityY < 0) {
                    y = ground.rect.y + ground.rect.height;
                }
                playerBounds.y = y;
                velocityY = 0;
            }
        }

        //Actualizare inamici
        ArrayList<Enemy> enemiesToRemove = new ArrayList<>();
        for (Enemy e : enemies) {
            e.update(this,level.platforms,level.ground_pieces);

            if(e.isAttacking()  && e.isDealingDamage && e.getAttackBounds().intersects(playerBounds)) {
                if(!blocking){
                    health -= 1;
                }
            }

            if (attacking) {
                Rectangle swordBounds = getSwordBounds(); // Obține dreptunghiul sabiei
                if (swordBounds.intersects(e.getBounds())) {
                    e.takeDamage(2);
                    if(e.isDead()){
                        enemiesToRemove.add(e); // Elimină inamicul
                        Game.score.increase();
                    }
                }
            }
        }
        enemies.removeAll(enemiesToRemove);

        ArrayList<ExplodingEnemy> explodingToRemove = new ArrayList<>();
        for (ExplodingEnemy f : explodingEnemies) {
            f.update(this, level.platforms, level.ground_pieces);

            if (attacking) {
                Rectangle swordBounds = getSwordBounds();
                if (swordBounds.intersects(f.getBounds())) {
                    f.takeDamage(2);
                    if (f.isDead()) {
                        explodingToRemove.add(f);
                        Game.score.increase();
                    }
                }
            }
        }
        explodingEnemies.removeAll(explodingToRemove);


        ArrayList<CeilingMob> ceilingToRemove = new ArrayList<>();
        for (CeilingMob c : ceilingMobs) {
            c.update(this,level.platforms,level.ground_pieces);


            if (attacking) {

                Rectangle swordBounds = getSwordBounds();
                if (swordBounds.intersects(c.getBounds())) {
                    c.takeDamage(2);
                    if (c.isDead()) {
                        ceilingToRemove.add(c);
                        Game.score.increase();
                    }
                }
            }
        }
        ceilingMobs.removeAll(ceilingToRemove);


        ArrayList<TentacleMob> tentacleToRemove = new ArrayList<>();
        for (TentacleMob t : tentacleMobs) {
            t.update(this, level.platforms, level.ground_pieces);



            if (attacking) {
                Rectangle swordBounds = getSwordBounds();
                if (swordBounds.intersects(t.getBounds())) {
                    t.takeDamage(2);
                    if (t.isDead()) {
                        tentacleToRemove.add(t);
                        Game.score.increase();
                    }
                }
            }
        }
        tentacleMobs.removeAll(tentacleToRemove);

        ArrayList<GhostMob> ghostToRemove = new ArrayList<>();
        for (GhostMob g : ghostMobs) {
            g.update(this, level.platforms, level.ground_pieces);

            if (attacking) {
                Rectangle swordBounds = getSwordBounds();
                if (swordBounds.intersects(g.getBounds())) {
                    g.takeDamage(2);
                    if (g.isDead()) {
                        ghostToRemove.add(g);
                        Game.score.increase();
                    }
                }
            }
        }
        ghostMobs.removeAll(ghostToRemove);

        ArrayList<Horseman> bossToRemove = new ArrayList<>();
        for (Horseman boss : bosses) {
            boss.update(this, level.platforms, level.ground_pieces);

            if (attacking) {
                Rectangle swordBounds = getSwordBounds();
                if (swordBounds.intersects(boss.getBounds())) {
                    boss.takeDamage(2);
                    if (boss.isDead()) {
                        bossToRemove.add(boss);
                        Game.score.increase(200);
                    }
                }
            }
        }
        bosses.removeAll(bossToRemove);
        for (CagedNPC npc : cagedNPC) {
            if(attacking)
                if (!npc.isFreed() && getSwordBounds().intersects(npc.getBounds())) {
                    npc.free();
                    Game.score.increase(200);
                }
        }


        // Regenerare stamina
        if (!dashing && stamina < MAX_STAMINA) {
            staminaRegenCounter++;
            if (staminaRegenCounter >= STAMINA_REGEN_DELAY) {
                stamina += STAMINA_REGEN;
                if (stamina > MAX_STAMINA) stamina = MAX_STAMINA;
                staminaRegenCounter = 0;
            }
        }


        // Update animatie movement
        if (isMoving) {
            frameCounter++;
            if (frameCounter >= frameSwitchRate) {
                frameCounter = 0;
                currentFrame = (currentFrame + 1) % movingFrames.length;
            }
        } else {
            currentFrame = 0;
            frameCounter = 0;
        }

        if(!onGround){
            jmpFrameCounter++;
            if(currentJmpFrame != 4) {
                if (jmpFrameCounter >= jmpFrameSwitchRate) {
                    jmpFrameCounter = 0;
                    currentJmpFrame = (currentJmpFrame + 1) % jumpingFrames.length;
                }
            }
        } else {
            currentJmpFrame = 0;
        }
    }

    public void syncBounds() {
        playerBounds.setLocation(x, y);
    }

    public Point getCenter() {
        return new Point(x + playerBounds.width / 2, y + playerBounds.height / 2);
    }

    public Point getWorldCenter() {
        return new Point(playerBounds.x + CHARACTER_WIDTH / 2, playerBounds.y + CHARACTER_HEIGHT / 2);
    }

    private Rectangle getSwordBounds() {
        int swordX, swordY, swordWidth = 32, swordHeight = 5;


        if (facingRight) {
            swordX = x + CHARACTER_WIDTH;
        } else {
            swordX = x - swordWidth;
        }

        swordY = y + (CHARACTER_HEIGHT - (isCrouching ? 16 : 32));

        return new Rectangle(swordX, swordY, swordWidth, swordHeight);
    }

    public void jump() {
        if (onGround) {
            velocityY = JUMP_STRENGTH;
            onGround = false;
        }
    }

    public void dash() {
        if (!dashing && stamina >= STAMINA_COST_DASH) {
            dashing = true;
            dashTime = DASH_DURATION;
            stamina -= STAMINA_COST_DASH;
        }
    }

    public void heal() {
        if (healCharges > 0 && health < MAX_HEALTH) {
            health = Math.min(health + 100, MAX_HEALTH); // Vindecă cu 50 HP, nu mai mult decât MAX
            healCharges--;
        }
    }

    public void attack() {
        if (!attacking) {
            attacking = true;
            attackTime = ATTACK_DURATION;
            currentAttackFrame = 0;
        }
    }


    public void block() {
        if (!blocking && blockCooldown <= 0) { // Verifică dacă nu este deja în block sau în cooldown
            blocking = true;
        }
    }


    public void shoot() {
        long currentTime = System.currentTimeMillis();

        if (canShoot && currentTime - lastShotTime >= shootCooldown && !blocking && !attacking && !shooting) {
            int projectileX = facingRight ? x + CHARACTER_WIDTH : x - 5;
            int projectileY = y + 22;
            int direction = facingRight ? 1 : -1;
            Game.projectiles.add(new Projectiles(projectileX, projectileY, direction));
            shooting = true;
            shootDuration = SHOOT_DURATION;
            lastShotTime = currentTime;
        }
    }


    public void resetNewLevel(Level lvl,
                              ArrayList<Enemy> enemies,
                              ArrayList<ExplodingEnemy> explodingEnemies,
                              ArrayList<CeilingMob> ceilingMobs,
                              ArrayList<TentacleMob> tentacleMobs,
                              ArrayList<GhostMob> ghostMobs,
                              ArrayList<Horseman> bosses,
                              ArrayList<CagedNPC> cagedNPC) {
        this.x = lvl.spawnX;
        this.y = lvl.spawnY;
        this.velocityX = 0;
        this.velocityY = 0;
        this.onGround = false;

        this.health = 100;
        this.stamina = 100;
        this.staminaRegenCounter = 0;
        this.healCharges = MAX_HEAL_CHARGES;


        this.leftPressed = false;
        this.rightPressed = true;
        this.isCrouching = false;
        this.isMoving = false;
        this.facingLeft = false;
        this.facingRight = true;

        this.dashing = false;
        this.dashTime = 0;

        this.attacking = false;
        this.attackTime = 0;

        this.blocking = false;
        this.blockCooldown = 0;

        this.currentFrame = 0;
        this.frameCounter = 0;

        this.playerBounds = new Rectangle(this.x, this.y, this.CHARACTER_WIDTH, this.CHARACTER_HEIGHT);


        this.enemies = enemies;
        this.explodingEnemies = explodingEnemies;
        this.ceilingMobs = ceilingMobs;
        this.tentacleMobs = tentacleMobs;
        this.ghostMobs = ghostMobs;
        this.bosses = bosses;
        this.cagedNPC = cagedNPC;
    }



    public void draw(Graphics g) {
        int height = isCrouching ? CROUCH_HEIGHT : CHARACTER_HEIGHT;


         //for testing
        //g.setColor(Color.GRAY);
        //g.fillRect(playerBounds.x,playerBounds.y,playerBounds.width,playerBounds.height);



        BufferedImage toDraw = idle;
        BufferedImage shield = shieldFrames[currentShieldFrame];
        int drawX = playerBounds.x;
        int drawY = playerBounds.y;
        int drawWidth = playerBounds.width;
        int drawHeight = playerBounds.height;


        if (blocking) { g.drawImage(shield,playerBounds.x,playerBounds.y,playerBounds.width,playerBounds.height,null); }
        if (shooting) {
            toDraw = shoot;
            if(!facingRight) {
                drawX = playerBounds.x + playerBounds.width;
                drawWidth = -playerBounds.width;
            }
        }
        else if (attacking) {
            toDraw = attackFrames[currentAttackFrame];
            drawHeight = playerBounds.height + 32;
            drawY = playerBounds.y - 32;
            if(!facingRight) {
                drawWidth = -playerBounds.width - 64;
                drawX = playerBounds.x + playerBounds.width + 37;
            } else {
                drawWidth = playerBounds.width + 64;
                drawX = playerBounds.x - 37;
            }
        }
        else if (isCrouching) {
            toDraw = crouch;
            drawHeight += 32;
            drawY -= 32;
            if(!facingRight){
                drawX = playerBounds.x + playerBounds.width;
                drawWidth = -playerBounds.width;
            }
        }
        else if (dashing) {
            toDraw = dash;
            if(!facingRight) {
                drawX = playerBounds.x + playerBounds.width + 32;
                drawWidth = -playerBounds.width - 32;
            } else {
                drawX = playerBounds.x - 32;
                drawWidth = playerBounds.width + 32;
            }
        }
        else if (!onGround) {
            toDraw = jumpingFrames[currentJmpFrame];
            if(!facingRight) {
                drawWidth = -playerBounds.width - 32;
                drawX = playerBounds.x + playerBounds.width + 37;
            } else {
                drawWidth = playerBounds.width + 32;
                drawX = playerBounds.x - 37;
            }
        }
        else if (isMoving) {
            toDraw = movingFrames[currentFrame];
            if(!facingRight){
                drawX = playerBounds.x + playerBounds.width;
                drawWidth = -playerBounds.width;
            }
        } else {
            if(!facingRight){
                drawX = playerBounds.x + playerBounds.width;
                drawWidth = -playerBounds.width;
            }
        }

        g.drawImage(toDraw, drawX, drawY, drawWidth, drawHeight, null);

        for (Projectiles projectile : projectiles) {
            projectile.draw(g);
        }
    }

    public void drawUI(Graphics g) {
        int barX = 150;
        int barY = 20;
        int barWidth = 200;
        int barHeight = 30;

        int healY = barY + barHeight + 5;
        g.setColor(Color.WHITE);

        g.drawImage(potion, 400, -5 , 100, 100, null);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString(healCharges + "x", 400, 50);



        g.setColor(Color.RED);
        int currentHealthWidth = (int)((double)health / MAX_HEALTH * (barWidth - 34));
        g.fillRect(barX + 17, barY + 7, currentHealthWidth, barHeight - 14);
        g.drawImage(healthBarFrame, barX, barY, barWidth, barHeight, null);



        int staminaY = barY + barHeight + 5;
        g.setColor(Color.GREEN);
        int currentStaminaWidth = (int)((double)stamina / MAX_STAMINA * (barWidth - 34));
        g.fillRect(barX + 17, staminaY + 7, currentStaminaWidth, barHeight - 14);
        g.drawImage(healthBarFrame, barX, staminaY, barWidth, barHeight, null);
        g.drawImage(playerIcon, 15, 5, 120, 120, null);

    }

    public int getX() { return x; }
    public int getY() { return y; }


    public void damage(int amount) {
        if (!blocking) {
            health -= amount;
            if (health < 0) health = 0;
        }
    }
    public void reduceStamina(double amount) {
        stamina -= amount;
        if (stamina < 0) {
            stamina = 0;
        }
    }

    public void setX(int x) {
        this.x = x;
        this.playerBounds.x = x;
    }

    public void setY(int y) {
        this.y = y;
        this.playerBounds.y = y;
    }

    public void setPosition(int x, int y) {
        setX(x);
        setY(y);
    }

    public void resetInputState() {
        leftPressed = false;
        rightPressed = false;
        isMoving = false;
        isCrouching = false;
    }

    public int getHealth() {
        return health;
    }

    public int getStamina() {
        return stamina;
    }

    public void setStamina(int stamina) {
        this.stamina = stamina;
    }

    public int getHealCharges() {
        return healCharges;
    }

    public void setHealthCharges(int healCharges) {
        this.healCharges = healCharges;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public void setVelocityX(int a){this.velocityX = a;}

    public void setVelocityY(int a){this.velocityY= a;}

    public void drawDeathScreen(Graphics g) {

        int screenWidth = 1920;
        int screenHeight = 1080;


        g.setColor(Color.BLACK);
        g.fillRect(0, 0, screenWidth, screenHeight);


        String text = "YOU DIED";
        Font darkSoulsFont = new Font("Serif", Font.BOLD, 125);
        g.setFont(darkSoulsFont);
        FontMetrics metrics = g.getFontMetrics(darkSoulsFont);
        int textWidth = metrics.stringWidth(text);
        int x = 470;
        int y = 480;
        g.setColor(new Color(170, 0, 0));
        g.drawString(text, x, y);
    }






}


