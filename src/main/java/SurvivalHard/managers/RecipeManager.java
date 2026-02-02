package SurvivalHard.managers;

import SurvivalHard.SurvivalHard;
import SurvivalHard.items.weapons.WeaponFactory;
import SurvivalHard.items.weapons.Weapon;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;

public class RecipeManager {
    private final SurvivalHard plugin;

    public RecipeManager(SurvivalHard plugin) {
        this.plugin = plugin;
    }

    public void registerCustomRecipes() {
        registerBoomerangRecipe();
    }

    private void registerBoomerangRecipe() {
        // Create the boomerang item
        Weapon boomerang = WeaponFactory.createBoomerang();
        ItemStack boomerangItem = boomerang.getItem();

        NamespacedKey boomerangKey1 = new NamespacedKey(plugin, "boomerang_diagonal1");
        ShapedRecipe boomerangRecipe1 = new ShapedRecipe(boomerangKey1, boomerangItem);
        boomerangRecipe1.shape("S  ", " S ", "  S");
        boomerangRecipe1.setIngredient('S', Material.STICK);
        plugin.getServer().addRecipe(boomerangRecipe1);

        NamespacedKey boomerangKey2 = new NamespacedKey(plugin, "boomerang_diagonal2");
        ShapedRecipe boomerangRecipe2 = new ShapedRecipe(boomerangKey2, boomerangItem);
        boomerangRecipe2.shape("  S", " S ", "S  ");
        boomerangRecipe2.setIngredient('S', Material.STICK);
        plugin.getServer().addRecipe(boomerangRecipe2);
    }
}