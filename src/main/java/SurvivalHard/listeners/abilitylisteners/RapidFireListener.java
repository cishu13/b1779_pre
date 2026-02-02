package SurvivalHard.listeners.abilitylisteners;

import SurvivalHard.SurvivalHard;
import SurvivalHard.managers.SkillManager;
import SurvivalHard.utils.ItemTypeUtils;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.Particle;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.metadata.FixedMetadataValue;
import SurvivalHard.constants.SkillBonuses;

import org.bukkit.entity.Arrow; // Added for arrow handling
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.entity.AbstractArrow.PickupStatus;


public class RapidFireListener implements Listener {
    private final SurvivalHard plugin;
    private final SkillBonuses skillBonuses;
    private final SkillManager skillManager;
    private final Map<UUID, Long> rapidFireCooldowns = new HashMap<>();
    private final ItemTypeUtils itemTypeUtils;

    public RapidFireListener(SurvivalHard plugin, SkillBonuses skillBonuses, SkillManager skillManager, ItemTypeUtils itemTypeUtils) {
        this.plugin = plugin;
        this.skillBonuses = skillBonuses;
        this.skillManager = skillManager;
        this.itemTypeUtils = itemTypeUtils;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        // Handle rapid fire arrow hits
        if (event.getDamager() instanceof Arrow) {
            Arrow arrow = (Arrow) event.getDamager();
            if (arrow.hasMetadata("rapid_fire_arrow") && arrow.getShooter() instanceof Player) {
                Player player = (Player) arrow.getShooter();
                int combatLevel = arrow.getMetadata("combat_level").get(0).asInt();

                // Apply AoE damage
                applyAoEDamage(player, event.getEntity().getLocation(), event.getFinalDamage(), combatLevel);

                // Visual effects for AoE
                Location hitLocation = event.getEntity().getLocation();
                hitLocation.getWorld().spawnParticle(Particle.EXPLOSION, hitLocation, 1);
                hitLocation.getWorld().spawnParticle(Particle.FLAME, hitLocation, 20, 2.0, 1.0, 2.0, 0.1);
                hitLocation.getWorld().playSound(hitLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.2f);

                player.sendMessage(ChatColor.GOLD + "💥 " + ChatColor.YELLOW + "Rapid Fire AoE hit!");
            }
        }
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void rapidFireListener(PlayerInteractEvent event) {
        if (event.getAction() != Action.LEFT_CLICK_AIR) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack heldItem = player.getInventory().getItemInMainHand();
        int combatLevel = skillManager.getSkillLevel(player, SkillManager.COMBAT);

        if (itemTypeUtils.isRangedWeapon(heldItem) && skillBonuses.hasRapidFire(combatLevel)) {
            UUID playerId = player.getUniqueId();
            long currentTime = System.currentTimeMillis();

            // Check cooldown
            if (rapidFireCooldowns.containsKey(playerId)) {
                long lastUse = rapidFireCooldowns.get(playerId);
                long abilityTime = 50 * (skillBonuses.getRapidFireDelay() * skillBonuses.getRapidFireArrows());
                if (currentTime - lastUse < skillBonuses.getRapidFireCooldown() + abilityTime) {
                    long remainingCooldown = (skillBonuses.getRapidFireCooldown() + abilityTime
                            - (currentTime - lastUse)) / 1000;
                    if (currentTime - lastUse > abilityTime) {
                        player.sendMessage(
                                ChatColor.RED + "Rapid Fire on cooldown! " + remainingCooldown + "s remaining");
                    }
                    return;
                }
            }

            // Set cooldown
            rapidFireCooldowns.put(playerId, currentTime);

            // Cancel the original arrow
            event.setCancelled(true);

            // Start rapid fire sequence
            activateRapidFire(player, combatLevel);

            player.sendMessage(ChatColor.GOLD + "🏹 " + ChatColor.YELLOW + "Rapid Fire activated!");
        }
    }


    private void applyAoEDamage(Player player, Location center, double baseDamage, int combatLevel) {
        double aoeRange = skillBonuses.getAoERange();
        double aoeDamage = baseDamage * skillBonuses.getAoEDamageMultiplier();

        center.getWorld().getNearbyEntities(center, aoeRange, aoeRange, aoeRange)
                .stream()
                .filter(entity -> entity instanceof LivingEntity && entity != player)
                .map(entity -> (LivingEntity) entity)
                .forEach(target -> {
                    double distance = target.getLocation().distance(center);
                    if (distance <= aoeRange) {
                        // Damage falloff based on distance
                        double damageMultiplier = 1.0 - (distance / aoeRange * 0.5);
                        double finalDamage = aoeDamage * damageMultiplier;

                        target.damage(finalDamage, player);

                        // Visual effect on each target
                        target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1, 0), 5, 0.3, 0.3,
                                0.3, 0.1);
                    }
            });
    }

    private void startHomingBehavior(Arrow arrow, Player player) {
        final double homingRange = skillBonuses.getHomingRange();
        plugin.getServer().getScheduler().runTaskTimer(plugin, new Runnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (arrow.isDead() || arrow.isOnGround() || ticks > 100) {
                    return;
                }

                final LivingEntity finalTarget = findNearestEnemy(arrow, homingRange);
                if (finalTarget == null) {
                    return;
                }
                // Update arrow trajectory towards target
                Vector direction = finalTarget.getEyeLocation().toVector().subtract(arrow.getLocation().toVector())
                        .normalize();
                Vector currentVelocity = arrow.getVelocity();
                Vector newVelocity = currentVelocity.add(direction.multiply(0.3)).normalize()
                        .multiply(currentVelocity.length());
                arrow.setVelocity(newVelocity);

                ticks++;
            }
        }, 1L, 1L);
    }

    private void startArrowTrail(Arrow arrow) {
        plugin.getServer().getScheduler().runTaskTimer(plugin, new Runnable() {
            @Override
            public void run() {
                if (arrow.isDead() || arrow.isOnGround()) {
                    return;
                }

                arrow.getWorld().spawnParticle(Particle.END_ROD, arrow.getLocation(), 2, 0.1, 0.1, 0.1, 0.01);
            }
        }, 1L, 1L);
    }

    private LivingEntity findNearestEnemy(Arrow arrow, double range) {
        return arrow.getNearbyEntities(range, range, range)
                .stream()
                .filter(entity -> entity instanceof LivingEntity && entity != arrow.getShooter())
                .map(entity -> (LivingEntity) entity)
                .min((a, b) -> Double.compare(
                        a.getLocation().distance(arrow.getLocation()),
                        b.getLocation().distance(arrow.getLocation())))
                .orElse(null);
    }

    private void fireHomingArrow(Player player, int combatLevel) {
        // Find nearest enemy within homing range

        Arrow arrow = player.launchProjectile(Arrow.class);
        arrow.setPickupStatus(PickupStatus.DISALLOWED);
        arrow.setDamage(arrow.getDamage() * skillBonuses.getRapidFireDamageMultiplier());

        // Mark arrow as rapid fire arrow
        arrow.setMetadata("rapid_fire_arrow", new FixedMetadataValue(plugin, true));
        arrow.setMetadata("combat_level", new FixedMetadataValue(plugin, combatLevel));

        // Calculate homing trajectory - FIX: Use player's look direction instead of
        // zero vector
        Vector direction = player.getEyeLocation().getDirection();
        arrow.setVelocity(direction.multiply(2.0));

        // Add homing behavior
        startHomingBehavior(arrow, player);

        // Add particle trail
        startArrowTrail(arrow);
    }

    private void activateRapidFire(Player player, int combatLevel) {
        int arrowCount = skillBonuses.getRapidFireArrows();
        long delay = skillBonuses.getRapidFireDelay();

        for (int i = 0; i < arrowCount; i++) {
            final int arrowIndex = i;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline() && !player.isDead()
                        && itemTypeUtils.isRangedWeapon(player.getInventory().getItemInMainHand())) {
                    fireHomingArrow(player, combatLevel);

                    // Visual and sound effects
                    player.getWorld().spawnParticle(Particle.FLAME, player.getEyeLocation(), 1, 0.2, 0.2, 0.2, 0.05);
                    player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1.0f,
                            1.5f + (arrowIndex * 0.1f));
                }
            }, delay * i);
        }
    }



}
