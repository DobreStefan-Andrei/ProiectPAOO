package Characters.EnemyFactory;

import Characters.Enemy;

public interface EnemyFactory {
    Enemy createSmallEnemy(int x, int y, int pMin, int pMax);
    Enemy createBigEnemy(int x, int y, int pMin, int pMax);
}
