package object;

import main.GamePanel;

public class OBJ_CrystalShard extends Ingredient {
    
    public OBJ_CrystalShard(GamePanel gp) {
        super(gp);
        name = "Éclat de Cristal";
        typeIngredient = "Minéral";
        description = "[" + name + "]\nUn éclat scintillant d'énergie brute.";
        price = 22;
        down1 = setup("/res/objects/key", gp.tileSize, gp.tileSize);
    }
}
