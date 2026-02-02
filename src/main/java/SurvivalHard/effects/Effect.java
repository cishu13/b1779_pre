// src/main/java/SurvivalHard/effects/Effect.java
package SurvivalHard.effects;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface Effect {
    String getName();
    long getDuration(); // in ticks
    void onApply(Player player);
    void onRemove(Player player);
    ItemStack getConsumable();
}