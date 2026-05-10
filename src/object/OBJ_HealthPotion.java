package object;

import entity.Entity;
import main.GamePanel;

public class OBJ_HealthPotion extends Potion {
    
    public OBJ_HealthPotion(GamePanel gp) {
        super(gp);
        name = "Potion de Santé";
        effet = "Restaure la vie";
        description = "[" + name + "]\n" + effet;
        price = 50;
        down1 = setup("/res/objects/potion_red", gp.tileSize, gp.tileSize);
    }
}
