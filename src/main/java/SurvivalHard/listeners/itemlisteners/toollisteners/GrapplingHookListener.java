package SurvivalHard.listeners.itemlisteners.toollisteners;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.entity.Player;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;
import SurvivalHard.items.tools.GrapplingHook;
// New imports for physics, tasks, and detachment
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;

import SurvivalHard.SurvivalHard;

public class GrapplingHookListener implements Listener {

    private final GrapplingHook grapplingHook;
    // New fields for tracking hooked players, their hook locations, and cooldowns
    private final Map<Player, Location> hookedPlayers = new HashMap<>();
    private final Set<Player> cooldownPlayers = new HashSet<>();
    // Constants for physics tuning (adjust as needed for realism)
    private static final double PULL_STRENGTH = 0.3; // Controls how strongly the player is pulled (0.2-1.0 for balance)
    private static final double GRAVITY_FACTOR = 1; // Custom downward pull for realistic swing (0.2-1.0 for balance)
    private static final long COOLDOWN_TICKS = 60; // 3 seconds * 20 ticks/second
    private static final double MAX_HOOK_DISTANCE = 20.0;
    private static final double DETACH_DISTANCE = 2.5;
    private static final long MAX_HOOK_DURATION_TICKS = 200; // 10 seconds
    private final Map<Player, Integer> stuckTicks = new HashMap<>();
    private static final double STUCK_VELOCITY_THRESHOLD = 0.2; // Minimum velocity to consider "moving"
    private static final int STUCK_TICK_THRESHOLD = 20; // 1 second of being stuck

    public GrapplingHookListener(GrapplingHook grapplingHook) {
        this.grapplingHook = grapplingHook;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        // Added cooldown check before proceeding
        if (item != null && grapplingHook.isGrapplingHook(item) && !cooldownPlayers.contains(player) && !hookedPlayers.containsKey(player)) {
            // Get the block the player is looking at
            Block targetBlock = player.getTargetBlock(null, (int) MAX_HOOK_DISTANCE); // 20 block range

            if (targetBlock != null && targetBlock.getType() != Material.AIR) {
                Location hookLocation = targetBlock.getLocation().add(0.5, 0.5, 0.5); // Center of the block
                hookedPlayers.put(player, hookLocation);
                player.sendMessage(ChatColor.YELLOW + "You are now grappling!");
                startGrappling(player, hookLocation); // New method to handle physics
                player.setGravity(true);
                cooldownPlayers.add(player); // Start cooldown
                Bukkit.getScheduler().runTaskLater(SurvivalHard.getInstance(), () -> cooldownPlayers.remove(player),
                        COOLDOWN_TICKS);

                // Existing particle and sound effects (unchanged, triggered on successful hook)
                player.getWorld().spawnParticle(Particle.END_ROD, hookLocation, 10, 0.3, 0.3, 0.3, 0.1);
                player.getWorld().spawnParticle(Particle.FIREWORK, hookLocation, 15, 0.2, 0.2, 0.2, 0.05);

                Location playerLocation = player.getEyeLocation();
                Vector direction = hookLocation.toVector().subtract(playerLocation.toVector()).normalize();

                for (int i = 0; i < 20; i++) {
                    Location particleLocation = playerLocation.clone().add(direction.clone().multiply(i * 0.5));
                    player.getWorld().spawnParticle(Particle.END_ROD, particleLocation, 1, 0, 0, 0, 0);
                }

                player.getWorld().playSound(player.getLocation(), Sound.BLOCK_CHAIN_BREAK, 1.0f, 1.0f);
            }
        }
    }

    // New event handler for detaching on sneak
    @EventHandler
    public void onPlayerSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        if (event.isSneaking() && hookedPlayers.containsKey(player)) {
            detachPlayer(player);
        }
    }

    // New method to start the grappling physics loop
    private void startGrappling(Player player, Location hookLocation) {
        new BukkitRunnable() {
            private int ticksElapsed = 0;

            @Override
            public void run() {
                if (player == null || !player.isOnline() || !hookedPlayers.containsKey(player) || ticksElapsed >= MAX_HOOK_DURATION_TICKS || player.isDead()) {
                    detachPlayer(player);
                    cancel();
                    return;
                }

                // Check if hook point is still valid (e.g., block not broken)
                Block currentBlock = hookLocation.getBlock();
                if (currentBlock.getType() == Material.AIR) {
                    detachPlayer(player);
                    cancel();
                    return;
                }

                // Calculate direction and distance for realistic pull
                Vector playerPos = player.getLocation().toVector();
                Vector hookPos = hookLocation.toVector();
                Vector direction = hookPos.clone().subtract(playerPos).normalize();
                double distance = playerPos.distance(hookPos);

                if (distance <= DETACH_DISTANCE) {
                    detachPlayer(player);
                    cancel();
                    return;
                }

                // Velocity represents the player's momentum
                Vector velocity = player.getVelocity();
                double velocityMagnitude = velocity.length();

                // Check if player is stuck
                if (velocityMagnitude < STUCK_VELOCITY_THRESHOLD) {
                    int currentStuckTicks = stuckTicks.getOrDefault(player, 0) + 1;
                    stuckTicks.put(player, currentStuckTicks);

                    if (currentStuckTicks >= STUCK_TICK_THRESHOLD) {
                        // Player is stuck - detach them
                        detachPlayer(player);
                        cancel();
                        return;
                    }
                } else {
                    // Player is moving, reset stuck counter
                    stuckTicks.put(player, 0);
                }

                Vector rope = player.getLocation().toVector().subtract(hookPos);
                Vector ropeDir = rope.clone().normalize();

                // Project velocity onto tangent plane (swing direction including gravity):
                double velDotRope = velocity.dot(ropeDir);
                Vector radialVel = ropeDir.clone().multiply(velDotRope);
                Vector tangentialVel = velocity.clone().subtract(radialVel).multiply(GRAVITY_FACTOR);

                player.setVelocity(tangentialVel.add(direction.clone().multiply(PULL_STRENGTH)));

                // Optional: Add particles along the "rope" for visual feedback during movement
                for (double i = 0; i < distance; i += 1) {
                    Location particleLoc = player.getLocation().add(direction.clone().multiply(i));
                    player.getWorld().spawnParticle(Particle.END_ROD, particleLoc, 1, 0, 0, 0, 0);
                }

                ticksElapsed++;
            }
        }.runTaskTimer(SurvivalHard.getInstance(), 0L, 1L); // Run every tick for smooth physics
    }

    // New helper method to detach the player and clean up
    private void detachPlayer(Player player) {
        player.sendMessage(ChatColor.YELLOW + "Detaching from grappling hook!");
        hookedPlayers.remove(player);
        stuckTicks.remove(player);
        player.setVelocity(player.getVelocity().setY(0.2)); // Gentle stop
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_CHAIN_BREAK, 1.0f, 1.0f);
    }
}