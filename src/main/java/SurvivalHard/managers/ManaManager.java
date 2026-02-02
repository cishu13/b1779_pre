// src/main/java/SurvivalHard/managers/ManaManager.java
package SurvivalHard.managers;

import SurvivalHard.SurvivalHard;
import SurvivalHard.utils.ChatUtils;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.ChatColor;
import org.bukkit.Sound;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ManaManager {
    private final SurvivalHard plugin;
    private final Map<UUID, Integer> playerMana = new HashMap<>();
    private final Map<UUID, Integer> playerMaxMana = new HashMap<>();
    private final int DEFAULT_MAX_MANA = 100;
    private final int MANA_REGEN_RATE = 2; // Mana per second
    private final int MANA_REGEN_INTERVAL = 20; // Ticks (1 second)
    private final ChatUtils chatUtils;

    public ManaManager(SurvivalHard plugin, ChatUtils chatUtils) {
        this.plugin = plugin;
        this.chatUtils = chatUtils;
        startManaRegeneration();
        updateManaDisplay();
    }

    public int getMana(Player player) {
        return playerMana.getOrDefault(player.getUniqueId(), DEFAULT_MAX_MANA);
    }

    public int getMaxMana(Player player) {
        return playerMaxMana.getOrDefault(player.getUniqueId(), DEFAULT_MAX_MANA);
    }

    public void setMana(Player player, int mana) {
        int maxMana = getMaxMana(player);
        playerMana.put(player.getUniqueId(), Math.max(0, Math.min(mana, maxMana)));
    }

    public void setMaxMana(Player player, int maxMana) {
        playerMaxMana.put(player.getUniqueId(), Math.max(1, maxMana));
        // Ensure current mana doesn't exceed new max
        int currentMana = getMana(player);
        if (currentMana > maxMana) {
            setMana(player, maxMana);
        }
    }

    public boolean consumeMana(Player player, int amount) {
        int currentMana = getMana(player);
        if (currentMana >= amount) {
            setMana(player, currentMana - amount);
            return true;
        }
        return false;
    }

    public void addMana(Player player, int amount) {
        int currentMana = getMana(player);
        setMana(player, currentMana + amount);
    }

    public void sendInsufficientManaMessage(Player player, int required) {
        int current = getMana(player);
        player.sendMessage(ChatColor.RED + "Insufficient mana! Required: " + required + ", Current: " + current);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
    }

    private void startManaRegeneration() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    int currentMana = getMana(player);
                    int maxMana = getMaxMana(player);

                    if (currentMana < maxMana) {
                        addMana(player, MANA_REGEN_RATE);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, MANA_REGEN_INTERVAL);
    }

    private void updateManaDisplay() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    chatUtils.displayPlayerMana(player, getMana(player), getMaxMana(player));
                }
            }
        }.runTaskTimer(plugin, 0L, 10L);
    }

    public void initializePlayer(Player player) {
        UUID playerId = player.getUniqueId();
        if (!playerMana.containsKey(playerId)) {
            playerMana.put(playerId, DEFAULT_MAX_MANA);
        }
        if (!playerMaxMana.containsKey(playerId)) {
            playerMaxMana.put(playerId, DEFAULT_MAX_MANA);
        }
    }

    public void removePlayer(Player player) {
        UUID playerId = player.getUniqueId();
        playerMana.remove(playerId);
        playerMaxMana.remove(playerId);
    }
}