package Characters;

import Graphics.TileBlock;
import Graphics.Assets;
import Graphics.MonsterSprites;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;

public class Death extends Horseman {

    // WAR
    private Rectangle warHazard = null;
    private int warTimer = 0;
    private BufferedImage[] hazard_sprite;
    private int hazardFrameCounter = 0;
    private int hazardCurrentFrame = 0;
    private int hazardFrameDuration = 1;

    // PESTILENCE
    private ArrayList<Rectangle> arrows = new ArrayList<>();
    private BufferedImage arrowSprite;
    private int arrowCooldown = 0;
    private final int arrowInterval = 800;

    // FAMINE
    private Rectangle aura = new Rectangle();
    private int auraRadius = 75;
    private boolean auraActive = false;
    private int auraCooldown = 0;
    private int auraTimer = 0;
    private final int auraTotalDuration = 80;
    private final int auraCooldownMax = 1600;
    private BufferedImage[] auraFrames;
    private int auraFrameCounter = 0;
    private int auraFrameDuration = 1;
    private int currentAuraFrame = 0;

    private ArrayList<Rectangle> spikes = new ArrayList<>();
    private BufferedImage spikeSprite;
    private int spikeCooldown = 0;
    private final int spikeInterval = 300;

    public Death(int x, int y, int patrolMin, int patrolMax) {
        this.x = x;
        this.y = y;
        this.enemyBounds = new Rectangle(x, y, width, height);
        this.patrolMin = patrolMin;
        this.patrolMax = patrolMax;
        MonsterSprites sheet = Assets.getInstance().loadBossSprites("death");
        auraFrames = Assets.getInstance().deathVortexAttack;
        spikeSprite = Assets.getInstance().deathSpikeAttack;
        hazard_sprite = Assets.getInstance().deathFireAttack;
        arrowSprite = Assets.getInstance().deathArrowAttack;
        this.idle = sheet.idle;
        this.movingFrames = sheet.movement;
    }

    public void update(Player player, ArrayList<TileBlock> platforms, ArrayList<TileBlock> ground) {
        if (dead) return;

        stateTimer++;
        warTimer++;

        if (contactDamageCooldown > 0) contactDamageCooldown--;

        // schimba intre moduri
        if (isDefending && stateTimer >= defendDuration) {
            isDefending = false;
            isAttacking = true;
            attackFrameCounter = 0;
            currentAttackFrame = 0;
            stateTimer = 0;
            velocityX = 0;
        } else if (!isDefending && stateTimer >= attackDuration) {
            isDefending = true;
            isAttacking = false;
            shieldFrameCounter = 0;
            currentShieldFrame = 0;
            stateTimer = 0;
        }

        if(isAttacking){
            attackFrameCounter ++;
            if(attackFrameCounter >= attackFrameDuration){
                attackFrameCounter = 0;
                currentAttackFrame++;
                if (currentAttackFrame >= attackAnimationLength) {
                    isAttacking = false;
                    currentAttackFrame = 0;
                }
            }
            if(enemyBounds.intersects(player.playerBounds)) {
                player.damage(1);
            }
        }

        if(isDefending){
            shieldFrameCounter++;
            if(shieldFrameCounter >= shieldFrameDuration){
                shieldFrameCounter = 0;
                currentShieldFrame = (currentShieldFrame + 1) % shieldAnimationLength;
            }
        }

        // war logic
        if (warTimer >= (isDefending ? defendDuration : attackDuration)) {
            warTimer = 0;

            if (!isDefending && warHazard == null) {
                warHazard = new Rectangle(x + 35, y + height - 5, 80, 30);
            }
        }

        // pestilence logic
        if (arrowCooldown <= 0) {
            spawnArrowWave();
            arrowCooldown = arrowInterval;
        } else {
            arrowCooldown--;
        }

        for (int i = arrows.size() - 1; i >= 0; i--) {
            Rectangle arrow = arrows.get(i);
            arrow.y += 1;
            if (arrow.intersects(player.playerBounds)) {
                player.damage(5);
                arrows.remove(i);
            } else if (arrow.y > 1200) {
                arrows.remove(i);
            }
        }

        // famine aura
        if (!auraActive && auraCooldown <= 0) {
            auraActive = true;
            auraTimer = auraTotalDuration;
            auraCooldown = auraCooldownMax;
        }

        if (auraActive) {
            aura.setBounds(x - auraRadius, y - auraRadius, width + auraRadius * 2, height + auraRadius * 2);

            auraFrameCounter ++;
            if(auraFrameCounter >= auraFrameDuration){
                auraFrameCounter = 0;
                currentAuraFrame = (currentAuraFrame + 1) % auraFrames.length;
            }

            if (aura.intersects(player.playerBounds)) {
                player.reduceStamina(0.25);
            }
            auraTimer--;
            if (auraTimer <= 0) auraActive = false;
        } else {
            if (auraCooldown > 0) auraCooldown--;
        }

        // famine spikes
        if (aggro) {
            if (spikeCooldown <= 0) {
                spawnSpikeUnderPlayer(player);
                spikeCooldown = spikeInterval;
            } else {
                spikeCooldown--;
            }
        }

        for (int i = spikes.size() - 1; i >= 0; i--) {
            Rectangle spike = spikes.get(i);
            spike.y -= 1;
            spike.height += 1;

            if (spike.intersects(player.playerBounds)) {
                player.damage(8);
                spikes.remove(i);
            } else if (spike.height > 100) {
                spikes.remove(i);
            }
        }



        updateMovementAndCollision(player, platforms, ground);

        // war hazard damage
        if (warHazard != null) {
            hazardFrameCounter++;
            if (hazardFrameCounter >= hazardFrameDuration) {
                hazardFrameCounter = 0;
                hazardCurrentFrame = (hazardCurrentFrame + 1) % hazard_sprite.length;
            }
            if (warHazard.intersects(player.playerBounds)) {
                player.damage(20);
                hazardFrameCounter = 0;
                hazardCurrentFrame = 0;
                warHazard = null; // dispare după contact
            }

        }

    }

    private void spawnArrowWave() {
        arrows.clear();
        int startX = x - 250;
        int spacing = 110;
        int num = 12;
        for (int i = 0; i < num; i++) {
            arrows.add(new Rectangle(startX + i * spacing, -400, 10, 25));
        }
    }

    private void spawnSpikeUnderPlayer(Player player) {
        int px = player.getX() + player.playerBounds.width / 2;
        int py = player.getY() + player.playerBounds.height;
        spikes.add(new Rectangle(px - 10, py + 60, 20, 0));
    }

    private void updateMovementAndCollision(Player player, ArrayList<TileBlock> platforms, ArrayList<TileBlock> ground) {
        int playerX = player.getX();
        int playerY = player.getY();

        velocityY += GRAVITY;
        y += (int) velocityY;
        x += (int) velocityX;


        checkAggro(playerX, playerY);
        if (aggro) {
            if (playerX + 64 < x) {
                velocityX = -speed;
                facingRight = false;
            } else if(playerX > x){
                velocityX = speed;
                facingRight = true;
            }
        } else {
            if (x <= patrolMin) {
                velocityX = speed;
                facingRight = true;
            } else if (x >= patrolMax) {
                velocityX = -speed;
                facingRight = false;
            }
        }

        if(((x+width)>=(playerX+16)) && x<=(playerX+48)){
            velocityX = 0;
        }

        isMoving = velocityX != 0;

        enemyBounds.x = x;
        enemyBounds.y = y;

        onGround = false;
        for (TileBlock p : platforms) {
            if (enemyBounds.intersects(p.rect)) {
                if (velocityY > 0 && y + enemyBounds.height - velocityY <= p.rect.y) {
                    y = p.rect.y - height;
                    velocityY = 0;
                    onGround = true;
                }
            }
        }

        for (TileBlock g : ground) {
            if (enemyBounds.intersects(g.rect)) {
                Rectangle r = g.rect;
                if (velocityY > 0 && y + height <= r.y + 10) {
                    y = r.y - height;
                    velocityY = 0;
                    onGround = true;
                } else if (velocityY < 0 && y >= r.y + r.height - 10) {
                    y = r.y + r.height;
                    velocityY = 0;
                } else if (x + width > r.x && x < r.x && velocityX > 0) {
                    x = r.x - width;
                    velocityX = 0;
                } else if (x < r.x + r.width && x > r.x && velocityX < 0) {
                    x = r.x + r.width;
                    velocityX = 0;
                }
                enemyBounds.x = x;
                enemyBounds.y = y;
            }
        }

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
    }

    public void draw(Graphics g) {
        if (!dead) {

            // famine aura
            if (auraActive) {
                Graphics2D g2d = (Graphics2D) g.create();
                //g2d.setColor(new Color(0, 0, 255, 40));
                //g2d.fillOval(aura.x, aura.y, aura.width, aura.height);
                g2d.drawImage(auraFrames[currentAuraFrame],aura.x,aura.y,aura.width,aura.height,null);
                g2d.dispose();
            }

            if (!facingRight) {
                if (isMoving)
                    g.drawImage(movingFrames[currentFrame], enemyBounds.x + enemyBounds.width, enemyBounds.y, -enemyBounds.width, enemyBounds.height, null);
                else
                    g.drawImage(idle, enemyBounds.x + enemyBounds.width, enemyBounds.y, -enemyBounds.width, enemyBounds.height, null);
            } else {
                if (isMoving)
                    g.drawImage(movingFrames[currentFrame], enemyBounds.x, enemyBounds.y, enemyBounds.width, enemyBounds.height, null);
                else
                    g.drawImage(idle, enemyBounds.x, enemyBounds.y, enemyBounds.width, enemyBounds.height, null);
            }

            if(isAttacking){
                if(facingRight)
                    g.drawImage(attackFrames[currentAttackFrame],enemyBounds.x + enemyBounds.width - 64, enemyBounds.y + 80, 128,128,null);
                else
                    g.drawImage(attackFrames[currentAttackFrame],enemyBounds.x + 64,enemyBounds.y + 80, -128, 128,null);
            }

            if(isDefending){
                g.drawImage(shieldFrames[currentShieldFrame],enemyBounds.x - 20,enemyBounds.y - 20,enemyBounds.width + 40,enemyBounds.height + 40,null);
            }

            // war hazard
            if (warHazard != null) {
                //g.setColor(new Color(150, 0, 150, 128));
                //g.fillRect(hazard.x, hazard.y, hazard.width, hazard.height);
                g.drawImage(hazard_sprite[hazardCurrentFrame],warHazard.x, warHazard.y - 16, warHazard.width, warHazard.height + 16,null);
            }

            // pestilence arrows
            g.setColor(Color.DARK_GRAY);
            for (Rectangle arrow : arrows) {
                //g.fillRect(arrow.x, arrow.y, arrow.width, arrow.height);
                g.drawImage(arrowSprite,arrow.x,arrow.y,arrow.width,arrow.height,null);
            }



            // famine spikes
            g.setColor(Color.BLUE.darker());
            for (Rectangle spike : spikes) {
                //g.fillRect(spike.x, spike.y, spike.width, spike.height);
                g.drawImage(spikeSprite,spike.x,spike.y,spike.width,spike.height,null);
            }

            // health bar
            int barWidth = width;
            int barHeight = 8;
            int maxHealth = 1500;
            int currentBarWidth = (int) ((health / (double) maxHealth) * barWidth);

            g.setColor(Color.DARK_GRAY);
            g.fillRect(x, y - barHeight - 4, barWidth, barHeight);
            g.setColor(Color.MAGENTA);
            g.fillRect(x, y - barHeight - 4, currentBarWidth, barHeight);
            g.setColor(Color.BLACK);
            g.drawRect(x, y - barHeight - 4, barWidth, barHeight);
        }
    }
}
