package SurvivalHard.utils;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.ChatColor;
import org.bukkit.Bukkit;

import SurvivalHard.SurvivalHard;
import SurvivalHard.managers.SkillManager;
import SurvivalHard.constants.SkillBonuses;

public class InventoryUtils {
    private final SurvivalHard plugin;
    private final ChatUtils chatUtils;
    private final SkillManager skillManager;
    private final SkillBonuses skillBonuses;

    public InventoryUtils(SurvivalHard plugin, ChatUtils chatUtils, SkillManager skillManager, SkillBonuses skillBonuses) {
        this.plugin = plugin;
        this.chatUtils = chatUtils;
        this.skillManager = skillManager;
        this.skillBonuses = skillBonuses;
    }


    public void updateDifficultyDisplay(Inventory inventory) {
        int currentLevel = plugin.getDifficultyManager().getDifficultyLevel();

        // Update the difficulty display in the fourth row of the display
        for (int i = 1; i < 8; i++) {
            Material material = (i <= currentLevel) ? Material.RED_WOOL : Material.LIME_WOOL;
            String name = chatUtils.getDifficultyName(i);

            ChatColor color = chatUtils.getDifficultyColor(i);

            String status = (i == currentLevel) ? ChatColor.GREEN + "ACTIVE" : ChatColor.RED + "INACTIVE";

            ItemStack difficultyItem = new ItemStack(material);
            ItemMeta meta = difficultyItem.getItemMeta();
            meta.setDisplayName(color + "" + (i >= 6 ? ChatColor.BOLD : "") + "Difficulty: " + name);
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Level: " + i,
                    status,
                    ChatColor.YELLOW + "Click to set difficulty"));
            difficultyItem.setItemMeta(meta);

            inventory.setItem(27 + i, difficultyItem);
        }
    }

    public List<String> getBenefitsLore(Player player, String skillName, int level) {
        List<String> benefitsLore = new ArrayList<>();

        // Show the appropriate bonus based on skill type
        switch (skillName) {
            case "Combat":
                double damageBonus = skillBonuses.getCombatDamageBonus(level) - 1.0;
                double critChance = skillBonuses.getCombatCritChance(level);
                
                benefitsLore.add(ChatColor.YELLOW + "Damage Bonus: " + ChatColor.GREEN + "+" + 
                                String.format("%.0f", damageBonus * 100) + "%");
                benefitsLore.add(ChatColor.YELLOW + "Crit Chance: " + ChatColor.GREEN + 
                                String.format("%.0f", critChance * 100) + "%");
                
                // Add chain sweep bonus information if applicable
                if (skillBonuses.hasChainSweep(level)) {
                    double chainMultiplier = skillBonuses.getChainSweepDamageMultiplier(level);
                    double chainRange = skillBonuses.getChainSweepRange(level);
                    int chainTargets = skillBonuses.getChainSweepMaxTargets(level);
                    
                    benefitsLore.add(ChatColor.GOLD + "Chain Attack:");
                    benefitsLore.add(ChatColor.YELLOW + "  Damage: " + ChatColor.GREEN + "+" + 
                                    String.format("%.0f", chainMultiplier * 100) + "%" + 
                                    ChatColor.YELLOW + " of original");
                    benefitsLore.add(ChatColor.YELLOW + "  Range: " + ChatColor.GREEN + 
                                    String.format("%.1f", chainRange) + " blocks");
                    benefitsLore.add(ChatColor.YELLOW + "  Targets: " + ChatColor.GREEN + chainTargets);
                }
                
                
                // Add rapid fire bonus information if applicable
                if (skillBonuses.hasRapidFire(level)) {
                    int rapidFireArrows = skillBonuses.getRapidFireArrows();
                    double rapidFireDamage = skillBonuses.getRapidFireDamageMultiplier();
                    double aoeRange = skillBonuses.getAoERange();
                    double cooldown = skillBonuses.getRapidFireCooldown() / 1000;
                    
                    benefitsLore.add(ChatColor.GOLD + "Rapid Fire (Sneak + Bow):");
                    benefitsLore.add(ChatColor.YELLOW + "  Arrows: " + ChatColor.GREEN + rapidFireArrows + 
                                    ChatColor.YELLOW + " homing arrows");
                    benefitsLore.add(ChatColor.YELLOW + "  Damage: " + ChatColor.GREEN + 
                                    String.format("%.0f", rapidFireDamage * 100) + "%" + 
                                    ChatColor.YELLOW + " per arrow");
                    benefitsLore.add(ChatColor.YELLOW + "  AoE Range: " + ChatColor.GREEN + 
                                    String.format("%.1f", aoeRange) + " blocks");
                    benefitsLore.add(ChatColor.YELLOW + "  Cooldown: " + ChatColor.RED + cooldown + " seconds");
                }
                   
                // Add shockwave bonus information if applicable (melee ability)
                if (skillBonuses.hasShockwave(level)) {
                    double baseDamage = skillBonuses.getShockwaveBaseDamage();
                    double percentDamage = skillBonuses.getShockwavePercentDamage();
                    double range = skillBonuses.getShockwaveRange();
                    double cooldown = skillBonuses.getShockwaveCooldown() / 1000;
                    
                    benefitsLore.add(ChatColor.GOLD + "Shockwave (Sneak + Melee):");
                    benefitsLore.add(ChatColor.YELLOW + "  Damage: " + ChatColor.GREEN + baseDamage + 
                                    ChatColor.YELLOW + " + " + ChatColor.GREEN + 
                                    String.format("%.0f", percentDamage * 100) + "%" + 
                                    ChatColor.YELLOW + " of max health");
                    benefitsLore.add(ChatColor.YELLOW + "  Range: " + ChatColor.GREEN + 
                                    String.format("%.1f", range) + " blocks");
                    benefitsLore.add(ChatColor.YELLOW + "  Cooldown: " + ChatColor.RED + cooldown + " seconds");
                }
                break;
            case "Mining":
                benefitsLore.add(ChatColor.YELLOW + "Extra Drops: " + ChatColor.GREEN + "+" + skillBonuses.getMiningBonus(level));
                if (level >= 25) {
                    benefitsLore.add(ChatColor.GOLD + "Vein Mining: " + ChatColor.GREEN + "Enabled (auto-break connected ores)");
                }
                break;
            case "Farming":
                benefitsLore.add(ChatColor.YELLOW + "Extra Crops: " + ChatColor.GREEN + "+"
                        + skillBonuses.getFarmingBonus(level));
                break;
            case "Tree-Farming":
                benefitsLore.add(ChatColor.YELLOW + "Extra Logs: " + ChatColor.GREEN + "+" + skillBonuses.getTreeFarmingBonus(level));
                if (level >= 25) {
                    benefitsLore.add(ChatColor.GOLD + "Vein Mining: " + ChatColor.GREEN + "Enabled (auto-break connected logs)");
                }
                break;
            case "Enchanting":
                benefitsLore.add(ChatColor.YELLOW + "Enchanting Bonus: " + ChatColor.GREEN + "+"
                        + skillBonuses.getEnchantingBonus(level) + " levels");
                break;
            case "Fishing":
                benefitsLore.add(ChatColor.YELLOW + "Luck Bonus: " + ChatColor.GREEN + "+"
                        + skillBonuses.getFishingLuckBonus(level));
                break;
            case "Brewing":
                benefitsLore.add(ChatColor.YELLOW + "Duration Bonus: " + ChatColor.GREEN + "+"
                        + String.format("%.0f", (skillBonuses.getBrewingDurationBonus(level) - 1.0) * 100) + "%");
                int potencyBonus = skillBonuses.getBrewingPotencyBonus(level);
                if (potencyBonus > 0) {
                    benefitsLore.add(ChatColor.YELLOW + "Potency Bonus: " + ChatColor.GREEN + "+" + potencyBonus
                            + " level" + (potencyBonus > 1 ? "s" : ""));
                }
                break;
            default:
                benefitsLore.add(ChatColor.YELLOW + "Current Bonus: " + ChatColor.GREEN
                        + (int) Math.ceil(skillManager.getSkillLevel(player, skillName) * 0.5));
        }
        return benefitsLore;
    }

    public void skillDetailDisplay(Player player, String skillName) {
        Inventory inventory = Bukkit.createInventory(null, 27, ChatColor.DARK_RED + skillName + " Skill Details");
        int level = skillManager.getSkillLevel(player, skillName);
        long xp = skillManager.getCurrentSkillXP(player, skillName);
        long xpForNextLevel = skillManager.getXpForNextLevel(level);

        // Fill background with black stained glass panes
        ItemStack background = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta backgroundMeta = background.getItemMeta();
        backgroundMeta.setDisplayName(" ");
        background.setItemMeta(backgroundMeta);

        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, background);
        }

        // Add skill info item in the top middle
        Material skillMaterial = skillManager.getSkillMaterial(skillName);
        ItemStack skillItem = new ItemStack(skillMaterial);
        ItemMeta skillMeta = skillItem.getItemMeta();
        skillMeta.setDisplayName(ChatColor.AQUA + skillName + " Skill");

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.YELLOW + skillName + " Level: " + ChatColor.GREEN + level + "/" + 50);
        // Update display to not show xp if level is 50
        if (level < 50) {
            lore.add(ChatColor.YELLOW + "Total xp: " + ChatColor.GREEN + xp);
        }

        skillMeta.setLore(lore);
        skillItem.setItemMeta(skillMeta);
        inventory.setItem(4, skillItem);

        int leftmostLevel = Math.min(Math.max(1, level - 1), 46);
        int rightmostLevel = Math.min(Math.max(5, level + 3), 50);

        for (int i = leftmostLevel; i <= rightmostLevel; i++) {
            Material material;
            String color;
            List<String> progressLore = new ArrayList<>();
            if (i <= level) {
                material = Material.LIME_WOOL;
                color = ChatColor.GREEN.toString();
                progressLore.add(ChatColor.GREEN + "Completed" + " ✔");
            } else if (i == level + 1) {
                material = Material.YELLOW_WOOL;
                color = ChatColor.AQUA.toString();
                progressLore.add(ChatColor.GOLD + "In progress ...");
                progressLore.add(ChatColor.YELLOW + "XP: " + ChatColor.GREEN + xp + "/" + xpForNextLevel);
                progressLore.add(ChatColor.YELLOW + "Progress: " + getProgressBar(xp, xpForNextLevel));
                progressLore.addAll(getBenefitsLore(player, skillName, i));
            } else {
                material = Material.RED_WOOL;
                color = ChatColor.RED.toString();
                progressLore.add(ChatColor.RED + "Not Completed" + " ✖");
                progressLore.add(ChatColor.RED + "Progress: "
                        + getProgressBar(xp, skillManager.getXpForNextLevel(i)));
                progressLore.addAll(getBenefitsLore(player, skillName, i));
            }

            ItemStack levelItem = new ItemStack(material);
            ItemMeta levelMeta = levelItem.getItemMeta();
            levelMeta.setDisplayName(color + "Level " + i);
            levelMeta.setLore(progressLore);
            levelItem.setItemMeta(levelMeta);
            inventory.setItem(i - leftmostLevel + 11, levelItem);
        }

        // Add skill benefits item
        ItemStack benefits = new ItemStack(Material.GOLD_INGOT);

        List<String> benefitsLore = getBenefitsLore(player, skillName, level);

        ItemMeta benefitsMeta = benefits.getItemMeta();
        benefitsMeta.setDisplayName(ChatColor.GOLD + "Skill Benefits");
        benefitsMeta.setLore(benefitsLore);
        benefits.setItemMeta(benefitsMeta);
        inventory.setItem(18, benefits);

        // Add back button
        ItemStack backButton = new ItemStack(Material.ARROW);
        ItemMeta backMeta = backButton.getItemMeta();
        backMeta.setDisplayName(ChatColor.RED + "Back to Skills Menu");
        backButton.setItemMeta(backMeta);
        inventory.setItem(26, backButton);

        player.openInventory(inventory);
    }

    
    public String getProgressBar(long current, long max) {
        int bars = 20; // Number of bars in the progress indicator
        int progress = (int) Math.ceil((double) current / max * bars);

        StringBuilder bar = new StringBuilder(ChatColor.GREEN.toString());
        for (int i = 0; i < bars; i++) {
            if (i == progress) {
                bar.append(ChatColor.RED);
            }
            bar.append("■");
        }

        return bar.toString() + ChatColor.YELLOW + " " + (int) (((double) current / max) * 100) + "%";
    }

    public void openSkillsUI(Player player) {
        // Create a chest inventory with 4 rows (36 slots)
        Inventory inventory = Bukkit.createInventory(null, 36, ChatColor.DARK_RED + "Skills & Difficulty");

        // Fill background with black stained glass panes
        ItemStack background = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta backgroundMeta = background.getItemMeta();
        backgroundMeta.setDisplayName(" ");
        background.setItemMeta(backgroundMeta);

        for (int i = 0; i < 36; i++) {
            inventory.setItem(i, background);
        }

        // Add skill items in the second row (slots 9-17)
        addSkillItem(inventory, 10, Material.IRON_SWORD, "Combat", "Increase your combat abilities", player);
        addSkillItem(inventory, 11, Material.WHEAT, "Farming", "Grow crops more efficiently", player);
        addSkillItem(inventory, 12, Material.OAK_LOG, "Tree-Farming", "Chop trees faster", player);
        addSkillItem(inventory, 13, Material.DIAMOND_PICKAXE, "Mining", "Mine resources more efficiently", player);
        addSkillItem(inventory, 14, Material.ENCHANTING_TABLE, "Enchanting", "Enhance your enchanting abilities", player);
        addSkillItem(inventory, 15, Material.FISHING_ROD, "Fishing", "Catch better items while fishing", player);
        addSkillItem(inventory, 16, Material.BREWING_STAND, "Brewing", "Create more potent potions", player);

        // Add difficulty level indicators in the bottom row (slots 27-35)
        updateDifficultyDisplay(inventory);

        // Open the inventory
        player.openInventory(inventory);
    }

    public void addSkillItem(Inventory inventory, int slot, Material material, String name, String description, Player player) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.AQUA + name + " Skill");
        
        // Get player skill level and XP if available
        int level = 1;
        long xp = 0;
        long xpForNextLevel = 100;
        
        if (player != null && plugin.getSkillManager() != null) {
            level = plugin.getSkillManager().getSkillLevel(player, name);
            xp = plugin.getSkillManager().getCurrentSkillXP(player, name);
            xpForNextLevel = plugin.getSkillManager().getXpForNextLevel(level);
        }

        // Update display to not show xp if level is 50
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + description);
        lore.add(ChatColor.YELLOW + "Level: " + ChatColor.GREEN + level);
        if (level < 50) {
            lore.add(ChatColor.YELLOW + "XP: " + ChatColor.GREEN + xp + "/" + xpForNextLevel);
        }
        lore.addAll(getBenefitsLore(player, name, level));

        lore.add(ChatColor.YELLOW + "Click to view details");
        meta.setLore(lore);
        item.setItemMeta(meta);
        inventory.setItem(slot, item);
    }
}
