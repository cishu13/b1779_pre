package SurvivalHard.entities.player;

import org.bukkit.entity.Player;

import SurvivalHard.managers.StatManager;

public class CustomPlayer {
    private Player player;
    private StatManager statManager;
    
    
    public CustomPlayer(Player player, StatManager statManager) {
        this.player = player;
        this.statManager = statManager;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public double getPlayerDefense() {
        return statManager.getTotalDefense(player);
    }

    public double getPlayerToughness() {
        return statManager.getTotalToughness(player);
    }
    
    // New stat getters and setters
    public double getCritChance() {
        return statManager.getTotalCritChance(player);
    }
    
    public double getCritDamage() {
        return statManager.getTotalCritDamage(player);
    }
    
    public double getStrength() {
        return statManager.getTotalStrength(player);
    }
    
    // Utility method to check if attack should crit
    public boolean shouldCrit() {
        return Math.random() < getCritChance();
    }

    public double getDamageMultiplier() {
        return statManager.getTotalDamageMultiplier(player);
    }
}