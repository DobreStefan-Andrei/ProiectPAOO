package LevelEditing.Factories;

import LevelEditing.Level;
import LevelEditing.Level3;

public class Level3Factory implements LevelFactory{
    public Level createLevel() {
        return new Level3();
    }
}
