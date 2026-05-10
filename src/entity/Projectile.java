package entity;

import main.GamePanel;

public class Projectile extends Entity {
    Entity user;

    public Projectile(GamePanel gp) {
        super(gp);
    }

    public void set(int worldX, int worldY, String direction, boolean alive, Entity user) {
        // Empty for DreamHex - no projectiles
    }

    public void update() {
        // Empty for DreamHex - no projectiles
    }

    public boolean haveResource(Entity user) {
        return false;
    }

    public void subtractResource(Entity user) {
        // Empty for DreamHex - no projectiles
    }
}
