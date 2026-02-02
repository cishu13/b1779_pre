package SurvivalHard.items.weapons;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;
import SurvivalHard.SurvivalHard;
import org.bukkit.Material;
import org.bukkit.persistence.PersistentDataContainer;

import java.util.Arrays;

public class Weapon {
    private final WeaponStats stats;

    public Weapon(WeaponStats stats) {
        this.stats = stats;
    }

    public ItemStack getItem() {
        ItemStack item = new ItemStack(stats.getMaterial());
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(getDisplayName());
            meta.setLore(Arrays.asList(getLore().split("\n")));

            /* === add persistent metadata so other classes can read it === */
            NamespacedKey DAMAGE_KEY = new NamespacedKey(SurvivalHard.getInstance(), "attack_damage");
            NamespacedKey SPEED_KEY = new NamespacedKey(SurvivalHard.getInstance(), "attack_speed");

            meta.getPersistentDataContainer().set(DAMAGE_KEY, PersistentDataType.DOUBLE, stats.getAttackDamage());
            meta.getPersistentDataContainer().set(SPEED_KEY, PersistentDataType.DOUBLE, stats.getAttackSpeed());
            /* ============================================================ */

            item.setItemMeta(meta);
        }

        return item;
    }

    public String getDisplayName() {
        return stats.getMaterialName() + " " + capitalize(stats.getWeaponType());
    }

    public String getDescription() {
        return stats.getMaterialName() + " weapon";
    }

    public String getLore() {
        return "§7A finely crafted " + stats.getMaterialName().toLowerCase() + " weapon\n" +
                "§7\n" +
                "§eAttack Damage: §f" + getAttackDamage() + "\n" +
                "§eAttack Speed: §f" + getAttackSpeed() + "\n" +
                "§7\n" +
                "§aBalanced and deadly";
    }

    public String getMaterial() {
        return stats.getMaterialName();
    }

    public double getAttackDamage() {
        return stats.getAttackDamage();
    }

    public double getAttackSpeed() {
        return stats.getAttackSpeed();
    }

    private String capitalize(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    public WeaponStats getStats() {
        return stats;
    }
}