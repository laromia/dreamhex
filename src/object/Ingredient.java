package object;

import entity.Entity;
import main.GamePanel;

public class Ingredient extends Entity {
    
    public String typeIngredient;
    
    public Ingredient(GamePanel gp) {
        super(gp);
        type = type_consumable;
        name = "Ingredient";
        description = "[" + name + "]\nUn ingredient magique.";
        price = 10;
        defaultSpeed = 0;
        speed = 0;
    }
}
