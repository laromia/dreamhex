package entity;

import main.GamePanel;

public class NPC_Wizard extends Entity {
    
    public NPC_Wizard(GamePanel gp) {
        super(gp);
        
        type = type_npc;
        name = "Villageois";
        direction = "down";
        defaultSpeed = 1;
        speed = defaultSpeed;
        
        getImage();
        setDialogue();
    }
    
    public void getImage() {
        up1 = setup("/res/npc/oldman_up_1", gp.tileSize, gp.tileSize);
        up2 = setup("/res/npc/oldman_up_2", gp.tileSize, gp.tileSize);
        down1 = setup("/res/npc/oldman_down_1", gp.tileSize, gp.tileSize);
        down2 = setup("/res/npc/oldman_down_2", gp.tileSize, gp.tileSize);
        left1 = setup("/res/npc/oldman_left_1", gp.tileSize, gp.tileSize);
        left2 = setup("/res/npc/oldman_left_2", gp.tileSize, gp.tileSize);
        right1 = setup("/res/npc/oldman_right_1", gp.tileSize, gp.tileSize);
        right2 = setup("/res/npc/oldman_right_2", gp.tileSize, gp.tileSize);
    }
    
    public void setDialogue() {
        dialogues[0] = "Vous errez à des heures étranges...";
        dialogues[1] = "Faites attention dehors, cette nuit.";
        dialogues[2] = "La forêt change après minuit.";
        dialogues[3] = "Encore en quête d'ingrédients ?";
        dialogues[4] = "Les lanternes n'éclairent pas tout...";
        dialogues[5] = "J'ai entendu des pas entre les arbres.";
    }
    
    @Override
    public void setAction() {
        int interval = gp.timeManager != null && gp.timeManager.isNight ? 80 : 120;
        int pauseChance = gp.timeManager != null && gp.timeManager.isNight ? 35 : 25;
        wander(interval, pauseChance, 20, 70);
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
