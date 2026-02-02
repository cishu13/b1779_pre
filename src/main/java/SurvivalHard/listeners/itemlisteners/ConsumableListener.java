// src/main/java/SurvivalHard/listeners/ConsumableListener.java
package SurvivalHard.listeners.itemlisteners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import SurvivalHard.managers.ConsumableManager;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import SurvivalHard.effects.Effect;
import SurvivalHard.items.consumables.Consumables;

import org.bukkit.event.entity.PlayerDeathEvent;

public class ConsumableListener implements Listener {
    private final ConsumableManager effectManager;
    private final Consumables consumables;

    public ConsumableListener(ConsumableManager effectManager, Consumables consumables) {
        this.effectManager = effectManager;
        this.consumables = consumables;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item == null) {
            return;
        }

        if (consumables.isConsumable(item)) {
            String consumableType = consumables.getConsumableType(item);
            Effect effect = consumables.getEffect(consumableType);

            if (effect == null) {
                return;
            }
            effectManager.applyEffect(event.getPlayer(), effect);

            event.setCancelled(true);
            player.getInventory().setItemInMainHand(null);

        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        // Remove all effects when player dies
        Player player = event.getEntity();
        for (Effect effect : effectManager.getPlayerEffects(player).values()) {
            effectManager.removeEffect(player, effect.getName());
        }
    }
}