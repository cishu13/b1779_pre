package SurvivalHard.items.consumables;

import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;

import org.bukkit.ChatColor;
import java.util.List;
import java.util.ArrayList;

import SurvivalHard.effects.Effect;
import SurvivalHard.effects.WarriorsStew;
import SurvivalHard.SurvivalHard;

public class Consumables {
    private final double WARRIORS_STEW_DAMAGE_MULTIPLIER = 2;
    private final double WARRIORS_STEW_VULNERABILITY_MULTIPLIER = 1.25;
    private final long WARRIORS_STEW_DURATION = 600;

    // Create a NamespacedKey for the consumable type
    private final NamespacedKey CONSUMABLE_TYPE_KEY = new NamespacedKey(SurvivalHard.getInstance(), "consumable_type");

    public ArrayList<String> getAllNames() {
        ArrayList<String> names = new ArrayList<>();
        names.add("WarriorsStew");
        // Add more consumables here
        return names;
    }

    public ItemStack getConsumableItem(String name) {
        switch (name) {
            case "WarriorsStew":
                ItemStack item = new ItemStack(Material.MUSHROOM_STEW);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(ChatColor.RED + "Warrior's Stew");
                List<String> lore = new ArrayList<>();
                lore.add(ChatColor.GRAY + "Increases damage dealt by "
                        + (int) ((WARRIORS_STEW_DAMAGE_MULTIPLIER - 1) * 100) + "%");
                lore.add(ChatColor.GRAY + "but also increases damage received by "
                        + (int) ((WARRIORS_STEW_VULNERABILITY_MULTIPLIER - 1) * 100) + "%");
                lore.add(ChatColor.GRAY + "Duration: " + WARRIORS_STEW_DURATION / 20 + " seconds");
                meta.setLore(lore);

                // Add metadata to identify this as a consumable
                meta.getPersistentDataContainer().set(CONSUMABLE_TYPE_KEY, PersistentDataType.STRING, "WarriorsStew");

                item.setItemMeta(meta);
                return item;
            // Add more consumables here
            default:
                return null;
        }
    }

    public Effect getEffect(String name) {
        switch (name) {
            case "WarriorsStew":
                return new WarriorsStew(WARRIORS_STEW_DURATION, WARRIORS_STEW_DAMAGE_MULTIPLIER,
                        WARRIORS_STEW_VULNERABILITY_MULTIPLIER, this);
            default:
                return null;
        }
    }

    public String getEffectName(String name) {
        switch (name) {
            case "WarriorsStew":
                return "Warrior's Stew";
            default:
                return null;
        }
    }

    public boolean isConsumable(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            // Check if the item has consumable metadata
            return meta.getPersistentDataContainer().has(CONSUMABLE_TYPE_KEY, PersistentDataType.STRING);
        }
        return false;
    }

    public String getConsumableType(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            // Get the consumable type from metadata
            return meta.getPersistentDataContainer().get(CONSUMABLE_TYPE_KEY, PersistentDataType.STRING);
        }
        return null;
    }
}