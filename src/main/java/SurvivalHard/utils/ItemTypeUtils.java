package SurvivalHard.utils;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class ItemTypeUtils {
    public boolean isMeleeWeapon(ItemStack item) {
        if (item == null)
            return false;
        Material type = item.getType();
        return switch (type) {
            case DIAMOND_SWORD, IRON_SWORD, GOLDEN_SWORD, STONE_SWORD, WOODEN_SWORD, NETHERITE_SWORD,
                    DIAMOND_AXE, IRON_AXE, GOLDEN_AXE, STONE_AXE, WOODEN_AXE, NETHERITE_AXE,
                    TRIDENT, MACE ->
                true;
            default -> false;
        };
    }
    
    public boolean isRangedWeapon(ItemStack item) {
        if (item == null)
            return false;
        Material type = item.getType();
        return type == Material.BOW || type == Material.CROSSBOW;
    }
}
