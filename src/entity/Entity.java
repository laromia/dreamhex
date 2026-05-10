package entity;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

import javax.imageio.ImageIO;

import main.GamePanel;
import main.UtilityTool;

public class Entity {
    GamePanel gp;
    private final Random rng = new Random();

    public BufferedImage up1, up2, down1, down2, left1, left2, right1, right2;
    public BufferedImage attackUp1, attackUp2, attackDown1, attackDown2, attackLeft1, attackLeft2, attackRight1,
            attackRight2;
    public BufferedImage image, image2, image3;
    public Rectangle solidArea = new Rectangle(8, 16, 32, 32);
    public Rectangle attackArea = new Rectangle(0, 0, 0, 0);
    public int solidAreaDefaultX = 8;
    public int solidAreaDefaultY = 16;
    public boolean collision = false;
    String dialogues[] = new String[20];

    // STATE
    public int worldX, worldY;
    public String direction = "down";
    public int spriteNum = 1;
    int dialogueIndex = 0;
    public boolean collisionOn = false;
    public boolean invincible = false;
    public boolean attacking = false;
    public boolean alive = true;
    public boolean dying = false;
    boolean hpBarOn = false;
    public boolean onPath = false;
    public boolean knockBack = false;

    // COUNTER
    public int spriteCounter = 0;
    public int actionLockCounter = 0;
    public int invincibleCounter = 0;
    public int shotAvailableCounter = 0;
    int dyingCounter = 0;
    int hpBarCounter = 0;
    int knockBackCounter = 0;
    private boolean pausing = false;
    private int pauseCounter = 0;
    private int pauseTime = 0;

    // CHARACTER ATTRIBUTES
    public String name;
    public int defaultSpeed;
    public int speed;
    public int maxLife;
    public int life;
    public int maxMana;
    public int mana;
    public int ammo;
    public int level;
    public int strength;
    public int dexterity;
    public int attack;
    public int defense;
    public int exp;
    public int nextLevelExp;
    public int coin;
    public Entity currentWeapon;
    public Entity currentShield;
    public Projectile projectile;
    
    // AI ATTRIBUTES
    public int detectionRange = 0;
    public boolean chasing = false;
    public int startX, startY;
    public int patrolRange = 0;
    public double scale = 1.0;

    // ITEM ATTRIBUTES
    public ArrayList<Entity> inventory = new ArrayList<>();
    public final int maxInventorySize = 20;
    public int value;
    public int attackValue;
    public int defenseValue;
    public String description = "";
    public int useCost;
    public int price;
    public int knockBackPower = 0;

    // TYPE
    public int type;
    public final int type_player = 0;
    public final int type_npc = 1;
    public final int type_monster = 2;
    public final int type_sword = 3;
    public final int type_axe = 4;
    public final int type_shield = 5;
    public final int type_consumable = 6;
    public final int type_pickupOnly = 7;

    public Entity(GamePanel gp) {
        this.gp = gp;
    }

    // --- SYSTEM METHODS ---
    
    public void update() {
        if (type == type_monster && gp.debugMode && rng.nextInt(300) == 0) {
            System.out.println("DEBUG: Updating monster " + name + " at " + worldX + "," + worldY + " (alive=" + alive + ")");
        }
        
        if (knockBack == true) {
            handleKnockBack();
        } else {
            handleAction();
        }
        
        updateAnimation();
        updateCounters();
    }

    protected void handleAction() {
        setAction();
        
        if (pausing) return; // Don't check collision or move if pausing
        
        checkCollision();

        if (collisionOn == false) {
            move();
        } else {
            handleCollisionResponse();
        }
    }

    protected void move() {
        int nextX = worldX;
        int nextY = worldY;

        switch (direction) {
            case "up": nextY -= speed; break;
            case "down": nextY += speed; break;
            case "left": nextX -= speed; break;
            case "right": nextX += speed; break;
        }

        // Clamp to map boundaries
        int maxWorldX = gp.maxWorldCol * gp.tileSize - gp.tileSize;
        int maxWorldY = gp.maxWorldRow * gp.tileSize - gp.tileSize;

        if (nextX < 0) nextX = 0;
        if (nextY < 0) nextY = 0;
        if (nextX > maxWorldX) nextX = maxWorldX;
        if (nextY > maxWorldY) nextY = maxWorldY;

        worldX = nextX;
        worldY = nextY;
    }

    protected void handleCollisionResponse() {
        if (type != type_player && collisionOn) {
            // If an NPC/Monster hits something, force a new direction in next frame
            actionLockCounter = 1000; // Force immediate action change
        }
    }

    protected void handleKnockBack() {
        checkCollision();
        if (collisionOn == true) {
            knockBackCounter = 0;
            knockBack = false;
            speed = defaultSpeed;
        } else {
            // Move opposite to player direction or similar
            // (Current logic uses gp.player.direction which is a bit weird but keeping for compatibility)
            switch (gp.player.direction) {
                case "up": worldY -= speed; break;
                case "down": worldY += speed; break;
                case "left": worldX -= speed; break;
                case "right": worldX += speed; break;
            }
        }
        knockBackCounter++;
        if (knockBackCounter == 10) {
            knockBackCounter = 0;
            knockBack = false;
            speed = defaultSpeed;
        }
    }

    protected void updateAnimation() {
        spriteCounter++;
        if (spriteCounter > 26) {
            spriteNum = (spriteNum == 1) ? 2 : 1;
            spriteCounter = 0;
        }
    }

    protected void updateCounters() {
        if (invincible == true) {
            invincibleCounter++;
            if (invincibleCounter > 40) {
                invincible = false;
                invincibleCounter = 0;
            }
        }
        if (shotAvailableCounter < 30) {
            shotAvailableCounter++;
        }
        
        if (pausing) {
            pauseCounter++;
            speed = 0;
            if (pauseCounter >= pauseTime) {
                pausing = false;
                pauseCounter = 0;
                speed = defaultSpeed;
            }
        } else {
            speed = defaultSpeed;
        }
    }

    public void setAction() {
    }
    
    // --- AI & MOVEMENT ---

    protected void checkDetection(int range, int stopChasingRange) {
        int dist = (int) Math.sqrt(Math.pow(worldX - gp.player.worldX, 2) + Math.pow(worldY - gp.player.worldY, 2));
        
        if (!chasing && dist < range * gp.tileSize) {
            chasing = true;
            speed = defaultSpeed + 1;
        } else if (chasing && dist > stopChasingRange * gp.tileSize) {
            chasing = false;
            speed = defaultSpeed;
        }
    }

    protected void wander(int changeInterval, int pauseChancePercent, int minPauseFrames, int maxPauseFrames) {
        if (pausing) return;
        
        actionLockCounter++;
        if (actionLockCounter >= changeInterval || collisionOn) {
            actionLockCounter = 0;
            
            int roll = rng.nextInt(100);
            if (roll < pauseChancePercent) {
                pausing = true;
                int span = Math.max(1, maxPauseFrames - minPauseFrames + 1);
                pauseTime = minPauseFrames + rng.nextInt(span);
                return;
            }
            
            int i = rng.nextInt(4);
            if (i == 0) direction = "up";
            else if (i == 1) direction = "down";
            else if (i == 2) direction = "left";
            else direction = "right";
        }
    }

    public void searchPath(int goalCol, int goalRow) {
        if (rng.nextInt(100) < 5) System.out.println("DEBUG: " + name + " is pathfinding to " + goalCol + "," + goalRow);
        int startCol = (worldX + solidArea.x) / gp.tileSize;
        int startRow = (worldY + solidArea.y) / gp.tileSize;

        gp.pFinder.setNodes(startCol, startRow, goalCol, goalRow);

        if (gp.pFinder.search() == true) {
            // NEXT WORLD X / Y
            int nextX = gp.pFinder.pathList.get(0).col * gp.tileSize;
            int nextY = gp.pFinder.pathList.get(0).row * gp.tileSize;

            // ENTITY SOLID AREA POSITION
            int enLeftX = worldX + solidArea.x;
            int enRightX = worldX + solidArea.x + solidArea.width;
            int enTopY = worldY + solidArea.y;
            int enBottomY = worldY + solidArea.y + solidArea.height;

            if (enTopY > nextY && enLeftX >= nextX && enRightX < nextX + gp.tileSize) {
                direction = "up";
            } else if (enTopY < nextY && enLeftX >= nextX && enRightX < nextX + gp.tileSize) {
                direction = "down";
            } else if (enTopY >= nextY && enBottomY < nextY + gp.tileSize) {
                // LEFT OR RIGHT
                if (enLeftX > nextX) {
                    direction = "left";
                } else if (enLeftX < nextX) {
                    direction = "right";
                }
            } else if (enTopY > nextY && enLeftX > nextX) {
                // UP OR LEFT
                direction = "up";
                checkCollision();
                if (collisionOn == true) direction = "left";
            } else if (enTopY > nextY && enLeftX < nextX) {
                // UP OR RIGHT
                direction = "up";
                checkCollision();
                if (collisionOn == true) direction = "right";
            } else if (enTopY < nextY && enLeftX > nextX) {
                // DOWN OR LEFT
                direction = "down";
                checkCollision();
                if (collisionOn == true) direction = "left";
            } else if (enTopY < nextY && enLeftX < nextX) {
                // DOWN OR RIGHT
                direction = "down";
                checkCollision();
                if (collisionOn == true) direction = "right";
            }
        }
    }

    public void checkCollision() {
        collisionOn = false;
        gp.cChecker.checkTile(this);
        gp.cChecker.checkObject(this, false);
        gp.cChecker.checkEntity(this, gp.npc);
        gp.cChecker.checkEntity(this, gp.monster);
        gp.cChecker.checkEntity(this, gp.iTile);
        boolean contactPlayer = gp.cChecker.checkPlayer(this);

        if (this.type == type_monster && contactPlayer == true) {
            damagePlayer(attack);
        }
    }

    // --- INTERACTION & INVENTORY ---

    public void speak() {
        int max = 0;
        for (int i = 0; i < dialogues.length; i++) {
            if (dialogues[i] == null) break;
            max = i + 1;
        }
        
        if (max > 0) {
            int idx = (int) (Math.random() * max);
            gp.ui.currentDialogue = dialogues[idx];
        }

        // Face the player
        switch (gp.player.direction) {
            case "up": direction = "down"; break;
            case "down": direction = "up"; break;
            case "left": direction = "right"; break;
            case "right": direction = "left"; break;
        }
    }

    public void dropItem(Entity droppedItem) {
        for (int i = 0; i < gp.obj[gp.currentMap].length; i++) {
            if (gp.obj[gp.currentMap][i] == null) {
                gp.obj[gp.currentMap][i] = droppedItem;
                gp.obj[gp.currentMap][i].worldX = worldX;
                gp.obj[gp.currentMap][i].worldY = worldY;
                break;
            }
        }
    }

    public void use(Entity entity) {}
    public void checkDrop() {}

    // --- VISUALS & PARTICLES ---

    public Color getParticleColor() { return null; }
    public int getParticleSize() { return 0; }
    public int getParticleSpeed() { return 0; }
    public int getParticleMaxLife() { return 0; }

    public void generateParticle(Entity generator, Entity target) {
        Color color = generator.getParticleColor();
        int size = generator.getParticleSize();
        int speed = generator.getParticleSpeed();
        int maxLife = generator.getParticleMaxLife();

        Particle p1 = new Particle(gp, target, color, size, speed, maxLife, -2, -1);
        Particle p2 = new Particle(gp, target, color, size, speed, maxLife, 2, -1);
        Particle p3 = new Particle(gp, target, color, size, speed, maxLife, -2, 1);
        Particle p4 = new Particle(gp, target, color, size, speed, maxLife, 2, 1);
        gp.particleList.add(p1);
        gp.particleList.add(p2);
        gp.particleList.add(p3);
        gp.particleList.add(p4);
    }

    public void damagePlayer(int attack) {
        if (gp.player.invincible == false) {
            System.out.println("DEBUG: PLAYER HIT by " + name + "! Attack: " + attack);
            gp.playSE(6); // Damage sound

            int damage = attack - gp.player.defense;
            if (damage < 1) damage = 1; // Minimum 1 damage

            gp.player.life -= damage;
            gp.player.invincible = true;
            
            System.out.println("DEBUG: PLAYER HP = " + gp.player.life);
        }
    }

    public void draw(Graphics2D g2) {
        if (gp.debugMode && rng.nextInt(1000) == 0) {
            System.out.println("DEBUG: Drawing entity " + name + " at world " + worldX + "," + worldY);
        }
        BufferedImage image = null;
        int screenX = worldX - gp.player.worldX + gp.player.screenX;
        int screenY = worldY - gp.player.worldY + gp.player.screenY;

        if (worldX + gp.tileSize > gp.player.worldX - gp.player.screenX &&
                worldX - gp.tileSize < gp.player.worldX + gp.player.screenX &&
                worldY + gp.tileSize > gp.player.worldY - gp.player.screenY &&
                worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {

            switch (direction) {
                case "up":
                    if (spriteNum == 1) {
                        image = up1;
                    }

                    if (spriteNum == 2) {
                        image = up2;
                    }
                    break;
                case "down":
                    if (spriteNum == 1) {
                        image = down1;
                    }

                    if (spriteNum == 2) {
                        image = down2;
                    }
                    break;
                case "left":
                    if (spriteNum == 1) {
                        image = left1;
                    }

                    if (spriteNum == 2) {
                        image = left2;
                    }
                    break;
                case "right":
                    if (spriteNum == 1) {
                        image = right1;
                    }

                    if (spriteNum == 2) {
                        image = right2;
                    }
                    break;
            }

            // MOSNTER HEALTH BAR
            if (type == 2 && hpBarOn == true) {
                double oneScale = (double) gp.tileSize / maxLife;
                double hpBarValue = oneScale * life;

                g2.setColor(new Color(35, 35, 35));
                g2.fillRect(screenX - 1, screenY - 16, gp.tileSize + 2, 12);

                g2.setColor(new Color(255, 0, 30));
                g2.fillRect(screenX, screenY - 15, (int) hpBarValue, 10);

                hpBarCounter++;

                if (hpBarCounter > 600) {
                    hpBarCounter = 0;
                    hpBarOn = false;
                }
            }

            if (invincible == true) {
                hpBarOn = true;
                hpBarCounter = 0;
                changeAlpha(g2, 0.4f);
            }

            if (dying == true) {
                dyingAnimation(g2);
            }

            int drawWidth = (int)(gp.tileSize * scale);
            int drawHeight = (int)(gp.tileSize * scale);
            int drawX = screenX - (drawWidth - gp.tileSize) / 2;
            int drawY = screenY - (drawHeight - gp.tileSize);
            
            if (type == type_monster && gp.debugMode && rng.nextInt(500) == 0) {
                System.out.println("DEBUG: Drawing monster " + name + " at screen " + screenX + "," + screenY + " (alive=" + alive + " dying=" + dying + ")");
            }
            
            g2.drawImage(image, drawX, drawY, drawWidth, drawHeight, null);

            // DEBUG MODE RENDERING
            if (gp.debugMode) {
                // Draw Solid Area
                g2.setColor(Color.red);
                g2.setStroke(new BasicStroke(1));
                g2.drawRect(screenX + solidArea.x, screenY + solidArea.y, solidArea.width, solidArea.height);
                
                // Draw Detection Range
                if (type == type_monster) {
                    g2.setColor(Color.yellow);
                    int r = detectionRange * gp.tileSize;
                    g2.drawOval(screenX + gp.tileSize/2 - r, screenY + gp.tileSize/2 - r, r*2, r*2);
                }
                
                // Draw Info
                g2.setColor(Color.white);
                g2.setFont(g2.getFont().deriveFont(Font.BOLD, 12f));
                String info = name + " [" + direction + "] p:" + pausing + " coll:" + collisionOn;
                g2.drawString(info, screenX, screenY - 5);
                
                // Draw Path target if any
                if (onPath && gp.pFinder.pathList.size() > 0) {
                    g2.setColor(Color.cyan);
                    for (int i = 0; i < gp.pFinder.pathList.size(); i++) {
                        int pathX = gp.pFinder.pathList.get(i).col * gp.tileSize - gp.player.worldX + gp.player.screenX;
                        int pathY = gp.pFinder.pathList.get(i).row * gp.tileSize - gp.player.worldY + gp.player.screenY;
                        g2.fillRect(pathX + 16, pathY + 16, 16, 16);
                    }
                }
            }

            changeAlpha(g2, 1f);
        }
    }

    public void dyingAnimation(Graphics2D g2) {
        dyingCounter++;

        int i = 5;

        if (dyingCounter <= i) {
            changeAlpha(g2, 0f);
        }
        if (dyingCounter > i && dyingCounter <= i * 2) {
            changeAlpha(g2, 1f);
        }
        if (dyingCounter > i * 2 && dyingCounter <= i * 3) {
            changeAlpha(g2, 0f);
        }
        if (dyingCounter > i * 3 && dyingCounter <= i * 4) {
            changeAlpha(g2, 1f);
        }
        if (dyingCounter > i * 4 && dyingCounter <= i * 5) {
            changeAlpha(g2, 0f);
        }
        if (dyingCounter > i * 5 && dyingCounter <= i * 6) {
            changeAlpha(g2, 1f);
        }
        if (dyingCounter > i * 6 && dyingCounter <= i * 7) {
            changeAlpha(g2, 0f);
        }
        if (dyingCounter > i * 7 && dyingCounter <= i * 8) {
            changeAlpha(g2, 1f);
        }

        if (dyingCounter > i * 8) {
            alive = false;
        }
    }

    public void changeAlpha(Graphics2D g2, float alphaValue) {
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alphaValue));
    }

    public BufferedImage setup(String imagePath, int width, int height) {

        UtilityTool uTool = new UtilityTool();
        BufferedImage image = null;

        try {

            image = ImageIO.read(getClass().getResourceAsStream(imagePath + ".png"));
            image = uTool.scaleImage(image, width, height);

        } catch (IOException e) {
            e.printStackTrace();
        }
        return image;
    }
}
