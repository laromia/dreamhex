package object;

import entity.Entity;
import main.GamePanel;

public class OBJ_ManaPotion extends Potion {
    
    public OBJ_ManaPotion(GamePanel gp) {
        super(gp);
        name = "Potion de Mana";
        effet = "Restaure le mana";
        description = "[" + name + "]\n" + effet;
        price = 60;
        down1 = setup("/res/objects/potion_red", gp.tileSize, gp.tileSize);
    }
}
