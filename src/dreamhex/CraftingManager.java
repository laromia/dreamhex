package dreamhex;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import object.Potion;
import object.Ingredient;
import object.OBJ_HealthPotion;
import object.OBJ_ManaPotion;
import object.OBJ_ElixirCrepuscule;
import object.OBJ_PotionFortune;
import object.OBJ_Moonflower;
import object.OBJ_StarDust;
import object.OBJ_NightMoss;
import object.OBJ_CrystalShard;
import entity.Player;
import entity.Entity;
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

        ArrayList<Ingredient> twilightIngredients = new ArrayList<>();
        twilightIngredients.add(new OBJ_Moonflower(gp));
        twilightIngredients.add(new OBJ_StarDust(gp));
        recipes.add(new Recipe("Élixir du Crépuscule", twilightIngredients, new OBJ_ElixirCrepuscule(gp)));

        ArrayList<Ingredient> fortuneIngredients = new ArrayList<>();
        fortuneIngredients.add(new OBJ_CrystalShard(gp));
        fortuneIngredients.add(new OBJ_StarDust(gp));
        recipes.add(new Recipe("Potion de Fortune", fortuneIngredients, new OBJ_PotionFortune(gp)));

        ArrayList<Ingredient> strongHealth = new ArrayList<>();
        strongHealth.add(new OBJ_Moonflower(gp));
        strongHealth.add(new OBJ_Moonflower(gp));
        recipes.add(new Recipe("Potion de Santé (forte)", strongHealth, new OBJ_HealthPotion(gp)));

        ArrayList<Ingredient> shadowMana = new ArrayList<>();
        shadowMana.add(new OBJ_NightMoss(gp));
        shadowMana.add(new OBJ_StarDust(gp));
        recipes.add(new Recipe("Potion de Mana (ombre)", shadowMana, new OBJ_ManaPotion(gp)));
    }
    
    public boolean canCraft(Recipe recipe, Player player) {
        Map<Class<? extends Ingredient>, Integer> inv = getInventoryIngredientCounts(player);
        Map<Class<? extends Ingredient>, Integer> req = getRecipeIngredientCounts(recipe);
        for (Map.Entry<Class<? extends Ingredient>, Integer> e : req.entrySet()) {
            if (inv.getOrDefault(e.getKey(), 0) < e.getValue()) return false;
        }
        return true;
    }
    
    private Map<Class<? extends Ingredient>, Integer> getInventoryIngredientCounts(Player player) {
        Map<Class<? extends Ingredient>, Integer> counts = new HashMap<>();
        for (Entity item : player.inventory) {
            if (item instanceof Ingredient) {
                Ingredient ing = (Ingredient) item;
                counts.put(ing.getClass(), counts.getOrDefault(ing.getClass(), 0) + 1);
            }
        }
        return counts;
    }
    
    private Map<Class<? extends Ingredient>, Integer> getRecipeIngredientCounts(Recipe recipe) {
        Map<Class<? extends Ingredient>, Integer> counts = new HashMap<>();
        for (Ingredient ing : recipe.ingredients) {
            counts.put(ing.getClass(), counts.getOrDefault(ing.getClass(), 0) + 1);
        }
        return counts;
    }
    
    public boolean craft(Recipe recipe, Player player) {
        if (canCraft(recipe, player)) {
            Map<Class<? extends Ingredient>, Integer> req = getRecipeIngredientCounts(recipe);
            for (Map.Entry<Class<? extends Ingredient>, Integer> e : req.entrySet()) {
                removeIngredientsOfClass(e.getKey(), e.getValue(), player);
            }
            
            player.inventory.add(recipe.resultPotion);
            gp.ui.addMessage("Vous avez fabriqué " + recipe.resultPotion.name + "!");
            return true;
        } else {
            gp.ui.addMessage("Vous n'avez pas les ingrédients nécessaires!");
            return false;
        }
    }
    
    private void removeIngredientsOfClass(Class<? extends Ingredient> cls, int count, Player player) {
        int removed = 0;
        for (int i = player.inventory.size() - 1; i >= 0 && removed < count; i--) {
            Entity item = player.inventory.get(i);
            if (item != null && item.getClass() == cls) {
                player.inventory.remove(i);
                removed++;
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
