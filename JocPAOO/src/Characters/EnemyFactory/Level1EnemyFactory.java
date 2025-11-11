package Characters.EnemyFactory;

import Characters.Enemy;
import Graphics.Assets;
import Graphics.MonsterSprites;

import java.awt.image.BufferedImage;

public class Level1EnemyFactory implements EnemyFactory{
    MonsterSprites warrior = Assets.getInstance().loadEnemySprites("warrior",64);
    MonsterSprites minotaur = Assets.getInstance().loadEnemySprites("minotaur",96);

    public Enemy createSmallEnemy(int x, int y, int pMin, int pMax){
        return new Enemy(x,y,pMin,pMax,64, warrior.idle,warrior.movement,warrior.attack);
    }

    public Enemy createBigEnemy(int x, int y, int pMin, int pMax){
        return new Enemy(x,y,pMin,pMax,96,minotaur.idle,minotaur.movement,minotaur.attack);
    }
}
