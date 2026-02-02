package SurvivalHard.listeners.abilitylisteners;

import SurvivalHard.SurvivalHard;
import SurvivalHard.managers.SkillManager;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.Particle;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.bukkit.metadata.FixedMetadataValue;
import java.util.HashSet;
import java.util.ArrayList;
import org.bukkit.event.entity.EntityDeathEvent;
import SurvivalHard.constants.SkillBonuses;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.attribute.Attribute;
import SurvivalHard.utils.ItemTypeUtils;

import java.util.Set;

public class ShockwaveListener implements Listener {

    private final SurvivalHard plugin;
    private final SkillBonuses skillBonuses;
    private final Map<UUID, Long> shockwaveCooldowns = new HashMap<>();
    private final SkillManager skillManager;
    private final ItemTypeUtils itemTypeUtils;

    public ShockwaveListener(SurvivalHard plugin, SkillBonuses skillBonuses, SkillManager skillManager, ItemTypeUtils itemTypeUtils) {
        this.plugin = plugin;
        this.skillBonuses = skillBonuses;
        this.skillManager = skillManager;
        this.itemTypeUtils = itemTypeUtils;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void shockwaveListener(PlayerInteractEvent event) {
        if (event.getAction() != Action.LEFT_CLICK_AIR) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack heldItem = player.getInventory().getItemInMainHand();
        int combatLevel = skillManager.getSkillLevel(player, SkillManager.COMBAT);

        // Check for shockwave first (melee ability)
        if (itemTypeUtils.isMeleeWeapon(heldItem) && player.isSneaking() && skillBonuses.hasShockwave(combatLevel)) {
            UUID playerId = player.getUniqueId();
            long currentTime = System.currentTimeMillis();

            // Check cooldown
            if (shockwaveCooldowns.containsKey(playerId)) {
                long lastUse = shockwaveCooldowns.get(playerId);
                if (currentTime - lastUse < skillBonuses.getShockwaveCooldown()) {
                    long remainingCooldown = (skillBonuses.getShockwaveCooldown() - (currentTime - lastUse)) / 1000;
                    player.sendMessage(ChatColor.RED + "Shockwave on cooldown! " + remainingCooldown + "s remaining");
                    return;
                }
            }

            // Set cooldown
            shockwaveCooldowns.put(playerId, currentTime);

            // Activate shockwave
            activateShockwave(player);
            player.sendMessage(ChatColor.GOLD + "🌊 " + ChatColor.YELLOW + "Shockwave activated!");
            return;
        }
    }
    // New method to activate the shockwave
    private void activateShockwave(Player player) {
        Location origin = player.getLocation();
        double range = skillBonuses.getShockwaveRange();
        double speed = skillBonuses.getShockwaveSpeed();

        // Play activation sound and visual effects
        origin.getWorld().playSound(origin, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.8f);
        origin.getWorld().spawnParticle(Particle.EXPLOSION, origin, 1);

        // Move hitEntities to method scope
        Set<LivingEntity> hitEntities = new HashSet<>();

        // Start shockwave expansion
        plugin.getServer().getScheduler().runTaskTimer(plugin, new Runnable() {
            double currentRadius = 0.0;

            @Override
            public void run() {
                if (currentRadius >= range) {
                    return;
                }

                currentRadius += speed;

                // Create ring of particles for the shockwave
                for (double theta = 0; theta < 2 * Math.PI; theta += Math.PI / 16) {
                    double x = origin.getX() + currentRadius * Math.cos(theta);
                    double z = origin.getZ() + currentRadius * Math.sin(theta);
                    Location particleLoc = new Location(origin.getWorld(), x, origin.getY() + 0.2, z);
                    origin.getWorld().spawnParticle(Particle.SONIC_BOOM, particleLoc, 1);
                }

                // Damage entities within the shockwave ring
                double ringWidth = speed * 2; // Make the damage ring a bit wider than the speed
                origin.getWorld().getNearbyEntities(origin, currentRadius, 3, currentRadius)
                        .stream()
                        .filter(entity -> entity instanceof LivingEntity && entity != player)
                        .map(entity -> (LivingEntity) entity)
                        .filter(target -> {
                            double distance = target.getLocation().distance(origin);
                            return distance <= currentRadius && distance > currentRadius - ringWidth
                                    && !hitEntities.contains(target);
                        })
                        .forEach(target -> {
                            // Calculate damage: flat + percentage of max health
                            double maxHealth = target.getAttribute(Attribute.MAX_HEALTH).getValue();
                            double flatDamage = skillBonuses.getShockwaveBaseDamage();
                            double percentDamage = skillBonuses.getShockwavePercentDamage();

                            // Apply damage and knockback
                            double absoluteDamage = maxHealth * percentDamage;
                            double remainingHealth = Math.max(0, target.getHealth() - absoluteDamage);
                            target.setHealth(remainingHealth);
                            
                            if (remainingHealth <= 0) {
                                // Handle death event
                                DamageSource source = DamageSource.builder(DamageType.MOB_ATTACK).build();
                                EntityDeathEvent deathEvent = new EntityDeathEvent(target, source, new ArrayList<>());
                                plugin.getServer().getPluginManager().callEvent(deathEvent);
                            }

                            // Add the metadata to the target to prevent double damage
                            target.setMetadata("shockwave_hit", new FixedMetadataValue(plugin, true));
                            
                            // Apply flat damage
                            target.damage(flatDamage, player);

                            target.removeMetadata("shockwave_hit", plugin);

                            Vector knockback = target.getLocation().toVector().subtract(origin.toVector()).normalize();
                            knockback.setY(0.3); // Add upward component
                            knockback.multiply(1.5); // Knockback strength
                            target.setVelocity(knockback);

                            // Visual effects on hit
                            target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1, 0), 15, 0.5,
                                    0.5, 0.5, 0.1);
                            target.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_HURT, 1.0f, 1.0f);

                            hitEntities.add(target);

                            // Notify player
                            player.sendMessage(ChatColor.GOLD + "🌊 Shockwave hit " + target.getName() + "!");
                        });
            }
        }, 0L, 3L);
    }

    


}
