package SurvivalHard.managers;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import SurvivalHard.SurvivalHard;
import SurvivalHard.effects.Effect;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ConsumableManager {
    private final SurvivalHard plugin;
    private final Map<UUID, Map<String, Effect>> playerEffects = new HashMap<>();

    public ConsumableManager(SurvivalHard plugin) {
        this.plugin = plugin;
    }

    public void applyEffect(Player player, Effect effect) {
        UUID playerId = player.getUniqueId();
        playerEffects.computeIfAbsent(playerId, k -> new HashMap<>()).put(effect.getName(), effect);
        effect.onApply(player);
        // Schedule effect expiration
        new BukkitRunnable() {
            @Override
            public void run() {
                removeEffect(player, effect.getName());
            }
        }.runTaskLater(plugin, effect.getDuration());
    }

    public void removeEffect(Player player, String effectName) {
        Effect effect = getEffect(player, effectName);
        if (effect == null) {
            return;
        }
        effect.onRemove(player);
        UUID playerId = player.getUniqueId();
        if (playerEffects.containsKey(playerId)) {
            playerEffects.get(playerId).remove(effectName);
            if (playerEffects.get(playerId).isEmpty()) {
                playerEffects.remove(playerId);
            }
        }
    }

    public Map<String, Effect> getPlayerEffects(Player player) {
        return playerEffects.getOrDefault(player.getUniqueId(), new HashMap<>());
    }

    public boolean hasEffect(Player player, String effectName) {
        Map<String, Effect> effects = getPlayerEffects(player);
        return effects.containsKey(effectName);
    }

    public Effect getEffect(Player player, String effectName) {
        Map<String, Effect> effects = getPlayerEffects(player);
        return effects.get(effectName);
    }
}