package LevelEditing.Factories;

import LevelEditing.Level;
import LevelEditing.Level1;

public class Level1Factory implements LevelFactory{
    public Level createLevel() {
        return new Level1();
    }
}
