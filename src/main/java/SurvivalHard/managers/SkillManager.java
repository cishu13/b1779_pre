// src/main/java/SurvivalHard/managers/SkillManager.java
package SurvivalHard.managers;

import SurvivalHard.SurvivalHard;
import SurvivalHard.utils.ChatUtils;
import SurvivalHard.constants.SkillBonuses;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SkillManager {
    private final SurvivalHard plugin;
    private final ChatUtils chatUtils;
    private File skillsFile;
    private FileConfiguration skillsConfig;
    private static final long SAVE_INTERVAL = 60000;
    private long lastSaveTime = System.currentTimeMillis();
    private final SkillBonuses skillBonuses;

    // Cache player skills data to avoid frequent file access
    private final Map<UUID, Map<String, Long>> playerSkillsXP = new ConcurrentHashMap<>();
    private final Map<UUID, Map<String, Integer>> playerSkillsLevel = new ConcurrentHashMap<>();

    public static final String MINING = "Mining";
    public static final String COMBAT = "Combat";
    public static final String FARMING = "Farming";
    public static final String TREE_FARMING = "Tree-Farming";
    public static final String ENCHANTING = "Enchanting";
    public static final String FISHING = "Fishing";
    public static final String BREWING = "Brewing";

    // All of the fortune blocks (including farming)
    private static final Set<Material> FORTUNE_BLOCKS = Set.of(
            Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
            Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
            Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
            Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
            Material.NETHER_QUARTZ_ORE, Material.NETHER_GOLD_ORE,
            Material.GLOWSTONE, Material.MELON, Material.PUMPKIN,
            Material.SWEET_BERRY_BUSH, Material.NETHER_WART,
            Material.CARROTS, Material.POTATOES, Material.WHEAT, Material.BEETROOTS,
            Material.OAK_LOG, Material.SPRUCE_LOG, Material.BIRCH_LOG, Material.JUNGLE_LOG, Material.ACACIA_LOG,
            Material.DARK_OAK_LOG,
            Material.CRIMSON_STEM, Material.WARPED_STEM, Material.PALE_OAK_LOG, Material.CHERRY_LOG, Material.BAMBOO,
            Material.MANGROVE_LOG
    );

    private final long[] xpRequirements = new long[51];

    public SkillManager(SurvivalHard plugin, SkillBonuses skillBonuses) {
        this.plugin = plugin;
        this.chatUtils = new ChatUtils();
        this.skillBonuses = skillBonuses;
        initializeXpRequirements();
        loadConfig();
    }

    private void initializeXpRequirements() {
        xpRequirements[0] = 0;
        xpRequirements[1] = 100;

        for (int i = 2; i <= 50; i++) {
            xpRequirements[i] = (long) (xpRequirements[i - 1] * 1.3);
        }
    }

    public int getLevelFromXp(long xp) {
        int level = 1;
        while (xp >= xpRequirements[level - 1]) {
            level++;
        }
        return level - 1;
    }


    private void loadConfig() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdir();
        }

        skillsFile = new File(plugin.getDataFolder(), "skills.yml");

        if (!skillsFile.exists()) {
            try {
                skillsFile.createNewFile();
                skillsConfig = YamlConfiguration.loadConfiguration(skillsFile);
                skillsConfig.save(skillsFile);
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create skills.yml: " + e.getMessage());
            }
        } else {
            skillsConfig = YamlConfiguration.loadConfiguration(skillsFile);
        }

        // Load all player data into cache
        for (String uuidString : skillsConfig.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidString);
                Map<String, Long> xpMap = new HashMap<>();
                Map<String, Integer> levelMap = new HashMap<>();

                for (String skill : skillsConfig.getConfigurationSection(uuidString).getKeys(false)) {
                    long xp = skillsConfig.getLong(uuidString + "." + skill + ".xp", 0);

                    int level = getLevelFromXp(xp);
                    xpMap.put(skill, xp);
                    levelMap.put(skill, level);
                }

                playerSkillsXP.put(uuid, xpMap);
                playerSkillsLevel.put(uuid, levelMap);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid UUID in skills.yml: " + uuidString);
            }
        }
    }

    private void saveConfig() {
        try {
            skillsConfig.save(skillsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save skills.yml: " + e.getMessage());
        }
    }

    public int getSkillLevel(Player player, String skill) {
        UUID uuid = player.getUniqueId();

        // Initialize player data if not exists
        if (!playerSkillsLevel.containsKey(uuid)) {
            playerSkillsLevel.put(uuid, new HashMap<>());
            playerSkillsXP.put(uuid, new HashMap<>());
        }

        // Get level, default to 1
        return playerSkillsLevel.getOrDefault(uuid, new HashMap<>()).getOrDefault(skill, 1);
    }

    public double getAverageSkillLevel(Player player) {
        double totalLevel = 0;
        int totalSkills = 0;

        for (String skill : Arrays.asList(MINING, FARMING, TREE_FARMING, ENCHANTING, FISHING, BREWING)) {
            totalLevel += getSkillLevel(player, skill);
            totalSkills++;
        }

        return totalLevel / totalSkills;

    }

    public void increaseDrops(Player player, Material blockType, String skillName, BlockBreakEvent event) {
        double dropFortune = 0;
        int dropMultiplier = 0;

        if (FORTUNE_BLOCKS.contains(blockType)) {
            switch (skillName) {
                case MINING:
                    dropFortune = skillBonuses.getMiningBonus(getSkillLevel(player, MINING));
                    break;
                case FARMING:
                    dropFortune = skillBonuses.getFarmingBonus(getSkillLevel(player, FARMING));
                    break;
                case TREE_FARMING:
                    dropFortune = skillBonuses.getTreeFarmingBonus(getSkillLevel(player, TREE_FARMING));
                    break;
                default:
                    dropFortune = (int) Math.ceil(getSkillLevel(player, skillName) * 0.5);
            }
        }

        dropMultiplier = (int) Math.floor(dropFortune);
        double extraDropsChance = dropFortune - dropMultiplier;

        if (extraDropsChance > 0) {
            double random = Math.random();
            if (random < extraDropsChance) {
                dropMultiplier++;
            }
        }

        event.setDropItems(false);

        // Get the spread of drops that would naturally occur
        Collection<ItemStack> drops = event.getBlock().getDrops(event.getPlayer().getInventory().getItemInMainHand());

        // Add the extra drops to the spread
        for (ItemStack drop : drops) {
            drop.setAmount(drop.getAmount() + dropMultiplier);
            event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), drop);
        }

        // Add the extra drops to the experience drop
        event.setExpToDrop(event.getExpToDrop() + dropMultiplier);
    }

    public long getCurrentSkillXP(Player player, String skill) {
        return getSkillXP(player, skill) - xpRequirements[getSkillLevel(player, skill) - 1];
    }

    public long getSkillXP(Player player, String skill) {
        UUID uuid = player.getUniqueId();

        // Initialize player data if not exists
        if (!playerSkillsXP.containsKey(uuid)) {
            playerSkillsLevel.put(uuid, new HashMap<>());
            playerSkillsXP.put(uuid, new HashMap<>());
        }

        // Get XP, default to 0
        return playerSkillsXP.getOrDefault(uuid, new HashMap<>()).getOrDefault(skill, 0L);
    }

    public long getXpForNextLevel(int currentLevel) {
        if (currentLevel >= xpRequirements.length - 1) {
            return xpRequirements[xpRequirements.length - 1];
        }

        // Update to return the difference between the current level and the next level
        if (currentLevel == 0) {
            return xpRequirements[currentLevel];
        } else {
            return xpRequirements[currentLevel] - xpRequirements[currentLevel - 1];
        }
    }

    public Material getSkillMaterial(String skillName) {
        switch (skillName) {
            case "Combat":
                return Material.IRON_SWORD;
            case "Farming":
                return Material.WHEAT;
            case "Tree-Farming":
                return Material.OAK_LOG;
            case "Mining":
                return Material.DIAMOND_PICKAXE;
            case "Enchanting":
                return Material.ENCHANTING_TABLE;
            case "Fishing":
                return Material.FISHING_ROD;
            case "Brewing":
                return Material.BREWING_STAND;
            default:
                return Material.BOOK;
        }
    }

    public void addSkillXP(Player player, String skill, int amount, String nameOfXPSource) {
        if (getSkillLevel(player, skill) >= 50) {
            return;
        }
        UUID uuid = player.getUniqueId();

        // Initialize maps if they don't exist
        if (!playerSkillsXP.containsKey(uuid)) {
            playerSkillsXP.put(uuid, new HashMap<>());
            playerSkillsLevel.put(uuid, new HashMap<>());
        }

        Map<String, Long> xpMap = playerSkillsXP.get(uuid);
        Map<String, Integer> levelMap = playerSkillsLevel.get(uuid);

        // Initialize skill if it doesn't exist
        if (!xpMap.containsKey(skill)) {
            xpMap.put(skill, 0L);
            levelMap.put(skill, 1);
        }

        // Add XP
        long currentTotalXP = xpMap.get(skill);
        int currentLevel = levelMap.get(skill);
        long newTotalXP = currentTotalXP + amount;

        // Handle level ups (can be multiple levels at once)
        int levelsGained = 0;
        while (newTotalXP >= xpRequirements[currentLevel + levelsGained] && (currentLevel + levelsGained) < 50) {
            levelsGained++;
        }

        // Update the maps
        xpMap.put(skill, newTotalXP);
        int newLevel = currentLevel + levelsGained;
        levelMap.put(skill, newLevel);

        chatUtils.sendLevelUpMessage(player, skill, newLevel, levelsGained);

        chatUtils.sendXPGainMessage(player, skill, amount, nameOfXPSource);


        // Update config
        skillsConfig.set(uuid.toString() + "." + skill + ".xp", newTotalXP);
        skillsConfig.set(uuid.toString() + "." + skill + ".level", newLevel);

        // Save periodically
        if (System.currentTimeMillis() - lastSaveTime >= SAVE_INTERVAL) {
            saveConfig();
            lastSaveTime = System.currentTimeMillis();
        }
    }

    // New method: Set a player's skill to a specific level (1-50)
    // Adjusts XP to the minimum required for the new level and updates caches/config
    public void setSkillLevel(Player player, String skill, int newLevel) {
        if (newLevel < 1 || newLevel > 50) {
            throw new IllegalArgumentException("Level must be between 1 and 50.");
        }

        UUID uuid = player.getUniqueId();
        // Initialize maps if they don't exist
        playerSkillsLevel.computeIfAbsent(uuid, k -> new HashMap<>());
        playerSkillsXP.computeIfAbsent(uuid, k -> new HashMap<>());

        // Set level and corresponding XP (minimum for the new level)
        long requiredXP = (newLevel > 1) ? xpRequirements[newLevel - 1] : 0;
        playerSkillsLevel.get(uuid).put(skill, newLevel);
        playerSkillsXP.get(uuid).put(skill, requiredXP);

        // Update config and save
        skillsConfig.set(uuid.toString() + "." + skill + ".level", newLevel);
        skillsConfig.set(uuid.toString() + "." + skill + ".xp", requiredXP);
        saveConfig();  // Save immediately for admin changes
        
        // Notify the player (optional, for feedback)
        player.sendMessage(ChatColor.GREEN + "Your " + skill + " skill level has been set to " + newLevel + ".");
    }

    // New method: Set or add XP to a skill, then recalculate level
    // If add=true, adds to existing XP; otherwise, sets directly
    public void setSkillXP(Player player, String skill, long amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("XP amount must be non-negative.");
        }

        UUID uuid = player.getUniqueId();
        // Initialize maps if they don't exist
        playerSkillsLevel.computeIfAbsent(uuid, k -> new HashMap<>());
        playerSkillsXP.computeIfAbsent(uuid, k -> new HashMap<>());

        Map<String, Long> xpMap = playerSkillsXP.get(uuid);
        Map<String, Integer> levelMap = playerSkillsLevel.get(uuid);

        // Get current XP and level
        int currentLevel = levelMap.getOrDefault(skill, 1);
        long xpToGetToCurrentLevel = xpRequirements[currentLevel - 1];
        long xpToGetToNextLevel = getXpForNextLevel(currentLevel);


        // Cap at max level's XP to prevent overflow
        if (currentLevel >= 50) {
            throw new IllegalArgumentException("You cannot add XP to a skill at level 50 or higher.");
        }

        // Cap at max level's XP to prevent overflow
        if (amount >= xpToGetToNextLevel) {
            throw new IllegalArgumentException("XP amount exceeds the maximum for the current level. Max XP for level " + currentLevel + " is " + xpToGetToNextLevel + ".");
        }

        // Cap at max level's XP to prevent overflow
        xpMap.put(skill, Math.min(xpToGetToCurrentLevel + amount, xpRequirements[50]));

        // Update config and save
        skillsConfig.set(uuid.toString() + "." + skill + ".xp", xpToGetToCurrentLevel + amount);
        saveConfig();  // Save immediately for admin changes
        
        // Notify the player (optional, for feedback)
        player.sendMessage(ChatColor.GREEN + String.valueOf(amount) + " XP has been added to your " + skill + " skill. New level: " + currentLevel + ".");
    }


    public void saveAllData() {
        saveConfig();
    }
}