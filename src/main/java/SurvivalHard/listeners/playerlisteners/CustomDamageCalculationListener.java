package SurvivalHard.listeners.playerlisteners;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;

import SurvivalHard.entities.player.CustomPlayer;
import SurvivalHard.managers.CustomPlayerManager;
import SurvivalHard.managers.SkillManager;
import SurvivalHard.constants.SkillBonuses;

public class CustomDamageCalculationListener implements Listener {

    private final CustomPlayerManager customPlayerManager;
    private final SkillManager skillManager;
    private final SkillBonuses skillBonuses;

    public CustomDamageCalculationListener(CustomPlayerManager customPlayerManager,
            SkillManager skillManager, SkillBonuses skillBonuses) {
        this.customPlayerManager = customPlayerManager;
        this.skillManager = skillManager;
        this.skillBonuses = skillBonuses;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onCustomDamageCalculation(EntityDamageByEntityEvent event) {
        // Skip if already processed by other systems
        if (event.getEntity().hasMetadata("shockwave_hit") ||
                event.getEntity().hasMetadata("rapid_fire_arrow") ||
                event.getEntity().hasMetadata("custom_chain_sweep")) {
            return;
        }

        // Get the attacking player
        Player attacker = null;
        LivingEntity target = null;
        boolean isRanged = false;

        if (event.getDamager() instanceof Player) {
            attacker = (Player) event.getDamager();
        } else if (event.getDamager() instanceof Arrow) {
            Arrow arrow = (Arrow) event.getDamager();
            if (arrow.getShooter() instanceof Player) {
                attacker = (Player) arrow.getShooter();
                isRanged = true;
            }
        }

        if (attacker == null || !(event.getEntity() instanceof LivingEntity)) {
            return;
        }

        if (event.getEntity() instanceof LivingEntity) {
            target = (LivingEntity) event.getEntity();
        }

        int combatLevel = skillManager.getSkillLevel(attacker, SkillManager.COMBAT);
        if (event.getCause() == EntityDamageByEntityEvent.DamageCause.ENTITY_SWEEP_ATTACK
                && skillBonuses.hasChainSweep(combatLevel)) {
            event.setCancelled(true);
            return;
        }

        // Get or create CustomPlayer
        CustomPlayer customPlayer = customPlayerManager.getCustomPlayer(attacker);
        if (customPlayer == null) {
            customPlayerManager.addCustomPlayer(attacker);
            customPlayer = customPlayerManager.getCustomPlayer(attacker);
        }

        // Add this if you want to add damage bonus from Warrior's Stew & Base bonus from combat level
        double damageMultiplier = customPlayer.getDamageMultiplier();


        damageEntity(target, attacker, isRanged, event, 1 * damageMultiplier);

    }

    public double damageEntity(LivingEntity target, Player attacker, boolean isRanged, EntityDamageByEntityEvent event,
            double multiplier) {
        // Calculate custom damage
        CustomPlayer customPlayer = customPlayerManager.getCustomPlayer(attacker);
        if (customPlayer == null) {
            customPlayerManager.addCustomPlayer(attacker);
            customPlayer = customPlayerManager.getCustomPlayer(attacker);
        }

        double baseDamage = calculateBaseDamage(customPlayer, isRanged);
        double finalDamage = calculateFinalDamage(customPlayer, baseDamage) * multiplier;

        // Check for critical hit
        boolean isCrit = customPlayer.shouldCrit();

        if (isCrit) {
            finalDamage *= customPlayer.getCritDamage();

            // Critical hit effects
            target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1, 0), 20, 0.5, 0.5, 0.5,
                    0.1);
            target.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 1.0f);

            attacker.sendMessage(ChatColor.RED + "✷ " + ChatColor.GOLD + "Critical Hit! " +
                    ChatColor.YELLOW + "(" + ChatColor.RED + String.format("%.1f", finalDamage) +
                    ChatColor.YELLOW + " damage)");
        }
        

        // Deal absolute damage (bypassing armor)
        double newHealth = Math.max(0, target.getHealth() - finalDamage);
        boolean willDie = newHealth <= 0;

        // Set the new health
        target.setHealth(newHealth);

        // If the entity will die, we need to manually trigger the death event with
        // proper killer info
        if (willDie) {
            // Create a proper DamageSource for the death event
            DamageSource damageSource = DamageSource
                    .builder(DamageType.PLAYER_ATTACK)
                    .withCausingEntity(attacker)
                    .withDirectEntity(isRanged ? event.getDamager() : attacker)
                    .withDamageLocation(target.getLocation())
                    .build();

            // Set last damage cause for death messages and killer tracking
            target.setLastDamageCause(new EntityDamageByEntityEvent(
                    isRanged ? event.getDamager() : attacker,
                    target,
                    isRanged ? EntityDamageEvent.DamageCause.PROJECTILE : EntityDamageEvent.DamageCause.ENTITY_ATTACK,
                    damageSource,
                    finalDamage));
        }
        return finalDamage;
    }

    private double calculateBaseDamage(CustomPlayer customPlayer, boolean isRanged) {
        ItemStack weapon = customPlayer.getPlayer().getInventory().getItemInMainHand();

        if (weapon == null || weapon.getType() == Material.AIR) {
            return 1.0; // Base hand damage
        }

        // Get weapon base damage (you can expand this with more weapon types)
        double baseDamage = getWeaponBaseDamage(weapon, isRanged);

        return baseDamage;
    }

    private double getWeaponBaseDamage(ItemStack weapon, boolean isRanged) {
        Material type = weapon.getType();

        if (isRanged) {
            // Ranged weapon damage
            switch (type) {
                case BOW:
                    return 6.0;
                case CROSSBOW:
                    return 8.0;
                case TRIDENT:
                    return 9.0;
                default:
                    return 1.0;
            }
        } else {
            // Melee weapon damage
            switch (type) {
                case WOODEN_SWORD:
                    return 4.0;
                case STONE_SWORD:
                    return 5.0;
                case IRON_SWORD:
                    return 6.0;
                case GOLDEN_SWORD:
                    return 4.0;
                case DIAMOND_SWORD:
                    return 7.0;
                case NETHERITE_SWORD:
                    return 8.0;
                case WOODEN_AXE:
                    return 7.0;
                case STONE_AXE:
                    return 9.0;
                case IRON_AXE:
                    return 9.0;
                case GOLDEN_AXE:
                    return 7.0;
                case DIAMOND_AXE:
                    return 9.0;
                case NETHERITE_AXE:
                    return 10.0;
                case TRIDENT:
                    return 9.0;
                default:
                    return 1.0; // Fist damage
            }
        }
    }

    private double calculateFinalDamage(CustomPlayer customPlayer, double baseDamage) {
        double strength = customPlayer.getStrength();

        // Apply strength bonus (each point of strength adds 5% damage)
        double strengthMultiplier = 1.0 + (strength * 0.05);

        return baseDamage * strengthMultiplier;
    }
}