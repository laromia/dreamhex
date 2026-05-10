package main;

import java.awt.Rectangle;

import entity.Entity;

public class CollisionChecker {
    GamePanel gp;

    public CollisionChecker(GamePanel gp) {
        this.gp = gp;
    }

    public void checkTile(Entity entity) {
        int entityLeftWorldX = entity.worldX + entity.solidArea.x;
        int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
        int entityTopWorldY = entity.worldY + entity.solidArea.y;
        int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height;
        int entityLeftCol = entityLeftWorldX / gp.tileSize;
        int entityRightCol = entityRightWorldX / gp.tileSize;
        int entityTopRow = entityTopWorldY / gp.tileSize;
        int entityBottomRow = entityBottomWorldY / gp.tileSize;

        int tileNum1, tileNum2;

        try {
            switch (entity.direction) {
                case "up":
                    entityTopRow = (entityTopWorldY - entity.speed) / gp.tileSize;
                    if (entityTopRow < 0 || entityLeftCol < 0 || entityRightCol < 0 || 
                        entityLeftCol >= gp.maxWorldCol || entityRightCol >= gp.maxWorldCol) {
                        entity.collisionOn = true;
                        return;
                    }
                    tileNum1 = gp.tileM.mapTileNum[gp.currentMap][entityLeftCol][entityTopRow];
                    tileNum2 = gp.tileM.mapTileNum[gp.currentMap][entityRightCol][entityTopRow];

                    if (isSolid(tileNum1, entity, entityLeftCol, entityTopRow)
                            || isSolid(tileNum2, entity, entityRightCol, entityTopRow)) {
                        entity.collisionOn = true;
                    }
                    break;
                case "down":
                    entityBottomRow = (entityBottomWorldY + entity.speed) / gp.tileSize;
                    if (entityBottomRow >= gp.maxWorldRow || entityLeftCol < 0 || entityRightCol < 0 || 
                        entityLeftCol >= gp.maxWorldCol || entityRightCol >= gp.maxWorldCol) {
                        entity.collisionOn = true;
                        return;
                    }
                    tileNum1 = gp.tileM.mapTileNum[gp.currentMap][entityLeftCol][entityBottomRow];
                    tileNum2 = gp.tileM.mapTileNum[gp.currentMap][entityRightCol][entityBottomRow];

                    if (isSolid(tileNum1, entity, entityLeftCol, entityBottomRow)
                            || isSolid(tileNum2, entity, entityRightCol, entityBottomRow)) {
                        entity.collisionOn = true;
                    }
                    break;
                case "left":
                    entityLeftCol = (entityLeftWorldX - entity.speed) / gp.tileSize;
                    if (entityLeftCol < 0 || entityTopRow < 0 || entityBottomRow < 0 || 
                        entityTopRow >= gp.maxWorldRow || entityBottomRow >= gp.maxWorldRow) {
                        entity.collisionOn = true;
                        return;
                    }
                    tileNum1 = gp.tileM.mapTileNum[gp.currentMap][entityLeftCol][entityTopRow];
                    tileNum2 = gp.tileM.mapTileNum[gp.currentMap][entityLeftCol][entityBottomRow];

                    if (isSolid(tileNum1, entity, entityLeftCol, entityTopRow)
                            || isSolid(tileNum2, entity, entityLeftCol, entityBottomRow)) {
                        entity.collisionOn = true;
                    }
                    break;
                case "right":
                    entityRightCol = (entityRightWorldX + entity.speed) / gp.tileSize;
                    if (entityRightCol >= gp.maxWorldCol || entityTopRow < 0 || entityBottomRow < 0 || 
                        entityTopRow >= gp.maxWorldRow || entityBottomRow >= gp.maxWorldRow) {
                        entity.collisionOn = true;
                        return;
                    }
                    tileNum1 = gp.tileM.mapTileNum[gp.currentMap][entityRightCol][entityTopRow];
                    tileNum2 = gp.tileM.mapTileNum[gp.currentMap][entityRightCol][entityBottomRow];

                    if (isSolid(tileNum1, entity, entityRightCol, entityTopRow)
                            || isSolid(tileNum2, entity, entityRightCol, entityBottomRow)) {
                        entity.collisionOn = true;
                    }
                    break;
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            entity.collisionOn = true;
            System.out.println("DEBUG: Out of bounds collision prevented for " + entity.name);
        }
    }

    private boolean isSolid(int tileNum, Entity entity, int col, int row) {
        if (gp.tileM.tile[tileNum].collision == false) return false;
        
        // Special case for trees (tile 41)
        if (tileNum == 41) {
            // Virtual much smaller hitbox for the tree trunk (centered)
            int margin = gp.tileSize / 3; // 16 pixels margin (leaving only 16 pixels of hitbox)
            Rectangle tileRect = new Rectangle(col * gp.tileSize + margin, row * gp.tileSize + margin, 
                                             gp.tileSize - margin * 2, gp.tileSize - margin * 2);
            
            Rectangle entityRect = new Rectangle(entity.worldX + entity.solidArea.x, 
                                               entity.worldY + entity.solidArea.y, 
                                               entity.solidArea.width, entity.solidArea.height);
            
            // Predict next position
            switch(entity.direction) {
                case "up": entityRect.y -= entity.speed; break;
                case "down": entityRect.y += entity.speed; break;
                case "left": entityRect.x -= entity.speed; break;
                case "right": entityRect.x += entity.speed; break;
            }
            
            return entityRect.intersects(tileRect);
        }
        
        return true;
    }

    public int checkObject(Entity entity, boolean player) {
        int index = 999;

        for (int i = 0; i < gp.obj[gp.currentMap].length; i++) {
            if (gp.obj[gp.currentMap][i] != null) {

                // Get entity's solid area position
                entity.solidArea.x = entity.worldX + entity.solidArea.x;
                entity.solidArea.y = entity.worldY + entity.solidArea.y;

                // Get object's solid area position
                gp.obj[gp.currentMap][i].solidArea.x = gp.obj[gp.currentMap][i].worldX
                        + gp.obj[gp.currentMap][i].solidArea.x;
                gp.obj[gp.currentMap][i].solidArea.y = gp.obj[gp.currentMap][i].worldY
                        + gp.obj[gp.currentMap][i].solidArea.y;

                switch (entity.direction) {
                    case "up":
                        entity.solidArea.y -= entity.speed;
                        break;
                    case "down":
                        entity.solidArea.y += entity.speed;
                        break;
                    case "left":
                        entity.solidArea.x -= entity.speed;
                        break;
                    case "right":
                        entity.solidArea.x += entity.speed;
                        break;
                }
                if (entity.solidArea.intersects(gp.obj[gp.currentMap][i].solidArea)) {
                    if (gp.obj[gp.currentMap][i].collision == true) {
                        entity.collisionOn = true;
                    }
                    if (player == true) {
                        index = i;
                    }
                }
                entity.solidArea.x = entity.solidAreaDefaultX;
                entity.solidArea.y = entity.solidAreaDefaultY;

                gp.obj[gp.currentMap][i].solidArea.x = gp.obj[gp.currentMap][i].solidAreaDefaultX;
                gp.obj[gp.currentMap][i].solidArea.y = gp.obj[gp.currentMap][i].solidAreaDefaultY;
            }
        }
        return index;
    }

    // NPC OR MONSTER
    public int checkEntity(Entity entity, Entity[][] target) {
        int index = 999;

        for (int i = 0; i < target[gp.currentMap].length; i++) {
            if (target[gp.currentMap][i] != null) {

                // Get entity's solid area position
                entity.solidArea.x = entity.worldX + entity.solidArea.x;
                entity.solidArea.y = entity.worldY + entity.solidArea.y;

                // Get object's solid area position
                target[gp.currentMap][i].solidArea.x = target[gp.currentMap][i].worldX
                        + target[gp.currentMap][i].solidArea.x;
                target[gp.currentMap][i].solidArea.y = target[gp.currentMap][i].worldY
                        + target[gp.currentMap][i].solidArea.y;

                switch (entity.direction) {
                    case "up":
                        entity.solidArea.y -= entity.speed;
                        break;
                    case "down":
                        entity.solidArea.y += entity.speed;
                        break;
                    case "left":
                        entity.solidArea.x -= entity.speed;
                        break;
                    case "right":
                        entity.solidArea.x += entity.speed;
                        break;
                }
                if (entity.solidArea.intersects(target[gp.currentMap][i].solidArea)) {
                    if (target[gp.currentMap][i] != entity) {
                        entity.collisionOn = true;
                        index = i;
                    }
                }
                entity.solidArea.x = entity.solidAreaDefaultX;
                entity.solidArea.y = entity.solidAreaDefaultY;

                target[gp.currentMap][i].solidArea.x = target[gp.currentMap][i].solidAreaDefaultX;
                target[gp.currentMap][i].solidArea.y = target[gp.currentMap][i].solidAreaDefaultY;
            }
        }
        return index;
    }

    public int checkEntityInteraction(Entity entity, Entity[][] target) {
        int index = 999;

        for (int i = 0; i < target[gp.currentMap].length; i++) {
            if (target[gp.currentMap][i] != null) {

                // Get entity's solid area position
                int enLeftX = entity.worldX + entity.solidArea.x;
                int enRightX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
                int enTopY = entity.worldY + entity.solidArea.y;
                int enBottomY = entity.worldY + entity.solidArea.y + entity.solidArea.height;

                // Expand interaction area
                int interactRange = 10;
                Rectangle interactArea = new Rectangle(enLeftX - interactRange, enTopY - interactRange, 
                                                     entity.solidArea.width + interactRange * 2, 
                                                     entity.solidArea.height + interactRange * 2);

                // Get target's solid area position
                Rectangle targetArea = new Rectangle(target[gp.currentMap][i].worldX + target[gp.currentMap][i].solidArea.x,
                                                   target[gp.currentMap][i].worldY + target[gp.currentMap][i].solidArea.y,
                                                   target[gp.currentMap][i].solidArea.width,
                                                   target[gp.currentMap][i].solidArea.height);

                if (interactArea.intersects(targetArea)) {
                    if (target[gp.currentMap][i] != entity) {
                        index = i;
                        System.out.println("DEBUG: Interaction possible with " + target[gp.currentMap][i].name + " at index " + i);
                    }
                }
            }
        }
        return index;
    }

    public boolean checkPlayer(Entity entity) {

        boolean contactPlayer = false;

        // Get entity's solid area position
        entity.solidArea.x = entity.worldX + entity.solidArea.x;
        entity.solidArea.y = entity.worldY + entity.solidArea.y;

        // Get object's solid area position
        gp.player.solidArea.x = gp.player.worldX + gp.player.solidArea.x;
        gp.player.solidArea.y = gp.player.worldY + gp.player.solidArea.y;

        switch (entity.direction) {
            case "up":
                entity.solidArea.y -= entity.speed;
                break;
            case "down":
                entity.solidArea.y += entity.speed;
                break;
            case "left":
                entity.solidArea.x -= entity.speed;
                break;
            case "right":
                entity.solidArea.x += entity.speed;
                break;
        }
        if (entity.solidArea.intersects(gp.player.solidArea)) {
            entity.collisionOn = true;
            contactPlayer = true;
        }
        entity.solidArea.x = entity.solidAreaDefaultX;
        entity.solidArea.y = entity.solidAreaDefaultY;

        gp.player.solidArea.x = gp.player.solidAreaDefaultX;
        gp.player.solidArea.y = gp.player.solidAreaDefaultY;

        return contactPlayer;
    }
}
