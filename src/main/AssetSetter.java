package main;

import entity.NPC_Wizard;
import entity.NPC_Merchant;
import entity.Client;
import entity.MON_Shadow;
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

        // Add ingredients to the map (night exploration)
        gp.obj[mapNum][i] = new OBJ_Moonflower(gp);
        gp.obj[mapNum][i].worldX = gp.tileSize * 25;
        gp.obj[mapNum][i].worldY = gp.tileSize * 15;
        i++;

        gp.obj[mapNum][i] = new OBJ_Moonflower(gp);
        gp.obj[mapNum][i].worldX = gp.tileSize * 30;
        gp.obj[mapNum][i].worldY = gp.tileSize * 18;
        i++;

        gp.obj[mapNum][i] = new OBJ_StarDust(gp);
        gp.obj[mapNum][i].worldX = gp.tileSize * 35;
        gp.obj[mapNum][i].worldY = gp.tileSize * 20;
        i++;

        gp.obj[mapNum][i] = new OBJ_StarDust(gp);
        gp.obj[mapNum][i].worldX = gp.tileSize * 28;
        gp.obj[mapNum][i].worldY = gp.tileSize * 25;
        i++;
    }

    public void setNPC() {
        System.out.println("DEBUG: Spawning NPCs. Map 0 and Map 1.");
        
        // NPCs on Map 0 (World)
        int mapNum = 0;
        int i = 0;
        
        gp.npc[mapNum][i] = new NPC_Wizard(gp);
        gp.npc[mapNum][i].worldX = gp.tileSize * 22;
        gp.npc[mapNum][i].worldY = gp.tileSize * 20;
        gp.npc[mapNum][i].name = "Mage Errant";
        i++;

        gp.npc[mapNum][i] = new NPC_Wizard(gp);
        gp.npc[mapNum][i].worldX = gp.tileSize * 30;
        gp.npc[mapNum][i].worldY = gp.tileSize * 15;
        gp.npc[mapNum][i].name = "Villageois 1";
        i++;

        gp.npc[mapNum][i] = new NPC_Wizard(gp);
        gp.npc[mapNum][i].worldX = gp.tileSize * 15;
        gp.npc[mapNum][i].worldY = gp.tileSize * 35;
        gp.npc[mapNum][i].name = "Villageois 2";
        i++;

        gp.npc[mapNum][i] = new NPC_Wizard(gp);
        gp.npc[mapNum][i].worldX = gp.tileSize * 40;
        gp.npc[mapNum][i].worldY = gp.tileSize * 25;
        gp.npc[mapNum][i].name = "Villageois 3";
        i++;

        gp.npc[mapNum][i] = new NPC_Wizard(gp);
        gp.npc[mapNum][i].worldX = gp.tileSize * 10;
        gp.npc[mapNum][i].worldY = gp.tileSize * 10;
        gp.npc[mapNum][i].name = "Villageois 4";
        i++;

        gp.npc[mapNum][i] = new NPC_Wizard(gp);
        gp.npc[mapNum][i].worldX = gp.tileSize * 35;
        gp.npc[mapNum][i].worldY = gp.tileSize * 35;
        gp.npc[mapNum][i].name = "Villageois 5";
        i++;
        
        // NPCs on Map 1 (Shop/Interior)
        mapNum = 1;
        i = 0;
        
        gp.npc[mapNum][i] = new NPC_Merchant(gp);
        gp.npc[mapNum][i].worldX = gp.tileSize * 12;
        gp.npc[mapNum][i].worldY = gp.tileSize * 7;
        i++;
        
        gp.npc[mapNum][i] = new Client(gp);
        gp.npc[mapNum][i].worldX = gp.tileSize * 10;
        gp.npc[mapNum][i].worldY = gp.tileSize * 12;
        i++;
        
        gp.npc[mapNum][i] = new Client(gp);
        gp.npc[mapNum][i].worldX = gp.tileSize * 14;
        gp.npc[mapNum][i].worldY = gp.tileSize * 12;
        i++;

        gp.npc[mapNum][i] = new Client(gp);
        gp.npc[mapNum][i].worldX = gp.tileSize * 8;
        gp.npc[mapNum][i].worldY = gp.tileSize * 10;
        i++;
    }

    public void setMonster() {
        System.out.println("DEBUG: Spawning monsters on map 0");
        int mapNum = 0;
        int i = 0;
        
        // Spawn closer to player (who is at 23, 21)
        gp.monster[mapNum][i] = new MON_Shadow(gp);
        gp.monster[mapNum][i].worldX = gp.tileSize * 25;
        gp.monster[mapNum][i].worldY = gp.tileSize * 23;
        gp.monster[mapNum][i].name = "Ombre " + i;
        System.out.println("DEBUG: Monster " + i + " [" + gp.monster[mapNum][i].name + "] spawned at " + gp.monster[mapNum][i].worldX + "," + gp.monster[mapNum][i].worldY);
        i++;
        
        gp.monster[mapNum][i] = new MON_Shadow(gp);
        gp.monster[mapNum][i].worldX = gp.tileSize * 21;
        gp.monster[mapNum][i].worldY = gp.tileSize * 19;
        gp.monster[mapNum][i].name = "Ombre " + i;
        System.out.println("DEBUG: Monster " + i + " [" + gp.monster[mapNum][i].name + "] spawned at " + gp.monster[mapNum][i].worldX + "," + gp.monster[mapNum][i].worldY);
        i++;

        gp.monster[mapNum][i] = new MON_Shadow(gp);
        gp.monster[mapNum][i].worldX = gp.tileSize * 35;
        gp.monster[mapNum][i].worldY = gp.tileSize * 15;
        gp.monster[mapNum][i].name = "Ombre " + i;
        i++;

        gp.monster[mapNum][i] = new MON_Shadow(gp);
        gp.monster[mapNum][i].worldX = gp.tileSize * 10;
        gp.monster[mapNum][i].worldY = gp.tileSize * 30;
        gp.monster[mapNum][i].name = "Ombre " + i;
        i++;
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

    public void spawnDayEntities() {
        setNPC();
    }

    public void spawnNightEntities() {
        setObject();
        setMonster();
    }

    public void clearMonsters() {
        for (int i = 0; i < gp.monster[gp.currentMap].length; i++) {
            gp.monster[gp.currentMap][i] = null;
        }
    }
}
