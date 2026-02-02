package SurvivalHard.listeners.itemlisteners.toollisteners;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.entity.Player;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.util.Vector;
import org.bukkit.util.EulerAngle;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.bukkit.ChatColor;
import org.bukkit.Sound;

import SurvivalHard.SurvivalHard;

/**
 * Listener for handling boomerang throwing mechanics.
 * When thrown, the boomerang appears as a rotating stick on an invisible armor stand.
 */
public class BoomerangListener implements Listener {

    // Track players on cooldown to prevent spam throwing
    private final Set<Player> cooldownPlayers = new HashSet<>();
    // Track active boomerangs per player
    private final Map<Player, ArmorStand> activeBoomerangs = new HashMap<>();
    
    // Configuration constants
    private static final long COOLDOWN_TICKS = 40; // 2 seconds
    private static final double THROW_SPEED = 1.2; // Blocks per tick
    private static final double MAX_DISTANCE = 20.0; // Max distance before returning
    private static final double ROTATION_SPEED = Math.PI / 4; // Radians per tick (45 degrees)
    private static final double PICKUP_DISTANCE = 1.5; // Distance to catch returning boomerang
    private static final double DAMAGE = 4.0; // Damage dealt to entities

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        // Check if the item is a boomerang
        if (item == null || !isBoomerang(item)) {
            return;
        }

        // Check cooldown
        if (cooldownPlayers.contains(player)) {
            player.sendMessage(ChatColor.RED + "Boomerang is on cooldown!");
            return;
        }

        // Check if player already has an active boomerang
        if (activeBoomerangs.containsKey(player)) {
            player.sendMessage(ChatColor.RED + "Wait for your boomerang to return!");
            return;
        }

        // Cancel the event to prevent normal item use
        event.setCancelled(true);

        // Start cooldown
        cooldownPlayers.add(player);
        new BukkitRunnable() {
            @Override
            public void run() {
                cooldownPlayers.remove(player);
            }
        }.runTaskLater(SurvivalHard.getInstance(), COOLDOWN_TICKS);

        // Throw the boomerang
        throwBoomerang(player);
    }

    /**
     * Check if the given ItemStack is a boomerang.
     */
    private boolean isBoomerang(ItemStack item) {
        if (item.getType() != Material.STICK) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return false;
        }
        // Check if the display name contains "Boomerang"
        return meta.getDisplayName().toLowerCase().contains("boomerang");
    }

    /**
     * Throws the boomerang from the player's position.
     * Creates an invisible armor stand with a rotating stick that flies forward
     * and then returns to the player.
     */
    private void throwBoomerang(Player player) {
        // Get throw direction from player's eye location
        Location startLoc = player.getEyeLocation();
        Vector direction = startLoc.getDirection().normalize();
        
        // Spawn invisible armor stand
        ArmorStand armorStand = (ArmorStand) player.getWorld().spawnEntity(
            startLoc.clone().add(direction), EntityType.ARMOR_STAND
        );
        
        // Configure armor stand to be invisible
        armorStand.setVisible(false);
        armorStand.setGravity(false);
        armorStand.setInvulnerable(true);
        armorStand.setSmall(true);
        armorStand.setMarker(true); // No hitbox
        armorStand.setBasePlate(false);
        armorStand.setArms(true);
        
        // Put a stick in the armor stand's right hand
        ItemStack stick = new ItemStack(Material.STICK);
        armorStand.getEquipment().setItemInMainHand(stick);
        
        // Track the boomerang
        activeBoomerangs.put(player, armorStand);
        
        // Play throw sound
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1.0f, 1.2f);
        player.sendMessage(ChatColor.YELLOW + "You threw the boomerang!");

        // Start the flight animation
        new BukkitRunnable() {
            private double distanceTraveled = 0;
            private boolean returning = false;
            private double rotationAngle = 0;
            private Location currentLoc = startLoc.clone();
            private int ticksAlive = 0;
            private static final int MAX_TICKS = 200; // Safety timeout (10 seconds)

            @Override
            public void run() {
                ticksAlive++;
                
                // Safety check - remove after max time
                if (ticksAlive >= MAX_TICKS || !player.isOnline()) {
                    cleanup();
                    return;
                }

                // Check if armor stand still exists
                if (armorStand == null || armorStand.isDead()) {
                    cleanup();
                    return;
                }

                // Update rotation - rotate the arm holding the stick
                rotationAngle += ROTATION_SPEED;
                if (rotationAngle > 2 * Math.PI) {
                    rotationAngle -= 2 * Math.PI;
                }
                
                // Set right arm rotation to create spinning effect
                armorStand.setRightArmPose(new EulerAngle(rotationAngle, 0, Math.PI / 4));

                // Calculate movement
                Vector moveDir;
                if (!returning) {
                    // Flying forward
                    moveDir = direction.clone().multiply(THROW_SPEED);
                    distanceTraveled += THROW_SPEED;
                    
                    // Check if should start returning
                    if (distanceTraveled >= MAX_DISTANCE) {
                        returning = true;
                        player.getWorld().playSound(currentLoc, Sound.BLOCK_NOTE_BLOCK_CHIME, 0.5f, 1.5f);
                    }
                } else {
                    // Returning to player
                    Location playerLoc = player.getLocation().add(0, 1, 0); // Aim at player's chest
                    moveDir = playerLoc.toVector().subtract(currentLoc.toVector()).normalize().multiply(THROW_SPEED);
                    
                    // Check if close enough to player to catch
                    if (currentLoc.distance(playerLoc) <= PICKUP_DISTANCE) {
                        player.sendMessage(ChatColor.GREEN + "You caught the boomerang!");
                        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
                        cleanup();
                        return;
                    }
                }

                // Move the armor stand
                currentLoc.add(moveDir);
                armorStand.teleport(currentLoc);

                // Spawn particles for visual trail
                player.getWorld().spawnParticle(Particle.CRIT, currentLoc, 2, 0.1, 0.1, 0.1, 0);

                // Check for entity collisions and deal damage
                armorStand.getWorld().getNearbyEntities(currentLoc, 1, 1, 1).forEach(entity -> {
                    if (entity instanceof Player && entity.equals(player)) {
                        return; // Don't damage the thrower
                    }
                    if (entity instanceof ArmorStand) {
                        return; // Don't interact with other armor stands
                    }
                    if (entity instanceof org.bukkit.entity.LivingEntity livingEntity) {
                        // Deal damage to living entities
                        livingEntity.damage(DAMAGE, player);
                        livingEntity.getWorld().playSound(livingEntity.getLocation(), 
                            Sound.ENTITY_PLAYER_ATTACK_STRONG, 1.0f, 1.0f);
                        
                        // Start returning after hitting an entity
                        if (!returning) {
                            returning = true;
                            player.getWorld().playSound(currentLoc, Sound.BLOCK_NOTE_BLOCK_CHIME, 0.5f, 1.5f);
                        }
                    }
                });
            }

            private void cleanup() {
                if (armorStand != null && !armorStand.isDead()) {
                    armorStand.remove();
                }
                activeBoomerangs.remove(player);
                cancel();
            }
        }.runTaskTimer(SurvivalHard.getInstance(), 0L, 1L); // Run every tick
    }
}
