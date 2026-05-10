package entity;

import main.GamePanel;

public class MON_Shadow extends Entity {
    
    public MON_Shadow(GamePanel gp) {
        super(gp);
        
        type = type_monster;
        name = "Ombre";
        defaultSpeed = 1;
        speed = defaultSpeed;
        detectionRange = 5;
        scale = 1.5;
        
        maxLife = 4;
        life = maxLife;
        attack = 2;
        defense = 0;
        
        solidArea.x = 8;
        solidArea.y = 16;
        solidArea.width = 32;
        solidArea.height = 32;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        
        getImage();
    }
    
    public void getImage() {
        // Using existing monster resources or placeholder
        up1 = setup("/res/monster/greenslime_down_1", gp.tileSize, gp.tileSize);
        up2 = setup("/res/monster/greenslime_down_2", gp.tileSize, gp.tileSize);
        down1 = setup("/res/monster/greenslime_down_1", gp.tileSize, gp.tileSize);
        down2 = setup("/res/monster/greenslime_down_2", gp.tileSize, gp.tileSize);
        left1 = setup("/res/monster/greenslime_down_1", gp.tileSize, gp.tileSize);
        left2 = setup("/res/monster/greenslime_down_2", gp.tileSize, gp.tileSize);
        right1 = setup("/res/monster/greenslime_down_1", gp.tileSize, gp.tileSize);
        right2 = setup("/res/monster/greenslime_down_2", gp.tileSize, gp.tileSize);
    }
    
    @Override
    public void setAction() {
        if (gp.timeManager != null && !gp.timeManager.isNight) {
            // Shadows disappear during the day with animation
            dying = true;
            return;
        }
        
        checkDetection(detectionRange, 8);
        
        if (chasing) {
            onPath = true;
            searchPath((gp.player.worldX + gp.player.solidArea.x) / gp.tileSize, 
                       (gp.player.worldY + gp.player.solidArea.y) / gp.tileSize);
        } else {
            onPath = false;
            wander(60, 15, 20, 50);
        }
    }
}
