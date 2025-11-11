package LevelEditing.Factories;

import LevelEditing.Level;
import LevelEditing.Level2;

public class Level2Factory implements LevelFactory{
    public Level createLevel() {
        return new Level2();
    }
}
