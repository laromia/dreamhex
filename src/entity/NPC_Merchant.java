package entity;

import main.GamePanel;
import object.OBJ_HealthPotion;
import object.OBJ_ManaPotion;

public class NPC_Merchant extends Entity {
    
    public NPC_Merchant(GamePanel gp) {
        super(gp);
        
        type = type_npc;
        name = "Marchand";
        direction = "down";
        defaultSpeed = 1;
        speed = defaultSpeed;
        
        getImage();
        setDialogue();
        setShopInventory();
    }
    
    public void getImage() {
        down1 = setup("/res/npc/merchant_down_1", gp.tileSize, gp.tileSize);
        down2 = setup("/res/npc/merchant_down_2", gp.tileSize, gp.tileSize);
        up1 = down1;
        up2 = down2;
        left1 = down1;
        left2 = down2;
        right1 = down1;
        right2 = down2;
    }
    
    public void setDialogue() {
        dialogues[0] = "Les nuits sont longues...\nEt les clients impatients.";
        dialogues[1] = "Si vous avez des potions,\nje connais des acheteurs.";
        dialogues[2] = "Le silence du soir cache\ndes choses qu'on évite de nommer.";
        dialogues[3] = "Revenez avant l'aube.\nOn ferme tôt.";
    }
    
    public void setShopInventory() {
        inventory.clear();
        inventory.add(new OBJ_HealthPotion(gp));
        inventory.add(new OBJ_HealthPotion(gp));
        inventory.add(new OBJ_ManaPotion(gp));
        inventory.add(new OBJ_ManaPotion(gp));
    }
    
    @Override
    public void setAction() {
        int interval = gp.timeManager != null && gp.timeManager.isNight ? 140 : 180;
        int pauseChance = 45;
        wander(interval, pauseChance, 40, 90);
    }
    
    @Override
    public void speak() {
        int max = 0;
        for (int i = 0; i < dialogues.length; i++) {
            if (dialogues[i] == null) break;
            max = i + 1;
        }
        if (max == 0) return;
        int idx = (int) (Math.random() * max);
        gp.ui.currentDialogue = dialogues[idx];
        gp.ui.npc = this;
        
        switch (gp.player.direction) {
            case "up":
                direction = "down";
                break;
            case "down":
                direction = "up";
                break;
            case "left":
                direction = "right";
                break;
            case "right":
                direction = "left";
                break;
        }
    }
}
