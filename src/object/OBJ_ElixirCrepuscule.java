package object;

import main.GamePanel;

public class OBJ_ElixirCrepuscule extends Potion {
    
    public OBJ_ElixirCrepuscule(GamePanel gp) {
        super(gp);
        name = "Élixir du Crépuscule";
        effet = "Un mélange instable de lune et d'étoiles";
        description = "[" + name + "]\n" + effet;
        price = 120;
        down1 = setup("/res/objects/potion_red", gp.tileSize, gp.tileSize);
    }
}
