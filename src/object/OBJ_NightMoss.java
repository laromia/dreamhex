package object;

import main.GamePanel;

public class OBJ_NightMoss extends Ingredient {
    
    public OBJ_NightMoss(GamePanel gp) {
        super(gp);
        name = "Mousse Nocturne";
        typeIngredient = "Plante";
        description = "[" + name + "]\nUne mousse froide qui pousse à l'ombre.";
        price = 18;
        down1 = setup("/res/objects/manacrystal_full", gp.tileSize, gp.tileSize);
    }
}
