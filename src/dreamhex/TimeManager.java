package dreamhex;

import main.GamePanel;

public class TimeManager {
    
    GamePanel gp;
    
    public boolean isNight;
    public int dayCounter;
    public int timeCounter;
    public float nightBlend;
    private float nightBlendTarget;
    public final int NIGHT_DURATION = 3600; // 1 minute at 60 FPS
    public final int DAY_DURATION = 3600;
    
    public TimeManager(GamePanel gp) {
        this.gp = gp;
        isNight = true; // Start with night (exploration phase)
        dayCounter = 1;
        timeCounter = 0;
        nightBlend = 1f;
        nightBlendTarget = 1f;
    }

    public void forceTimeState(boolean night) {
        isNight = night;
        nightBlendTarget = night ? 1f : 0f;
        nightBlend = nightBlendTarget;
        timeCounter = 0;
    }
    
    public void update() {
        timeCounter++;
        
        nightBlend += (nightBlendTarget - nightBlend) * 0.03f;
        if (nightBlend < 0f) nightBlend = 0f;
        if (nightBlend > 1f) nightBlend = 1f;
        
        if (isNight) {
            if (timeCounter >= NIGHT_DURATION) {
                isNight = false;
                nightBlendTarget = 0f;
                timeCounter = 0;
                gp.ui.addMessage("Le jour se lève! Il est temps de retourner à la boutique!");
                gp.rebuildWorld("DAY_START");
                gp.eHandler.teleport(1, 12, 13);
            }
        } else {
            if (timeCounter >= DAY_DURATION) {
                isNight = true;
                nightBlendTarget = 1f;
                timeCounter = 0;
                dayCounter++;
                gp.ui.addMessage("La nuit tombe! Il est temps d'aller explorer!");
                gp.rebuildWorld("NIGHT_START");
                gp.eHandler.teleport(0, 10, 39);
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
