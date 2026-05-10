package dreamhex;

import object.Potion;

public class Order {
    public Potion requestedPotion;
    public int reward;
    public boolean isCompleted;

    public Order(Potion requestedPotion, int reward) {
        this.requestedPotion = requestedPotion;
        this.reward = reward;
        this.isCompleted = false;
    }

    public boolean isCompleted(Potion potion) {
        return potion != null && potion.name.equals(requestedPotion.name);
    }
}
