package SurvivalHard.managers;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import java.util.Map;
import SurvivalHard.effects.Effect;
import SurvivalHard.effects.WarriorsStew;

import SurvivalHard.managers.ConsumableManager;
import SurvivalHard.SurvivalHard;
import SurvivalHard.constants.SkillBonuses;

public class StatManager {
    private final SkillManager skillManager;
    private final SkillBonuses skillBonuses;
    private final ConsumableManager effectManager;

    public StatManager(SkillManager skillManager, SkillBonuses skillBonuses, ConsumableManager effectManager) {
        this.skillManager = skillManager;
        this.skillBonuses = skillBonuses;
        this.effectManager = effectManager;
    }

    public double getTotalDefense(Player player) {
        ItemStack[] armorContents = player.getInventory().getArmorContents();
        double totalArmor = 0.0;

        NamespacedKey ARMOR_KEY = new NamespacedKey(SurvivalHard.getInstance(), "armor_value");

        for (ItemStack item : armorContents) {
            if (item == null || item.getType() == Material.AIR)
                continue;

            ItemMeta meta = item.getItemMeta();
            if (meta == null)
                continue;

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            if (pdc.has(ARMOR_KEY, PersistentDataType.INTEGER)) {
                totalArmor += pdc.get(ARMOR_KEY, PersistentDataType.INTEGER);
            }
        }

        return totalArmor;
    }

    public double getTotalToughness(Player player) {
        ItemStack[] armorContents = player.getInventory().getArmorContents();
        double totalToughness = 0.0;

        NamespacedKey TOUGHNESS_KEY = new NamespacedKey(SurvivalHard.getInstance(), "toughness_value");

        for (ItemStack item : armorContents) {
            if (item == null || item.getType() == Material.AIR)
                continue;

            ItemMeta meta = item.getItemMeta();
            if (meta == null)
                continue;

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            if (pdc.has(TOUGHNESS_KEY, PersistentDataType.INTEGER)) {
                totalToughness += pdc.get(TOUGHNESS_KEY, PersistentDataType.INTEGER);
            }
        }

        return totalToughness;
    }

    public double getTotalStrength(Player player) {
        double totalStrength = 0.0;
        NamespacedKey STRENGTH_KEY = new NamespacedKey(SurvivalHard.getInstance(), "strength_value");
        ItemStack weapon = player.getInventory().getItemInMainHand();
        ItemMeta meta = weapon.getItemMeta();

        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            if (pdc.has(STRENGTH_KEY, PersistentDataType.INTEGER)) {
                totalStrength += pdc.get(STRENGTH_KEY, PersistentDataType.INTEGER);
            }
        }

        int level = skillManager.getSkillLevel(player, SkillManager.COMBAT);
        totalStrength += skillBonuses.getCombatDamageBonus(level);
        return totalStrength;
    }

    public double getTotalCritChance(Player player) {
        double totalCritChance = 0.0;
        NamespacedKey CRIT_CHANCE_KEY = new NamespacedKey(SurvivalHard.getInstance(), "crit_chance_value");
        ItemStack weapon = player.getInventory().getItemInMainHand();
        ItemMeta meta = weapon.getItemMeta();

        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            if (pdc.has(CRIT_CHANCE_KEY, PersistentDataType.DOUBLE)) {
                totalCritChance += pdc.get(CRIT_CHANCE_KEY, PersistentDataType.DOUBLE);
            }
        }

        int level = skillManager.getSkillLevel(player, SkillManager.COMBAT);
        totalCritChance += skillBonuses.getCombatCritChance(level);
        return totalCritChance;
    }

    public double getTotalCritDamage(Player player) {
        double totalCritDamage = 0.0;
        NamespacedKey CRIT_DAMAGE_KEY = new NamespacedKey(SurvivalHard.getInstance(), "crit_damage_value");
        ItemStack weapon = player.getInventory().getItemInMainHand();
        ItemMeta meta = weapon.getItemMeta();

        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            if (pdc.has(CRIT_DAMAGE_KEY, PersistentDataType.DOUBLE)) {
                totalCritDamage += pdc.get(CRIT_DAMAGE_KEY, PersistentDataType.DOUBLE);
            }
        }

        int level = skillManager.getSkillLevel(player, SkillManager.COMBAT);
        totalCritDamage += skillBonuses.getCriticalDamageMultiplier(level);
        return totalCritDamage;
    }

    public double getTotalDamageMultiplier(Player player) {
        double totalDamageMultiplier = 1.0;
        // Apply consumable effects
        if (player != null) {
            Map<String, Effect> effects = effectManager.getPlayerEffects(player);
            for (Effect effect : effects.values()) {
                if (effect instanceof WarriorsStew) {
                    WarriorsStew warriorsStew = (WarriorsStew) effect;
                    totalDamageMultiplier += warriorsStew.getDamageMultiplier();
                }
            }
        }

        int level = skillManager.getSkillLevel(player, SkillManager.COMBAT);
        totalDamageMultiplier += skillBonuses.getCombatDamageBonus(level);
        return totalDamageMultiplier;
    }
}