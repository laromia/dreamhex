package main;

import java.util.Random;

import entity.NPC_Wizard;
import entity.NPC_Merchant;
import entity.Client;
import entity.MON_Shadow;
import object.OBJ_NightMoss;
import object.OBJ_CrystalShard;
import object.OBJ_Moonflower;
import object.OBJ_StarDust;
import object.OBJ_HealthPotion;
import object.OBJ_ManaPotion;
import tile_interactive.IT_DryTree;

public class AssetSetter {

    GamePanel gp;

    public AssetSetter(GamePanel gp) {
        this.gp = gp;
    }

    public void setObject() {
        int mapNum = 0;
        int i = 0;

        int[][] moon = new int[][] {
                { 25, 15 }, { 30, 18 }, { 24, 22 }, { 32, 25 }, { 18, 30 }
        };
        int[][] star = new int[][] {
                { 35, 20 }, { 28, 25 }, { 33, 14 }, { 20, 18 }, { 42, 28 }
        };
        int[][] moss = new int[][] {
                { 12, 38 }, { 14, 36 }, { 16, 34 }, { 38, 34 }, { 41, 33 }
        };
        int[][] shard = new int[][] {
                { 15, 12 }, { 40, 10 }, { 22, 35 }, { 45, 18 }, { 10, 28 }
        };

        for (int[] p : moon) {
            if (i >= gp.obj[mapNum].length) break;
            gp.obj[mapNum][i] = new OBJ_Moonflower(gp);
            placeOnWalkableTile(gp.obj[mapNum][i], mapNum, p[0], p[1]);
            i++;
        }

        for (int[] p : star) {
            if (i >= gp.obj[mapNum].length) break;
            gp.obj[mapNum][i] = new OBJ_StarDust(gp);
            placeOnWalkableTile(gp.obj[mapNum][i], mapNum, p[0], p[1]);
            i++;
        }

        for (int[] p : moss) {
            if (i >= gp.obj[mapNum].length) break;
            gp.obj[mapNum][i] = new OBJ_NightMoss(gp);
            placeOnWalkableTile(gp.obj[mapNum][i], mapNum, p[0], p[1]);
            i++;
        }

        for (int[] p : shard) {
            if (i >= gp.obj[mapNum].length) break;
            gp.obj[mapNum][i] = new OBJ_CrystalShard(gp);
            placeOnWalkableTile(gp.obj[mapNum][i], mapNum, p[0], p[1]);
            i++;
        }
        
        System.out.println("DEBUG: OBJECTS SPAWNED"
                + " | map=" + mapNum
                + " | count=" + i
                + " | isNight=" + (gp.timeManager != null && gp.timeManager.isNight));
    }

    public void setNPC() {
        int mapNum = 0;
        int i = 0;
        
        gp.npc[mapNum][i] = new NPC_Wizard(gp);
        placeOnWalkableTile(gp.npc[mapNum][i], mapNum, 22, 20);
        i++;
        
        gp.npc[mapNum][i] = new NPC_Wizard(gp);
        placeOnWalkableTile(gp.npc[mapNum][i], mapNum, 30, 22);
        i++;

        mapNum = 1;
        i = 0;

        gp.npc[mapNum][i] = new NPC_Merchant(gp);
        placeOnWalkableTile(gp.npc[mapNum][i], mapNum, 12, 9);
        i++;

        gp.npc[mapNum][i] = new Client(gp);
        placeOnWalkableTile(gp.npc[mapNum][i], mapNum, 10, 12);
        i++;

        gp.npc[mapNum][i] = new Client(gp);
        placeOnWalkableTile(gp.npc[mapNum][i], mapNum, 14, 12);
        i++;
    }

    public void setMonster() {
        int mapNum = 0;

        if (gp.timeManager == null || !gp.timeManager.isNight) {
            return;
        }

        Random r = new Random();
        int desired = 10;
        int spawned = 0;
        
        int playerCol = gp.player.worldX / gp.tileSize;
        int playerRow = gp.player.worldY / gp.tileSize;
        
        int attempts = 0;
        int maxAttempts = 500;
        
        while (spawned < desired && spawned < gp.monster[mapNum].length && attempts < maxAttempts) {
            attempts++;
            
            int col = r.nextInt(gp.maxWorldCol);
            int row = r.nextInt(gp.maxWorldRow);
            
            if (!isWalkableTile(mapNum, col, row)) continue;
            
            int manhattan = Math.abs(col - playerCol) + Math.abs(row - playerRow);
            if (manhattan < 10) continue;
            
            if (isOccupiedByMonster(mapNum, col, row)) continue;
            
            gp.monster[mapNum][spawned] = new MON_Shadow(gp);
            gp.monster[mapNum][spawned].worldX = gp.tileSize * col;
            gp.monster[mapNum][spawned].worldY = gp.tileSize * row;
            spawned++;
        }
        
        System.out.println("DEBUG: MONSTER SPAWN SUMMARY"
                + " | map=" + mapNum
                + " | count=" + spawned
                + " | attempts=" + attempts
                + " | isNight=" + gp.timeManager.isNight);
    }

    public void setInteractiveTile() {
        int mapNum = 0;

        int i = 0;

        gp.iTile[mapNum][i] = new IT_DryTree(gp, 27, 12);
        i++;
        gp.iTile[mapNum][i] = new IT_DryTree(gp, 28, 12);
        i++;
        gp.iTile[mapNum][i] = new IT_DryTree(gp, 29, 12);
        i++;
        gp.iTile[mapNum][i] = new IT_DryTree(gp, 30, 12);
        i++;
        gp.iTile[mapNum][i] = new IT_DryTree(gp, 32, 12);
        i++;
        gp.iTile[mapNum][i] = new IT_DryTree(gp, 33, 12);
        i++;
        gp.iTile[mapNum][i] = new IT_DryTree(gp, 18, 40);
        i++;
        gp.iTile[mapNum][i] = new IT_DryTree(gp, 17, 40);
        i++;
        gp.iTile[mapNum][i] = new IT_DryTree(gp, 16, 40);
        i++;
        gp.iTile[mapNum][i] = new IT_DryTree(gp, 15, 40);
        i++;
        gp.iTile[mapNum][i] = new IT_DryTree(gp, 14, 40);
        i++;
        gp.iTile[mapNum][i] = new IT_DryTree(gp, 13, 40);
        i++;
        gp.iTile[mapNum][i] = new IT_DryTree(gp, 12, 40);
        i++;
    }

    private void placeOnWalkableTile(entity.Entity entity, int mapNum, int col, int row) {
        int[] found = findNearestWalkableTile(mapNum, col, row, 8);
        entity.worldX = gp.tileSize * found[0];
        entity.worldY = gp.tileSize * found[1];
    }

    private int[] findNearestWalkableTile(int mapNum, int startCol, int startRow, int maxRadius) {
        int bestCol = clamp(startCol, 0, gp.maxWorldCol - 1);
        int bestRow = clamp(startRow, 0, gp.maxWorldRow - 1);

        for (int r = 0; r <= maxRadius; r++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dx = -r; dx <= r; dx++) {
                    int c = startCol + dx;
                    int rr = startRow + dy;
                    if (c < 0 || rr < 0 || c >= gp.maxWorldCol || rr >= gp.maxWorldRow) continue;
                    int tileNum = gp.tileM.mapTileNum[mapNum][c][rr];
                    if (tileNum < 0 || tileNum >= gp.tileM.tile.length) continue;
                    if (!gp.tileM.tile[tileNum].collision) {
                        return new int[] { c, rr };
                    }
                }
            }
        }

        return new int[] { bestCol, bestRow };
    }

    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private boolean isWalkableTile(int mapNum, int col, int row) {
        int tileNum = gp.tileM.mapTileNum[mapNum][col][row];
        if (tileNum < 0 || tileNum >= gp.tileM.tile.length) return false;
        return !gp.tileM.tile[tileNum].collision;
    }

    private boolean isOccupiedByMonster(int mapNum, int col, int row) {
        for (int i = 0; i < gp.monster[mapNum].length; i++) {
            if (gp.monster[mapNum][i] == null) continue;
            int mc = gp.monster[mapNum][i].worldX / gp.tileSize;
            int mr = gp.monster[mapNum][i].worldY / gp.tileSize;
            if (mc == col && mr == row) return true;
        }
        return false;
    }
}
