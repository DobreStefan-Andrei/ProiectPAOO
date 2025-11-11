package Characters;

import Graphics.TileBlock;
import Graphics.MonsterSprites;
import Graphics.Assets;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;

public class Pestilence extends Horseman {

    private static final int ARROW_WIDTH = 9;
    private static final int ARROW_HEIGHT = 25;

    private ArrayList<Rectangle> fallingArrows = new ArrayList<>();
    private BufferedImage arrowSprite;
    private int arrowCooldown = 0;
    private int arrowInterval = 400; // Timp între valuri
    private Random rand = new Random();

    public Pestilence(int x, int y, int patrolMin, int patrolMax) {
        this.x = x;
        this.y = y;
        this.enemyBounds = new Rectangle(x, y, width, height);
        this.patrolMin = patrolMin;
        this.patrolMax = patrolMax;

        MonsterSprites sheet = Assets.getInstance().loadBossSprites("pestilence");
        arrowSprite = Assets.getInstance().pestilenceArrowAttack;
        this.idle = sheet.idle;
        this.movingFrames = sheet.movement;
    }

    public void update(Player player, ArrayList<TileBlock> platforms, ArrayList<TileBlock> ground) {
        if (dead) return;

        stateTimer++;

        if (contactDamageCooldown > 0) {
            contactDamageCooldown--;
        }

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


        isMoving = velocityX != 0;

        checkAggro(player.getX(), player.getY());
        if (aggro) {
            if(!isDefending) {
                if (player.getX() + 48 < x) {
                    velocityX = -speed;
                    facingRight = false;
                } else if (player.getX() + 16 > x) {
                    velocityX = speed;
                    facingRight = true;
                }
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
                }
                else if (velocityY < 0 && y >= r.y + r.height - 10) {
                    y = r.y + r.height;
                    velocityY = 0;
                }
                else if (x + width > r.x && x < r.x && velocityX > 0) {
                    x = r.x - width;
                    velocityX = 0;
                }
                else if (x < r.x + r.width && x > r.x && velocityX < 0) {
                    x = r.x + r.width;
                    velocityX = 0;
                }

                enemyBounds.x = x;
                enemyBounds.y = y;
            }
        }


        if (arrowCooldown <= 0) {
            spawnArrowWave();
            arrowCooldown = arrowInterval;
        } else {
            arrowCooldown--;
        }

        for (int i = fallingArrows.size() - 1; i >= 0; i--) {
            Rectangle arrow = fallingArrows.get(i);
            arrow.y += 1; // cade mai încet

            if (arrow.intersects(player.playerBounds)) {
                player.damage(5);
                fallingArrows.remove(i);
            } else if (arrow.y > 1200) {
                fallingArrows.remove(i);
            }
        }
    }

    private void spawnArrowWave() {
        fallingArrows.clear();

        int startX = x - 250;
        int spacing = 110;
        int numArrows = 12;

        for (int i = 0; i < numArrows; i++) {
            int arrowX = startX + i * spacing;
            fallingArrows.add(new Rectangle(arrowX, 100, ARROW_WIDTH, ARROW_HEIGHT));
        }
    }

    public void draw(Graphics g) {
        if (!dead) {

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


            g.setColor(Color.DARK_GRAY);
            for (Rectangle arrow : fallingArrows) {
                //g.fillRect(arrow.x, arrow.y, arrow.width, arrow.height);
                g.drawImage(arrowSprite,arrow.x,arrow.y,arrow.width,arrow.height,null);
            }

            int barWidth = width;
            int barHeight = 8;
            int maxHealth = 1500;
            int currentBarWidth = (int) ((health / (double) maxHealth) * barWidth);

            g.setColor(Color.DARK_GRAY);
            g.fillRect(x, y - barHeight - 4, barWidth, barHeight);
            g.setColor(Color.GREEN);
            g.fillRect(x, y - barHeight - 4, currentBarWidth, barHeight);
            g.setColor(Color.BLACK);
            g.drawRect(x, y - barHeight - 4, barWidth, barHeight);
        }
    }
}
