package Characters.EnemyFactory;

import Characters.Enemy;
import Graphics.Assets;
import Graphics.MonsterSprites;

public class Level4EnemyFactory implements EnemyFactory{
    MonsterSprites skeleton = Assets.getInstance().loadEnemySprites("skeleton",64);
    MonsterSprites gargoyle = Assets.getInstance().loadEnemySprites("gargoyle",96);

    public Enemy createSmallEnemy(int x, int y, int pMin, int pMax){
        return new Enemy(x,y,pMin,pMax,64, skeleton.idle,skeleton.movement,skeleton.attack);
    }

    public Enemy createBigEnemy(int x, int y, int pMin, int pMax){
        return new Enemy(x,y,pMin,pMax,96,gargoyle.idle,gargoyle.movement,gargoyle.attack);
    }
}
