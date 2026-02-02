package SurvivalHard.items.tools;

import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.bukkit.ChatColor;
import java.util.List;
import java.util.ArrayList;
import SurvivalHard.SurvivalHard;

public class GrapplingHook {

    // Create a NamespacedKey for the tool type
    private final NamespacedKey TOOL_TYPE_KEY = new NamespacedKey(SurvivalHard.getInstance(), "tool_type");

    public ItemStack createGrapplingHook() {
        ItemStack item = new ItemStack(Material.IRON_PICKAXE);
        ItemMeta meta = item.getItemMeta();

        // Set display name
        meta.setDisplayName(ChatColor.AQUA + "Grappling Hook");

        // Create lore
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "A magical grappling hook that allows");
        lore.add(ChatColor.GRAY + "you to swing through the air with ease.");
        lore.add("");
        lore.add(ChatColor.YELLOW + "Right-click to grapple to blocks");
        lore.add("");
        lore.add(ChatColor.GOLD + "Range: " + ChatColor.GREEN + "20 blocks");
        lore.add(ChatColor.GOLD + "Cooldown: " + ChatColor.RED + "3 seconds");
        lore.add("");
        lore.add(ChatColor.DARK_PURPLE + "Special Tool");

        meta.setLore(lore);

        // Add metadata to identify this as a grappling hook tool
        meta.getPersistentDataContainer().set(TOOL_TYPE_KEY, PersistentDataType.STRING, "grappling_hook");

        item.setItemMeta(meta);
        return item;
    }

    public boolean isGrapplingHook(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            // Check if the item has grappling hook metadata
            return meta.getPersistentDataContainer().has(TOOL_TYPE_KEY, PersistentDataType.STRING) &&
                    "grappling_hook"
                            .equals(meta.getPersistentDataContainer().get(TOOL_TYPE_KEY, PersistentDataType.STRING));
        }
        return false;
    }

    public String getToolType(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            // Get the tool type from metadata
            return meta.getPersistentDataContainer().get(TOOL_TYPE_KEY, PersistentDataType.STRING);
        }
        return null;
    }
}
