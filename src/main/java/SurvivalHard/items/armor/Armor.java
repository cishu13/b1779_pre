package SurvivalHard.items.armor;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;
import SurvivalHard.SurvivalHard;
import org.bukkit.Material;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.entity.Player;

import java.util.Arrays;


public class Armor {
    private final ArmorStats stats;

    public Armor(ArmorStats stats) {
        this.stats = stats;
    }

    public ItemStack getItem() {
        ItemStack item = new ItemStack(stats.getMaterial());
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(getDisplayName());
            meta.setLore(Arrays.asList(getLore().split("\n")));

            /* === add persistent metadata so other classes can read it === */
            NamespacedKey ARMOR_KEY = new NamespacedKey(SurvivalHard.getInstance(), "armor_value");
            NamespacedKey TOUGHNESS_KEY = new NamespacedKey(SurvivalHard.getInstance(), "toughness_value");

            meta.getPersistentDataContainer().set(ARMOR_KEY, PersistentDataType.INTEGER, stats.getArmorValue());
            meta.getPersistentDataContainer().set(TOUGHNESS_KEY, PersistentDataType.INTEGER, stats.getToughness());
            /* ============================================================ */

            item.setItemMeta(meta);
        }

        return item;
    }

    public String getDisplayName() {
        return stats.getMaterialName() + " " + capitalize(stats.getPiece());
    }

    public String getDescription() {
        return stats.getMaterialName() + " armor";
    }

    public String getLore() {
        return "§7A carefully crafted piece of " + stats.getMaterialName().toLowerCase() + " armor\n" +
                "§7\n" +
                "§eArmor: §f" + getArmor() + "\n" +
                "§eToughness: §f" + getToughness() + "\n" +
                "§7\n" +
                "§aLightweight and flexible";
    }

    public String getMaterial() {
        return stats.getMaterialName();
    }

    public int getArmor() {
        return stats.getArmorValue();
    }

    public int getToughness() {
        return stats.getToughness();
    }

    private String capitalize(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    public ArmorStats getStats() {
        return stats;
    }
}
