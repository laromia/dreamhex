package entity;

import main.GamePanel;
import dreamhex.Order;
import object.OBJ_HealthPotion;
import object.OBJ_ManaPotion;

public class Client extends Entity {
    
    public Order order;
    public boolean isServed;
    private boolean leaving;
    private int leaveCol;
    private int leaveRow;
    private int leaveCounter;
    
    public Client(GamePanel gp) {
        super(gp);
        type = type_npc;
        name = "Client";
        isServed = false;
        leaving = false;
        leaveCol = 12;
        leaveRow = 13;
        leaveCounter = 0;
        setDefaultValues();
        getImage();
        setRandomOrder();
        setDialogue();
    }
    
    public void setDefaultValues() {
        defaultSpeed = 1;
        speed = defaultSpeed;
        direction = "down";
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
    
    public void setRandomOrder() {
        if (Math.random() > 0.5) {
            order = new Order(new OBJ_HealthPotion(gp), 100);
        } else {
            order = new Order(new OBJ_ManaPotion(gp), 120);
        }
    }
    
    public void setDialogue() {
        dialogues[0] = "Bonjour ! Je cherche une\n" + order.requestedPotion.name + " !";
        dialogues[1] = "Je peux vous payer " + order.reward + " € pour ça !";
        dialogues[2] = "Avez-vous ce qu'il me faut ?";
    }
    
    @Override
    public void setAction() {
        if (isServed) {
            leaving = true;
        }
        
        if (leaving) {
            leaveCounter++;
            int myCol = worldX / gp.tileSize;
            int myRow = worldY / gp.tileSize;
            if ((Math.abs(myCol - leaveCol) <= 1 && Math.abs(myRow - leaveRow) <= 1) || leaveCounter >= 600) {
                despawnSelf();
                return;
            }
            searchPath(leaveCol, leaveRow);
            return;
        }
        
        wander(170, 50, 30, 90);
    }
    
    @Override
    public void speak() {
        if (isServed) {
            leaving = true;
            leaveCounter = 0;
            gp.ui.currentDialogue = "Merci beaucoup !\nAu revoir !";
        } else {
            if (dialogues[dialogueIndex] == null) {
                dialogueIndex = 0;
            }
            gp.ui.currentDialogue = dialogues[dialogueIndex];
            dialogueIndex++;
        }
        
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

    private void despawnSelf() {
        for (int i = 0; i < gp.npc[gp.currentMap].length; i++) {
            if (gp.npc[gp.currentMap][i] == this) {
                gp.npc[gp.currentMap][i] = null;
                break;
            }
        }
    }
}
