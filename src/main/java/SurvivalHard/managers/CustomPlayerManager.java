package SurvivalHard.managers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import SurvivalHard.entities.player.CustomPlayer;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.Listener;

public class CustomPlayerManager implements Listener {
    private final Map<UUID, CustomPlayer> customPlayers = new HashMap<>();
    private final StatManager statManager;

    public CustomPlayerManager(StatManager statManager) {
        this.statManager = statManager;
    }

    public void addCustomPlayer(Player player) {
        customPlayers.put(player.getUniqueId(), new CustomPlayer(player, statManager));
    }

    public void removeCustomPlayer(Player player) {
        customPlayers.remove(player.getUniqueId());
    }

    public CustomPlayer getCustomPlayer(Player player) {
        return customPlayers.get(player.getUniqueId());
    }

    public boolean isCustomPlayer(Player player) {
        return customPlayers.containsKey(player.getUniqueId());
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        addCustomPlayer(event.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        removeCustomPlayer(event.getPlayer());
    }
}
