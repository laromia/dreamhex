package dreamhex;

import main.GamePanel;

public class TimeManager {
    
    GamePanel gp;
    
    public boolean isNight;
    public int dayCounter;
    public int timeCounter;
    public float nightBlend;
    private float nightBlendTarget;
    public final int NIGHT_DURATION = 1800; // 30 seconds at 60 FPS
    public final int DAY_DURATION = 900; // 15 seconds at 60 FPS
    
    public TimeManager(GamePanel gp) {
        this.gp = gp;
        isNight = true; // Start with night (exploration phase)
        dayCounter = 1;
        timeCounter = 0;
        nightBlend = 1f;
        nightBlendTarget = 1f;
    }
    
    public void update() {
        if (gp.gameState == gp.playState) {
            timeCounter++;
            
            if (timeCounter % 180 == 0) { // Log every 3 seconds
                System.out.println("DEBUG: CURRENT TIME = " + timeCounter + " (isNight=" + isNight + ")");
            }
            
            if (gp.debugMode && timeCounter % 300 == 0) {
                System.out.println("DEBUG: TimeCounter: " + timeCounter + "/" + (isNight ? NIGHT_DURATION : DAY_DURATION));
            }

            // Smoother transition
            nightBlend += (nightBlendTarget - nightBlend) * 0.005f;
            if (Math.abs(nightBlend - nightBlendTarget) < 0.001f) nightBlend = nightBlendTarget;

            if (isNight) {
                if (timeCounter >= NIGHT_DURATION) {
                    isNight = false;
                    nightBlendTarget = 0f;
                    timeCounter = 0;
                    System.out.println("DEBUG: Transitioning to DAY. Day: " + dayCounter);
                    gp.ui.addMessage("Le jour se lève ! Les clients arrivent à la boutique.");

                    // Transition logic handled by WorldManager
                    gp.worldManager.onDayStart();

                    gp.eHandler.teleport(1, 12, 13);
                }
            } else {
                if (timeCounter >= DAY_DURATION) {
                    isNight = true;
                    nightBlendTarget = 1f;
                    timeCounter = 0;
                    dayCounter++;
                    System.out.println("DEBUG: Transitioning to NIGHT. Day: " + dayCounter);
                    gp.ui.addMessage("La nuit tombe ! Il est temps d'aller explorer.");

                    // Transition logic handled by WorldManager
                    gp.worldManager.onNightStart();

                    gp.eHandler.teleport(0, 10, 39);
                }
            }
        }
    }
    
    public String getTimeOfDay() {
        return isNight ? "Nuit" : "Jour";
    }
    
    public int getDay() {
        return dayCounter;
    }
    
    public float getNightBlend() {
        return nightBlend;
    }
}
