package dreamhex;

import java.util.ArrayList;
import object.Potion;
import object.Ingredient;

public class Recipe {
    
    public String name;
    public ArrayList<Ingredient> ingredients;
    public Potion resultPotion;
    
    public Recipe(String name, ArrayList<Ingredient> ingredients, Potion resultPotion) {
        this.name = name;
        this.ingredients = ingredients;
        this.resultPotion = resultPotion;
    }
}
