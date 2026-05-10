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
        if (gp.timeManager != null && gp.timeManager.isNight) {
            dialogues[0] = "Vous errez à des heures étranges...";
            dialogues[1] = "Faites attention dehors, cette nuit.";
            dialogues[2] = "La forêt change après minuit.";
            dialogues[3] = "Encore en quête d'ingrédients ?";
            dialogues[4] = "Les lanternes n'éclairent pas tout...";
            dialogues[5] = "J'ai entendu des pas entre les arbres.";
        } else {
            dialogues[0] = "Une belle journée pour la cueillette.";
            dialogues[1] = "Avez-vous vu le marchand aujourd'hui ?";
            dialogues[2] = "Le soleil fait du bien aux plantes.";
            dialogues[3] = "Préparez bien vos potions avant la nuit.";
            dialogues[4] = null;
            dialogues[5] = null;
        }
    }
    
    @Override
    public void setAction() {
        // More active movement: shorter interval, lower pause chance
        int interval = gp.timeManager != null && gp.timeManager.isNight ? 30 : 50;
        int pauseChance = gp.timeManager != null && gp.timeManager.isNight ? 10 : 8;
        wander(interval, pauseChance, 5, 20);
    }
    
    @Override
    public void speak() {
        setDialogue(); // Refresh dialogues based on time
        super.speak();
    }
}
