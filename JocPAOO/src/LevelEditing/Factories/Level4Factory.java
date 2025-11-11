package LevelEditing.Factories;

import LevelEditing.Level;
import LevelEditing.Level4;

public class Level4Factory implements LevelFactory{
    public Level createLevel() {
        return new Level4();
    }
}
