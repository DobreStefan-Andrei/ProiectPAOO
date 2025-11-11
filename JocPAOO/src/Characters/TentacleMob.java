package Characters;

import Graphics.TileBlock;
import Graphics.Assets;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import Main.Game;

public class TentacleMob implements SavableEnemy {
    public int x, y;
    public int width = 42, height = 42;

    private boolean tentaclesVisible = false;
    private int tentacleLength = 118;
    private int tentacleWidth = 10;

    private int health = 50;
    private boolean dead = false;

    private BufferedImage idle = Assets.getInstance().sludgeIdle;
    private BufferedImage[] attackAnimation = Assets.getInstance().sludgeAttack;
    private int attackTimer = 0;
    private int attackCooldown = 120;
    private int attackDuration = 60;
    private int attackFrameCounter = 0;
    private int currentAttackFrame = 0;
    private int attackFrameDuration = 8;

    private BufferedImage[] exitAnimation = Assets.getInstance().sludgeExit;
    private boolean visible = true;
    private int visibilityTimer = 0;
    private int visibleDuration = 200;
    private int invisibleDuration = 90;
    private int exitAnimationTimer = 0;
    private int exitFrameCounter = 0;
    private int exitFrameDuration = 4;
    private int currentExitFrame = 0;
    private int exitAnimationLength = 3;

    public Rectangle enemyBounds;
    public Rectangle leftTentacle;
    public Rectangle rightTentacle;

    private int id;

    public TentacleMob(int x, int y) {
        this.x = x;
        this.y = y;
        this.enemyBounds = new Rectangle(x, y, width, height);
    }

    public void update(Player player, ArrayList<TileBlock> platforms, ArrayList<TileBlock> ground) {
        if (dead) return;

        visibilityTimer++;
        if(exitAnimationTimer > 0) {
            exitAnimationTimer--;

            exitFrameCounter ++;
            if(exitFrameCounter >= exitFrameDuration){
                exitFrameCounter = 0;
                currentExitFrame++;
                if (currentExitFrame >= exitAnimationLength) {
                    currentExitFrame = 0; exitAnimationTimer = 0;
                }
            }
        }

        if (visible) {
            attackTimer++;

            if (attackTimer == attackCooldown) {
                tentaclesVisible = true;

                int tentacleY = y + height / 2 - tentacleWidth / 2;
                leftTentacle = new Rectangle(x - tentacleLength, tentacleY, tentacleLength, tentacleWidth);
                rightTentacle = new Rectangle(x + width, tentacleY, tentacleLength, tentacleWidth);

                if (leftTentacle.intersects(player.playerBounds) || rightTentacle.intersects(player.playerBounds)) {
                    player.damage(20);
                }
            }

            if(attackTimer >= attackCooldown){
                attackFrameCounter ++;
                if(attackFrameCounter >= attackFrameDuration){
                    attackFrameCounter = 0;
                    currentAttackFrame = (currentAttackFrame + 1) % attackAnimation.length;
                }
            }

            if (tentaclesVisible && attackTimer >= attackCooldown + attackDuration) {
                tentaclesVisible = false;

                currentAttackFrame = 0;
                attackFrameCounter = 0;

                leftTentacle = null;
                rightTentacle = null;
            }


            if (!tentaclesVisible && attackTimer >= attackCooldown + attackDuration + 30) {
                visible = false;
                exitAnimationTimer = 30;
                visibilityTimer = 0;
                attackTimer = 0;
            }

        } else {

            if (visibilityTimer >= invisibleDuration) {
                visible = true;
                visibilityTimer = 0;
            }
        }


        enemyBounds.x = x;
        enemyBounds.y = y;
    }


    public void draw(Graphics g) {
        if (!dead) {
            if(visible) {
                //g.setColor(Color.DARK_GRAY);
                //g.fillRect(x, y, width, height);
                if (tentaclesVisible) {
                    //g.setColor(Color.MAGENTA);
                    //int tentacleY = y + height / 2 - tentacleWidth / 2;
                    //g.fillRect(x - tentacleLength, tentacleY, tentacleLength, tentacleWidth);
                    //g.fillRect(x + width, tentacleY, tentacleLength, tentacleWidth);
                    g.drawImage(attackAnimation[currentAttackFrame],x-tentacleLength,y,width + 2*tentacleLength,height,null);
                } else {
                    g.drawImage(idle,x-tentacleLength,y,width + 2*tentacleLength,height,null);
                }
            }
            else {
                if (exitAnimationTimer > 0)
                    g.drawImage(exitAnimation[currentExitFrame],x-tentacleLength,y,width + 2*tentacleLength,height,null);
            }
        }
    }

    public void takeDamage(int amount) {
        if (!dead) {
            health -= amount;
            if (health <= 0) {
                dead = true;
            }
        }
    }

    public Rectangle getLeftTentacleBounds() {
        return tentaclesVisible ? leftTentacle : new Rectangle(0, 0, 0, 0);
    }

    public Rectangle getRightTentacleBounds() {
        return tentaclesVisible ? rightTentacle : new Rectangle(0, 0, 0, 0);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean isDead() {
        return dead;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public int getHealth() {
        return health;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public void setID(int id) {
        this.id = id;
    }

    public int getID() {
        return id;
    }
}
