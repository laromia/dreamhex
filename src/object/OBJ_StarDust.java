package object;

import entity.Entity;
import main.GamePanel;

public class OBJ_StarDust extends Ingredient {
    
    public OBJ_StarDust(GamePanel gp) {
        super(gp);
        name = "Poussière d'Étoile";
        typeIngredient = "Minéral";
        description = "[" + name + "]\nDe la poussière céleste.";
        price = 20;
        down1 = setup("/res/objects/potion_red", gp.tileSize, gp.tileSize); // Temporary image
    }
}
