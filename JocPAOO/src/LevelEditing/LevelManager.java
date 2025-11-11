package LevelEditing;

import LevelEditing.Factories.Level1Factory;
import LevelEditing.Factories.Level2Factory;
import LevelEditing.Factories.Level3Factory;
import LevelEditing.Factories.Level4Factory;

import java.util.ArrayList;

public class LevelManager {
    public ArrayList<Level> levels;
    public static int currentLevel = 0;

    public LevelManager(){
        levels = new ArrayList<>();
        levels.add(new Level1Factory().createLevel());
        levels.add(new Level2Factory().createLevel());
        levels.add(new Level3Factory().createLevel());
        levels.add(new Level4Factory().createLevel());
    }

    public Level getCurrentLevel(){
        return levels.get(currentLevel);
    }

    public boolean hasNextLevel(){
        return currentLevel < levels.size()-1;
    }

    public void nextLevel(){
        if(hasNextLevel()) currentLevel++;
    }

    public int getCurrentLevelIndex() {
        return currentLevel;
    }

    public void setCurrentLevel(int index) {
        this.currentLevel = index;
    }

    public boolean gameCompleted(){
        return currentLevel >= levels.size() - 1 && getCurrentLevel().levelComplete();
    }
}