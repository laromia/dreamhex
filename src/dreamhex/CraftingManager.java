package dreamhex;

import java.util.ArrayList;
import object.Potion;
import object.Ingredient;
import object.OBJ_HealthPotion;
import object.OBJ_ManaPotion;
import object.OBJ_Moonflower;
import object.OBJ_StarDust;
import entity.Player;
import main.GamePanel;

public class CraftingManager {
    
    GamePanel gp;
    public ArrayList<Recipe> recipes;
    
    public CraftingManager(GamePanel gp) {
        this.gp = gp;
        recipes = new ArrayList<>();
        initializeRecipes();
    }
    
    private void initializeRecipes() {
        ArrayList<Ingredient> healthIngredients = new ArrayList<>();
        healthIngredients.add(new OBJ_Moonflower(gp));
        recipes.add(new Recipe("Potion de Santé", healthIngredients, new OBJ_HealthPotion(gp)));

        ArrayList<Ingredient> manaIngredients = new ArrayList<>();
        manaIngredients.add(new OBJ_StarDust(gp));
        recipes.add(new Recipe("Potion de Mana", manaIngredients, new OBJ_ManaPotion(gp)));
    }
    
    public boolean canCraft(Recipe recipe, Player player) {
        for (Ingredient ingredient : recipe.ingredients) {
            if (!hasIngredient(ingredient, player)) {
                return false;
            }
        }
        return true;
    }
    
    private boolean hasIngredient(Ingredient ingredient, Player player) {
        for (Object item : player.inventory) {
            if (item instanceof Ingredient) {
                Ingredient invIngredient = (Ingredient) item;
                if (invIngredient.name.equals(ingredient.name)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public boolean craft(Recipe recipe, Player player) {
        if (canCraft(recipe, player)) {
            for (Ingredient ingredient : recipe.ingredients) {
                removeIngredient(ingredient, player);
            }
            
            player.inventory.add(recipe.resultPotion);
            gp.ui.addMessage("Vous avez fabriqué " + recipe.resultPotion.name + "!");
            return true;
        } else {
            gp.ui.addMessage("Vous n'avez pas les ingrédients nécessaires!");
            return false;
        }
    }
    
    private void removeIngredient(Ingredient ingredient, Player player) {
        for (int i = 0; i < player.inventory.size(); i++) {
            Object item = player.inventory.get(i);
            if (item instanceof Ingredient) {
                Ingredient invIngredient = (Ingredient) item;
                if (invIngredient.name.equals(ingredient.name)) {
                    player.inventory.remove(i);
                    break;
                }
            }
        }
    }
    
    public ArrayList<Recipe> getAvailableRecipes(Player player) {
        ArrayList<Recipe> available = new ArrayList<>();
        for (Recipe recipe : recipes) {
            if (canCraft(recipe, player)) {
                available.add(recipe);
            }
        }
        return available;
    }
}
