// src/main/java/SurvivalHard/effects/DamageBoostEffect.java
package SurvivalHard.effects;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import SurvivalHard.items.consumables.Consumables;

import org.bukkit.Sound;

public class WarriorsStew implements Effect {
    private final String name = "WarriorsStew";
    private final long duration;
    private final double damageMultiplier;
    private final double vulnerabilityMultiplier;
    private final Consumables consumables;

    public WarriorsStew(long duration, double damageMultiplier, double vulnerabilityMultiplier, Consumables consumables) {
        this.duration = duration;
        this.damageMultiplier = damageMultiplier;
        this.vulnerabilityMultiplier = vulnerabilityMultiplier;
        this.consumables = consumables;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public long getDuration() {
        return duration;
    }

    @Override
    public void onApply(Player player) {
        player.sendMessage(ChatColor.RED + "⚔ " + ChatColor.YELLOW + "Warrior's Stew activated! " + 
                           ChatColor.GREEN + "+" + (int) ((damageMultiplier - 1) * 100) + "% damage dealt, " + 
                           ChatColor.RED + "+" + (int) ((vulnerabilityMultiplier - 1) * 100) + "% damage received");
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1.0f, 1.0f);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_BURP, 1.0f, 1.0f);
    }

    @Override
    public void onRemove(Player player) {
        player.sendMessage(ChatColor.YELLOW + "Warrior's Stew effect has worn off.");
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 1.0f);
    }



    public double getDamageMultiplier() {
        return damageMultiplier;
    }

    public double modifyIncomingDamage(Player player, double damage) {
        return damage * vulnerabilityMultiplier;
    }

    @Override
    public ItemStack getConsumable() {
        return consumables.getConsumableItem("WarriorsStew");
    }
}