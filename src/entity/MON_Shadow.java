package entity;

import java.awt.Rectangle;

import main.GamePanel;

public class MON_Shadow extends Entity {
    
    private boolean chasing;
    private final int detectRangeTiles = 6;
    private final int loseRangeTiles = 9;
    
    public MON_Shadow(GamePanel gp) {
        super(gp);
        
        type = type_monster;
        name = "Ombre";
        direction = "down";
        defaultSpeed = 1;
        speed = defaultSpeed;
        attack = 2;
        
        solidArea = new Rectangle(8, 12, 32, 34);
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        chasing = false;
        
        getImage();
    }
    
    private void getImage() {
        down1 = setup("/res/monster/greenslime_down_1", gp.tileSize, gp.tileSize);
        down2 = setup("/res/monster/greenslime_down_2", gp.tileSize, gp.tileSize);
        up1 = down1;
        up2 = down2;
        left1 = down1;
        left2 = down2;
        right1 = down1;
        right2 = down2;
    }
    
    @Override
    public void setAction() {
        int dx = gp.player.worldX - worldX;
        int dy = gp.player.worldY - worldY;
        int dist = Math.abs(dx) + Math.abs(dy);
        
        int detect = gp.tileSize * detectRangeTiles;
        int lose = gp.tileSize * loseRangeTiles;
        
        if (!chasing && dist <= detect) {
            chasing = true;
        } else if (chasing && dist >= lose) {
            chasing = false;
        }
        
        if (chasing) {
            speed = 2;
            boolean horizontalFirst = Math.abs(dx) >= Math.abs(dy);
            if (horizontalFirst) {
                direction = dx > 0 ? "right" : "left";
                if (collisionOn) {
                    direction = dy > 0 ? "down" : "up";
                }
            } else {
                direction = dy > 0 ? "down" : "up";
                if (collisionOn) {
                    direction = dx > 0 ? "right" : "left";
                }
            }
        } else {
            speed = defaultSpeed;
            wander(90, 55, 25, 80);
        }
    }
}
