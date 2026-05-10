package dreamhex;

import java.util.ArrayList;
import object.Potion;
import entity.Player;

public class Shop {
    
    public ArrayList<Potion> potionsForSale;
    public int money;
    
    public Shop() {
        potionsForSale = new ArrayList<>();
        money = 0;
    }
    
    public void addPotion(Potion potion) {
        potionsForSale.add(potion);
    }
    
    public boolean sellPotion(Potion potion, Player player) {
        if (potionsForSale.contains(potion)) {
            potionsForSale.remove(potion);
            money += potion.price;
            player.coin += potion.price;
            return true;
        }
        return false;
    }
    
    public ArrayList<Potion> getPotionsForSale() {
        return potionsForSale;
    }
}
