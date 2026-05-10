package entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import main.GamePanel;
import main.KeyHandler;

public class Player extends Entity {
    KeyHandler keyH;

    public final int screenX;
    public final int screenY;

    public Player(GamePanel gp, KeyHandler keyH) {
        super(gp);
        this.keyH = keyH;

        screenX = gp.screenWidth / 2 - (gp.tileSize / 2);
        screenY = gp.screenHeight / 2 - (gp.tileSize / 2);

        solidArea = new Rectangle();
        solidArea.x = 12;
        solidArea.y = 16;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = 24;
        solidArea.height = 30;

        setDefaultValues();
        getPlayerImage();
        setItems();
    }

    public void setDefaultValues() {
        worldX = gp.tileSize * 23;
        worldY = gp.tileSize * 21;
        gp.currentMap = 0;
        defaultSpeed = 3;
        speed = defaultSpeed;
        direction = "down";

        // PLAYER STATUS - DreamHex
        maxLife = 6;
        life = maxLife;
        attack = 2;
        defense = 1;
        coin = 100; // Start with some money
    }

    public void setDefaultPositions() {
        worldX = gp.tileSize * 23;
        worldY = gp.tileSize * 21;
        direction = "down";
    }

    public void restoreLifeAndMana() {
        life = maxLife;
        invincible = false;
    }

    public void setItems() {
        inventory.clear();
        // Start with empty inventory for DreamHex
    }

    public void getPlayerImage() {
        BufferedImage witch = setup("/res/npc/New Piskel (10)", gp.tileSize, gp.tileSize);
        
        if (witch != null) {
            up1 = witch;
            up2 = witch;
            down1 = witch;
            down2 = witch;
            left1 = witch;
            left2 = witch;
            right1 = witch;
            right2 = witch;
        } else {
            up1 = setup("/res/player/boy_up_1", gp.tileSize, gp.tileSize);
            up2 = setup("/res/player/boy_up_2", gp.tileSize, gp.tileSize);
            down1 = setup("/res/player/boy_down_1", gp.tileSize, gp.tileSize);
            down2 = setup("/res/player/boy_down_2", gp.tileSize, gp.tileSize);
            left1 = setup("/res/player/boy_left_1", gp.tileSize, gp.tileSize);
            left2 = setup("/res/player/boy_left_2", gp.tileSize, gp.tileSize);
            right1 = setup("/res/player/boy_right_1", gp.tileSize, gp.tileSize);
            right2 = setup("/res/player/boy_right_2", gp.tileSize, gp.tileSize);
        }
    }

    public void update() {
        if (life <= 0) {
            gp.gameState = gp.gameOverState;
            gp.playSE(10); // Game over sound
            System.out.println("DEBUG: PLAYER DEAD");
            return;
        }

        // Handle invincibility frames
        if (invincible == true) {
            invincibleCounter++;
            if (invincibleCounter > 60) {
                invincible = false;
                invincibleCounter = 0;
            }
        }

        if (keyH.upPressed == true || keyH.downPressed == true || keyH.leftPressed == true ||
                keyH.rightPressed == true || keyH.enterPressed == true) {

            if (keyH.upPressed == true) {
                direction = "up";
            } else if (keyH.downPressed == true) {
                direction = "down";
            } else if (keyH.leftPressed == true) {
                direction = "left";
            } else if (keyH.rightPressed == true) {
                direction = "right";
            }

            // CHECK TILE COLLISION
            collisionOn = false;
            gp.cChecker.checkTile(this);

            // CHECK OBJECT COLLISION
            int objIndex = gp.cChecker.checkObject(this, true);
            pickUpObject(objIndex);

            // CHECK NPC COLLISION
            int npcIndex = gp.cChecker.checkEntityInteraction(this, gp.npc);
            interactNPC(npcIndex);

            // CHECK EVENT
            gp.eHandler.checkEvent();

            // IF COLLISION IS FALSE, PLAYER CAN MOVE
            if (collisionOn == false && keyH.enterPressed == false) {
                move();
            }

            // Consumption of enter is now handled inside checkEvent and interactNPC or here
            keyH.checkEnter();

            spriteCounter++;
            if (spriteCounter > 13) {
                if (spriteNum == 1) {
                    spriteNum = 2;
                } else if (spriteNum == 2) {
                    spriteNum = 1;
                }
                spriteCounter = 0;
            }
        }
    }

    public void pickUpObject(int i) {
        if (i != 999) {

            // PICKUP ONLY ITEMS
            if (gp.obj[gp.currentMap][i].type == type_pickupOnly) {
                gp.obj[gp.currentMap][i].use(this);
                gp.obj[gp.currentMap][i] = null;
            } else {
                // INVENTORY ITEMS
                String text;

                if (inventory.size() != maxInventorySize) {
                    inventory.add(gp.obj[gp.currentMap][i]);
                    gp.playSE(2);
                    gp.spawnPickupSparkle(gp.obj[gp.currentMap][i].worldX, gp.obj[gp.currentMap][i].worldY, new Color(200, 170, 255));
                    text = "Vous avez obtenu " + gp.obj[gp.currentMap][i].name + "!";
                } else {
                    text = "Vous ne pouvez pas en porter plus";
                }
                gp.ui.addMessage(text);
                gp.obj[gp.currentMap][i] = null;
            }
        }
    }

    public void interactNPC(int i) {
        if (gp.keyH.checkEnter() == true) {
            System.out.println("DEBUG: Enter pressed near NPC index: " + i);
            if (i != 999) {
                Entity npc = gp.npc[gp.currentMap][i];
                System.out.println("DEBUG: Interacting with NPC: " + npc.name);
                
                if (npc instanceof entity.Client) {
                    entity.Client client = (entity.Client) npc;
                    if (!client.isServed) {
                        boolean hasPotion = false;
                        int potionIndex = -1;
                        
                        for (int j = 0; j < inventory.size(); j++) {
                            Entity item = inventory.get(j);
                            if (item.name.equals(client.order.requestedPotion.name)) {
                                hasPotion = true;
                                potionIndex = j;
                                break;
                            }
                        }
                        
                        if (hasPotion) {
                            inventory.remove(potionIndex);
                            coin += client.order.reward;
                            client.isServed = true;
                            gp.playSE(1); // Sound for success
                            gp.ui.currentDialogue = "Parfait, merci beaucoup !\nC'est exactement ce qu'il me fallait.";
                        } else {
                            gp.ui.currentDialogue = "Toujours en préparation ?\nJe repasserai plus tard alors.";
                        }
                        gp.gameState = gp.dialogueState;
                    } else {
                        npc.speak();
                        gp.gameState = gp.dialogueState;
                    }
                } else {
                    gp.playSE(17); // Dialogue open sound (speak.wav)
                    npc.speak();
                    gp.gameState = gp.dialogueState;
                }
            }
        }
    }

    public void selectItem() {
        int itemIndex = gp.ui.getItemIndexOnSlot(gp.ui.playerSlotCol, gp.ui.playerSlotRow);

        if (itemIndex < inventory.size()) {
            Entity selectedItem = inventory.get(itemIndex);

            if (selectedItem.type == type_consumable) {
                selectedItem.use(this);
                inventory.remove(itemIndex);
            }
        }
    }

    public void draw(Graphics2D g2) {
        BufferedImage image = null;
        int tempScreenX = screenX;
        int tempScreenY = screenY;
        
        // Bobbing effect when standing still
        if (keyH.upPressed == false && keyH.downPressed == false && 
            keyH.leftPressed == false && keyH.rightPressed == false) {
            tempScreenY += (int) (Math.sin(System.currentTimeMillis() / 300.0) * 2);
        }

        switch (direction) {
            case "up":
                if (spriteNum == 1) {
                    image = up1;
                } else if (spriteNum == 2) {
                    image = up2;
                }
                break;
            case "down":
                if (spriteNum == 1) {
                    image = down1;
                } else if (spriteNum == 2) {
                    image = down2;
                }
                break;
            case "left":
                if (spriteNum == 1) {
                    image = left1;
                } else if (spriteNum == 2) {
                    image = left2;
                }
                break;
            case "right":
                if (spriteNum == 1) {
                    image = right1;
                } else if (spriteNum == 2) {
                    image = right2;
                }
                break;
        }

        g2.drawImage(image, tempScreenX, tempScreenY, null);
    }
}
