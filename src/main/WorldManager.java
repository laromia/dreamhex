package main;

import dreamhex.TimeManager;

public class WorldManager {
    GamePanel gp;
    
    public WorldManager(GamePanel gp) {
        this.gp = gp;
    }
    
    public void onDayStart() {
        System.out.println("DEBUG: TRANSITION TO DAY");
        gp.aSetter.clearMonsters();
        gp.aSetter.spawnDayEntities();
    }
    
    public void onNightStart() {
        System.out.println("DEBUG: TRANSITION TO NIGHT");
        gp.aSetter.spawnNightEntities();
    }
    
    public void update() {
        // Handle periodic world events
    }
}
