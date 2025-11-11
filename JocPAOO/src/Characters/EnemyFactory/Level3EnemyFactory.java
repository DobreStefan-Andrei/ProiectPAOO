package Characters.EnemyFactory;

import Characters.Enemy;
import Graphics.Assets;
import Graphics.MonsterSprites;

public class Level3EnemyFactory implements EnemyFactory{
    MonsterSprites wendigo = Assets.getInstance().loadEnemySprites("wendigo",64);
    MonsterSprites maw = Assets.getInstance().loadEnemySprites("maw",96);

    public Enemy createSmallEnemy(int x, int y, int pMin, int pMax){
        return new Enemy(x,y,pMin,pMax,64, wendigo.idle,wendigo.movement,wendigo.attack);
    }

    public Enemy createBigEnemy(int x, int y, int pMin, int pMax){
        return new Enemy(x,y,pMin,pMax,96,maw.idle,maw.movement,maw.attack);
    }
}
