package Characters;

import Graphics.TileBlock;
import Graphics.MonsterSprites;
import Graphics.Assets;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class War extends Horseman {

    private Rectangle hazard = null;
    BufferedImage[] hazard_sprite;
    private int hazardFrameCounter = 0;
    private int hazardCurrentFrame = 0;
    private int hazardFrameDuration = 1;

    public War(int x, int y,int patrolMin, int patrolMax) {
        this.x = x;
        this.y = y;
        this.enemyBounds = new Rectangle(x, y, width, height);
        this.patrolMin = patrolMin;
        this.patrolMax = patrolMax;

        MonsterSprites sheet = Assets.getInstance().loadBossSprites("war");
        hazard_sprite = Assets.getInstance().warFireAttack;
        this.idle = sheet.idle;
        this.movingFrames = sheet.movement;
    }

    public void update(Player player, ArrayList<TileBlock> platforms, ArrayList<TileBlock> ground) {
        if (dead) return;

        stateTimer++;

        if (contactDamageCooldown > 0) {
            contactDamageCooldown--;
        }

        // Schimbă între moduri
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

            // Creează hazard o singură dată
            if (hazard == null) {
                int hazardWidth = 80;
                int hazardHeight = 30;
                hazard = new Rectangle(x + 35, y + height - 5, hazardWidth, hazardHeight);
            }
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

        int playerX = player.getX();
        int playerY = player.getY();

        velocityY += GRAVITY;
        y += (int) velocityY;
        x += (int) velocityX;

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

        //Movement
        if(velocityX != 0)
            isMoving = true;
        else
            isMoving = false;

        checkAggro(playerX,playerY);
        if (aggro) {
            if(!isDefending) {
                if (playerX + 48 < x) {
                    velocityX = -speed;
                    facingRight = false;
                } else if (playerX + 16 > x) {
                    velocityX = speed;
                    facingRight = true;
                }
            }
        } else {
            if (x <= patrolMin) {
                velocityX = speed; facingRight = true;
            } else if (x >= patrolMax) {
                velocityX = -speed; facingRight = false;
            }
        }

        if(((x+width)>=(playerX+16)) && x<=(playerX+48)){
            velocityX = 0;
        }

        velocityY += GRAVITY;
        y += (int) velocityY;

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



        if (hazard != null) {
            hazardFrameCounter++;
            if (hazardFrameCounter >= hazardFrameDuration) {
                hazardFrameCounter = 0;
                hazardCurrentFrame = (hazardCurrentFrame + 1) % hazard_sprite.length;
            }
            if (hazard.intersects(player.playerBounds)) {
                player.damage(20);
                hazardFrameCounter = 0;
                hazardCurrentFrame = 0;
                hazard = null; // dispare după contact
            }

        }

    }

    public void draw(Graphics g) {
        if (!dead) {
            //g.setColor(isDefending ? Color.GRAY : Color.RED);
            //g.fillRect(x, y, width, height);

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


            if (hazard != null) {
                //g.setColor(new Color(150, 0, 150, 128));
                //g.fillRect(hazard.x, hazard.y, hazard.width, hazard.height);
                g.drawImage(hazard_sprite[hazardCurrentFrame],hazard.x, hazard.y - 16, hazard.width, hazard.height + 16,null);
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
