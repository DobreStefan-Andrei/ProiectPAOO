package Characters;

import Graphics.TileBlock;
import Graphics.MonsterSprites;
import Graphics.Assets;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;

public class Famine extends Horseman {

    private Rectangle aura = new Rectangle();
    private int auraRadius = 75;

    private int auraCooldown = 0;
    private int auraTimer = 0;
    private final int auraTotalDuration = 100;
    private final int auraCooldownMax = 1200;
    private boolean auraActive = false;
    private BufferedImage[] auraFrames;
    private int auraFrameCounter = 0;
    private int auraFrameDuration = 1;
    private int currentAuraFrame = 0;

    private ArrayList<Rectangle> spikes = new ArrayList<>();
    private BufferedImage spikeSprite;
    private int spikeCooldown = 0;
    private int spikeInterval = 120;
    private Random rand = new Random();

    public Famine(int x, int y, int patrolMin, int patrolMax) {
        this.x = x;
        this.y = y;
        this.enemyBounds = new Rectangle(x, y, width, height);
        this.patrolMin = patrolMin;
        this.patrolMax = patrolMax;

        MonsterSprites sheet = Assets.getInstance().loadBossSprites("famine");
        auraFrames = Assets.getInstance().famineVortexAttack;
        spikeSprite = Assets.getInstance().famineSpikeAttack;
        this.idle = sheet.idle;
        this.movingFrames = sheet.movement;
    }

    public void update(Player player, ArrayList<TileBlock> platforms, ArrayList<TileBlock> ground) {
        if (dead) return;

        stateTimer++;

        if (contactDamageCooldown > 0)
            contactDamageCooldown--;

        velocityY += GRAVITY;
        y += (int) velocityY;
        x += (int) velocityX;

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

        isMoving = velocityX != 0;

        checkAggro(player.getX(), player.getY());
        if (aggro) {
            if (player.getX() + 48 < x) {
                velocityX = -speed;
                facingRight = false;
            } else if(player.getX() + 16 > x){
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

        if(((x+width)>=(player.getX()+16)) && x<=(player.getX()+48)){
            velocityX = 0;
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

        if(x >= player.getX() && x<=(player.getX()+64)){
            velocityX = 0;
        }

        enemyBounds.x = x;
        enemyBounds.y = y;
        onGround = false;

        for (TileBlock platform : platforms) {
            if (enemyBounds.intersects(platform.rect)) {
                if (velocityY > 0 && y + enemyBounds.height - velocityY <= platform.rect.y) {
                    y = platform.rect.y - height;
                    velocityY = 0;
                    onGround = true;
                }
            }
        }

        for (TileBlock groundPiece : ground) {
            if (enemyBounds.intersects(groundPiece.rect)) {
                Rectangle r = groundPiece.rect;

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

        // aura logic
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
            if (auraTimer <= 0) {
                auraActive = false;
            }
        }

        if (auraCooldown > 0) {
            auraCooldown--;
        }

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
    }

    private void spawnSpikeUnderPlayer(Player player) {
        int px = player.getX() + player.playerBounds.width / 2;
        int py = player.getY() + player.playerBounds.height;
        spikes.add(new Rectangle(px - 10, py + 60, 20, 0)); // pornește și mai de jos
    }

    public void draw(Graphics g) {
        if (!dead) {

            if (auraActive) {
                Graphics2D g2d = (Graphics2D) g.create();
                //g2d.setColor(new Color(255, 0, 0, 30));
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


            g.setColor(Color.RED.darker());
            for (Rectangle spike : spikes) {
                //g.fillRect(spike.x, spike.y, spike.width, spike.height);
                g.drawImage(spikeSprite,spike.x,spike.y,spike.width,spike.height,null);
            }


            int barWidth = width;
            int barHeight = 8;
            int maxHealth = 1500;
            int currentBarWidth = (int) ((health / (double) maxHealth) * barWidth);

            g.setColor(Color.DARK_GRAY);
            g.fillRect(x, y - barHeight - 4, barWidth, barHeight);
            g.setColor(Color.ORANGE);
            g.fillRect(x, y - barHeight - 4, currentBarWidth, barHeight);
            g.setColor(Color.BLACK);
            g.drawRect(x, y - barHeight - 4, barWidth, barHeight);
        }
    }
}
