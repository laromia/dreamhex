package object;

import entity.Entity;
import main.GamePanel;

public class OBJ_Moonflower extends Ingredient {
    
    public OBJ_Moonflower(GamePanel gp) {
        super(gp);
        name = "Fleur de Lune";
        typeIngredient = "Plante";
        description = "[" + name + "]\nUne fleur qui brille la nuit.";
        price = 15;
        down1 = setup("/res/objects/potion_red", gp.tileSize, gp.tileSize); // Temporary image
    }
}
