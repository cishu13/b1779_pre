package SurvivalHard.listeners.skilllisteners;

import SurvivalHard.SurvivalHard;
import SurvivalHard.managers.SkillManager;
import SurvivalHard.utils.ItemTypeUtils;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.Particle;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.metadata.FixedMetadataValue;
import java.util.HashSet;
import SurvivalHard.constants.SkillBonuses;
import org.bukkit.entity.Arrow;
import SurvivalHard.listeners.playerlisteners.CustomDamageCalculationListener;

public class CombatSkillListener implements Listener {
    private final SurvivalHard plugin;
    private final SkillManager skillManager;
    private final SkillBonuses skillBonuses;
    private final ItemTypeUtils itemTypeUtils;
    private final CustomDamageCalculationListener customDamageCalculationListener;
    // Add to class variables
    // Update constructor
    public CombatSkillListener(SurvivalHard plugin, SkillManager skillManager, SkillBonuses skillBonuses, 
                            ItemTypeUtils itemTypeUtils, CustomDamageCalculationListener customDamageCalculationListener) {
        this.plugin = plugin; 
        this.skillManager = skillManager;
        this.skillBonuses = skillBonuses;
        this.itemTypeUtils = itemTypeUtils;
        this.customDamageCalculationListener = customDamageCalculationListener;
    }

    // Modify the onEntityDamage method to remove damage calculation
    @EventHandler(priority = EventPriority.NORMAL)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        // Small value to handle
        event.setDamage(0.1);
        if (event.getEntity().hasMetadata("shockwave_hit")) { return; }
        if (event.getEntity().hasMetadata("rapid_fire_arrow")) { return; }

        // Updated to handle both melee and ranged (projectile) damage
        Player player = null;
        boolean isRanged = false;
        if (event.getDamager() instanceof Player) {
            player = (Player) event.getDamager();
        } else if (event.getDamager() instanceof Arrow) {
            Arrow arrow = (Arrow) event.getDamager();
            if (arrow.getShooter() instanceof Player) {
                player = (Player) arrow.getShooter();
                isRanged = true;
            }
        }
        if (player == null) {
            return;
        }

        // Check if the target is a living entity (not a block, item, etc.)
        if (!(event.getEntity() instanceof LivingEntity)) {
            return;
        }

        int combatLevel = skillManager.getSkillLevel(player, SkillManager.COMBAT);

        LivingEntity target = (LivingEntity) event.getEntity();


        ItemStack heldItem = player.getInventory().getItemInMainHand();
        boolean canChain = skillBonuses.hasChainSweep(combatLevel) && !target.hasMetadata("custom_chain_sweep");
        if (canChain) {
            if (!isRanged && itemTypeUtils.isMeleeWeapon(heldItem)) { // Melee case (original behavior)
                applyChainAttack(player, target, event.getFinalDamage(), combatLevel, 0, new HashSet<>(), false);
            } else if (isRanged && itemTypeUtils.isRangedWeapon(heldItem)) { // Ranged case (new for bows)
                applyChainAttack(player, target, event.getFinalDamage(), combatLevel, 0, new HashSet<>(), true);
            }
        }
    }

    private void applyChainAttack(Player player, LivingEntity primaryTarget, double originalDamage, int combatLevel,
            int numHits, HashSet<LivingEntity> hitTargets, boolean isRanged) {
        hitTargets.add(primaryTarget);
        double damageMultiplier = skillBonuses.getChainSweepDamageMultiplier(combatLevel);
        double range = skillBonuses.getChainSweepRange(combatLevel);
        int maxTargets = skillBonuses.getChainSweepMaxTargets(combatLevel);

        // If we've hit the maximum number of targets, stop
        if (numHits >= maxTargets) {
            return;
        }

        // Get the single closest entity for chaining
        List<LivingEntity> nearbyEnemies = primaryTarget.getNearbyEntities(range, range, range)
                .stream()
                .filter(entity -> entity instanceof LivingEntity &&
                        entity != player &&
                        entity != primaryTarget &&
                        !entity.hasMetadata("custom_chain_sweep") &&
                        !hitTargets.contains(entity))
                .map(entity -> (LivingEntity) entity)
                .sorted((a, b) -> Double.compare(
                        a.getLocation().distance(primaryTarget.getLocation()),
                        b.getLocation().distance(primaryTarget.getLocation())))
                .limit(1) // Only get the closest target for chaining
                .collect(Collectors.toList());

        // If there are no nearby enemies, stop
        if (nearbyEnemies.isEmpty()) {
            return;
        }

        LivingEntity target = nearbyEnemies.get(0);
        // Check if the target is dead or null before applying damage
        if (target.isDead() || target == null) {
            return;
        }

        // Calculate chained damage
        double chainedDamage = originalDamage * damageMultiplier;

        // Apply damage
        target.setMetadata("custom_chain_sweep", new FixedMetadataValue(plugin, true));
        DamageSource source = DamageSource.builder(DamageType.MOB_ATTACK).build();
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(
                (Entity) player,
                (Entity) target,
                EntityDamageByEntityEvent.DamageCause.ENTITY_ATTACK,
                source,
                chainedDamage);
        double finalDamage = customDamageCalculationListener.damageEntity(target, player, isRanged, event, damageMultiplier);
        // plugin.getServer().getPluginManager().callEvent(event);

        // Apply the damage if the event wasn't cancelled
        if (!event.isCancelled()) {
            // Use the proper damage method that triggers death events
            finalDamage = customDamageCalculationListener.damageEntity(target, player, isRanged, event, damageMultiplier);
            numHits++;

            // Visual effects
            Location primaryLoc = primaryTarget.getLocation().add(0, 1, 0);
            Location targetLoc = target.getLocation().add(0, 1, 0);

            // Spawn particle trail between primary target and chained target
            Vector direction = targetLoc.toVector().subtract(primaryLoc.toVector());
            double distance = primaryLoc.distance(targetLoc);
            int particleCount = (int) (distance * 5); // 5 particles per block
            Particle trailParticle = isRanged ? Particle.END_ROD : Particle.SWEEP_ATTACK; // Use END_ROD for arrow trail
                                                                                          // effect

            for (int i = 0; i <= particleCount; i++) {
                double ratio = (double) i / particleCount;
                Location point = primaryLoc.clone().add(direction.clone().multiply(ratio));
                target.getWorld().spawnParticle(trailParticle, point, 1, 0, 0, 0, 0);
            }

            // Additional impact particles at the chained target
            target.getWorld().spawnParticle(Particle.CRIT, targetLoc, 10, 0.3, 0.3, 0.3, 0.1);

            // Play sound effect (use bow sound for ranged)
            Sound chainSound = isRanged ? Sound.ITEM_CROSSBOW_SHOOT : Sound.ENTITY_PLAYER_ATTACK_SWEEP;
            target.getWorld().playSound(targetLoc, chainSound, 0.7f, 1.2f);

            // Schedule the next chain hit with a delay
            final int finalNumHits = numHits;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                applyChainAttack(player, target, originalDamage, combatLevel, finalNumHits, hitTargets, isRanged);
            }, 2L);
        }

        target.removeMetadata("custom_chain_sweep", plugin);

        // Notify player about chain hit
        player.sendMessage(ChatColor.GOLD + "⚔ Chain Hit! " + ChatColor.YELLOW + "Dealt " +
                ChatColor.RED + String.format("%.1f", finalDamage) +
                ChatColor.YELLOW + " damage to " + target.getName());

    }
}