// src/main/java/SurvivalHard/managers/DifficultyManager.java
package SurvivalHard.managers;

import SurvivalHard.SurvivalHard;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.Location;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DifficultyManager {
    private final SurvivalHard plugin;
    private File configFile;
    private FileConfiguration config;
    private int difficultyLevel; // Global difficulty fallback
    private Map<UUID, Integer> playerDifficulties; // Per-player difficulties
    private static final double NEARBY_PLAYER_RADIUS = 64.0; // Radius to check for nearby players
    private final SkillManager skillManager;

    public DifficultyManager(SurvivalHard plugin, SkillManager skillManager) {
        this.plugin = plugin;
        this.skillManager = skillManager;
        this.playerDifficulties = new HashMap<>();
        loadConfig();
    }

    private void loadConfig() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdir();
        }

        configFile = new File(plugin.getDataFolder(), "hardmode.yml");

        if (!configFile.exists()) {
            try {
                configFile.createNewFile();
                config = YamlConfiguration.loadConfiguration(configFile);
                config.set("difficulty-level", 1); // Default to level 1
                config.createSection("player-difficulties"); // Create section for player difficulties
                config.save(configFile);
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create hardmode.yml: " + e.getMessage());
            }
        } else {
            config = YamlConfiguration.loadConfiguration(configFile);
        }

        difficultyLevel = config.getInt("difficulty-level", 1);

        // Load player difficulties from config
        if (config.isConfigurationSection("player-difficulties")) {
            for (String uuidString : config.getConfigurationSection("player-difficulties").getKeys(false)) {
                try {
                    UUID playerUUID = UUID.fromString(uuidString);
                    int playerDifficulty = config.getInt("player-difficulties." + uuidString);
                    playerDifficulties.put(playerUUID, playerDifficulty);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid UUID in hardmode.yml: " + uuidString);
                }
            }
        }
    }

    // Global difficulty methods (kept for backward compatibility)
    public int getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(int level) {
        if (level < 1)
            level = 1;
        if (level > 7)
            level = 7;

        difficultyLevel = level;
        config.set("difficulty-level", level);

        try {
            config.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save hardmode.yml: " + e.getMessage());
        }
    }

    public int calculateLocalDifficulty(Location location) {
        List<Player> nearbyPlayers = location.getWorld().getPlayers().stream()
            .filter(p -> p.getLocation().distance(location) <= NEARBY_PLAYER_RADIUS)
            .toList();

        if (nearbyPlayers.isEmpty()) {
            return getDifficultyLevel();
        }

        double highestAverage = 0.0;

        for (Player player : nearbyPlayers) {
            double averageSkillLevel = skillManager.getAverageSkillLevel(player);
            if (averageSkillLevel > highestAverage) {
                highestAverage = averageSkillLevel;
            }
        }

        // Clamp the difficulty level between 1 and 7
        return (int) Math.min(7, Math.max(1, Math.ceil(highestAverage / 7.0)));
    }

    // Per-player difficulty methods
    public int getPlayerDifficultyLevel(Player player) {
        return getPlayerDifficultyLevel(player.getUniqueId());
    }

    public int getPlayerDifficultyLevel(UUID playerUUID) {
        return playerDifficulties.getOrDefault(playerUUID, difficultyLevel); // Fallback to global difficulty
    }

    public void setPlayerDifficultyLevel(Player player, int level) {
        setPlayerDifficultyLevel(player.getUniqueId(), level);
    }

    public void setPlayerDifficultyLevel(UUID playerUUID, int level) {
        if (level < 1)
            level = 1;
        if (level > 7)
            level = 7;

        playerDifficulties.put(playerUUID, level);
        config.set("player-difficulties." + playerUUID.toString(), level);

        try {
            config.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save hardmode.yml: " + e.getMessage());
        }
    }

    public boolean hasCustomDifficulty(Player player) {
        return hasCustomDifficulty(player.getUniqueId());
    }

    public boolean hasCustomDifficulty(UUID playerUUID) {
        return playerDifficulties.containsKey(playerUUID);
    }

    public void removePlayerDifficulty(Player player) {
        removePlayerDifficulty(player.getUniqueId());
    }

    public void removePlayerDifficulty(UUID playerUUID) {
        playerDifficulties.remove(playerUUID);
        config.set("player-difficulties." + playerUUID.toString(), null);

        try {
            config.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save hardmode.yml: " + e.getMessage());
        }
    }
}