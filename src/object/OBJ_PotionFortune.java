package object;

import main.GamePanel;

public class OBJ_PotionFortune extends Potion {
    
    public OBJ_PotionFortune(GamePanel gp) {
        super(gp);
        name = "Potion de Fortune";
        effet = "Attire la chance (et les ennuis)";
        description = "[" + name + "]\n" + effet;
        price = 140;
        down1 = setup("/res/objects/potion_red", gp.tileSize, gp.tileSize);
    }
}
