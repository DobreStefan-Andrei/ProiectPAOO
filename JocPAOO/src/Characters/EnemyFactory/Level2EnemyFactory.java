package Characters.EnemyFactory;

import Characters.Enemy;
import Graphics.Assets;
import Graphics.MonsterSprites;

public class Level2EnemyFactory implements EnemyFactory{
    MonsterSprites afflicted = Assets.getInstance().loadEnemySprites("afflicted",64);
    MonsterSprites rat = Assets.getInstance().loadEnemySprites("rat",96);

    public Enemy createSmallEnemy(int x, int y, int pMin, int pMax){
        return new Enemy(x,y,pMin,pMax,64, afflicted.idle,afflicted.movement,afflicted.attack);
    }

    public Enemy createBigEnemy(int x, int y, int pMin, int pMax){
        return new Enemy(x,y,pMin,pMax,96,rat.idle,rat.movement,rat.attack);
    }
}
