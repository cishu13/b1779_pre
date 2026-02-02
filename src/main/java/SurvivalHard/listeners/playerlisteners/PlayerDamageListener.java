package SurvivalHard.listeners.playerlisteners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import SurvivalHard.entities.player.CustomPlayer;
import SurvivalHard.managers.CustomPlayerManager;

public class PlayerDamageListener implements Listener {

    private CustomPlayerManager customPlayerManager;

    public PlayerDamageListener(CustomPlayerManager customPlayerManager) {
        this.customPlayerManager = customPlayerManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player))
            return;

        CustomPlayer customPlayer = customPlayerManager.getCustomPlayer(player);
        if (customPlayer == null) {
            customPlayerManager.addCustomPlayer(player);
            customPlayer = customPlayerManager.getCustomPlayer(player);
        }

        double armor = customPlayer.getPlayerDefense();
        double toughness = customPlayer.getPlayerToughness();
        double damage = event.getDamage();

        // Calculate damage reduction
        float reduction = (float) Math.min(20.0f,
                Math.max(armor / 5.0f, armor - damage / (2.0f + toughness / 4.0f)));

        // Apply damage reduction
        float finalDamage = (float) (damage * (1.0f - (reduction / 25.0f)));

        applyCustomDamage(customPlayer, finalDamage);
        event.setDamage(0); // remove damage, we apply it ourselves
    }

    private void applyCustomDamage(CustomPlayer customPlayer, double finalDamage) {
        Player player = customPlayer.getPlayer();

        // Apply damage directly to player health
        player.setHealth(Math.max(0, player.getHealth() - finalDamage));
    }
}
