package object;

import entity.Entity;
import main.GamePanel;

public class Potion extends Entity {
    
    public String effet;
    
    public Potion(GamePanel gp) {
        super(gp);
        type = type_consumable;
        name = "Potion";
        description = "[" + name + "]\nUne potion magique.";
        price = 50;
    }
}
