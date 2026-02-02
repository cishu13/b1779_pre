package SurvivalHard.listeners.entitylisteners;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.bukkit.Sound;
import org.bukkit.World;
import SurvivalHard.SurvivalHard;
import SurvivalHard.utils.AStarPathfinder;

import java.util.*;

public class CreeperTrailListener implements Listener {
    private final SurvivalHard plugin;
    private final Map<UUID, List<ParticleTrail>> activeTrails = new HashMap<>();
    private final Map<UUID, BukkitTask> trailTasks = new HashMap<>();
    private static final int MAX_TRAILS_PER_CREEPER = 3; // Limit concurrent trails per creeper

    public CreeperTrailListener(SurvivalHard plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onCreeperTarget(EntityTargetEvent event) {
        if (!(event.getEntity() instanceof Creeper) || !(event.getTarget() instanceof Player)) {
            return;
        }

        if (event.getReason() != EntityTargetEvent.TargetReason.CLOSEST_PLAYER) {
            return;
        }
        Creeper creeper = (Creeper) event.getEntity();
        Player target = (Player) event.getTarget();

        // Get difficulty level from creeper metadata
        int difficultyLevel = 1;
        List<MetadataValue> metadata = creeper.getMetadata("difficulty");
        if (!metadata.isEmpty()) {
            difficultyLevel = metadata.get(0).asInt();
        }

        // Start spawning trails when creeper targets player
        if (event.getTarget() != null) {
            startTrailSpawning(creeper, target, difficultyLevel);
        } else {
            // Stop trails when creeper loses target
            stopTrailSpawning(creeper);
        }
    }

    private void startTrailSpawning(Creeper creeper, Player target, int difficultyLevel) {
        UUID creeperUUID = creeper.getUniqueId();

        // Stop existing trails for this creeper
        stopTrailSpawning(creeper);

        int spawnInterval = Math.max(200 - (difficultyLevel * 20), 10); // Scale based on difficulty

        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                if (creeper.isDead() || !creeper.isValid() || creeper.getTarget() != target || target == null || target.isDead()) {
                    stopTrailSpawning(creeper);
                    cancel();
                    return;
                }

                // Check if we're at the trail limit for this creeper
                List<ParticleTrail> trails = activeTrails.get(creeperUUID);
                if (trails != null && trails.size() >= MAX_TRAILS_PER_CREEPER) {
                    return; // Skip spawning if at limit
                }

                // Spawn a new trail
                spawnParticleTrail(creeper, target, difficultyLevel);
            }
        }.runTaskTimer(plugin, 0, spawnInterval);

        trailTasks.put(creeperUUID, task);
        activeTrails.put(creeperUUID, new ArrayList<>());
    }

    private void stopTrailSpawning(Creeper creeper) {
        UUID creeperUUID = creeper.getUniqueId();

        // Cancel the spawning task
        BukkitTask task = trailTasks.remove(creeperUUID);
        if (task != null) {
            task.cancel();
        }

        // Clean up active trails
        List<ParticleTrail> trails = activeTrails.remove(creeperUUID);
        if (trails != null) {
            trails.forEach(trail -> trail.cleanup());
        }
    }

    private void spawnParticleTrail(Creeper creeper, Player target, int difficultyLevel) {
        Location startLoc = creeper.getLocation().clone();
        // Offset slightly so the particle is centred inside the block space
        startLoc.setY(startLoc.getBlockY() + 0.5);

        ParticleTrail trail = new ParticleTrail(startLoc, target, difficultyLevel);

        List<ParticleTrail> trails = activeTrails.get(creeper.getUniqueId());
        if (trails != null) {
            trails.add(trail);
            trail.start();
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.LEFT_CLICK_AIR && event.getAction() != Action.LEFT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection();

        // Check if player is looking at a particle trail within 3 blocks
        for (List<ParticleTrail> trails : activeTrails.values()) {
            trails.removeIf(trail -> {
                if (trail.isNearLocation(eyeLoc, direction, 3.0)) {
                    trail.destroy();
                    return true;
                }
                return false;
            });
        }
    }

    private class ParticleTrail {
        private final Location startLocation;
        private Location currentLocation;
        private final Player target;
        private final int difficultyLevel;
        private BukkitTask moveTask;
        private final double speed;
        private boolean destroyed = false;
        private World world;
        private java.util.List<Location> path;
        private int pathIndex = 0;
        private Location lastTargetLoc;
        private int pathRecalculationTicks = 0;
        private static final int PATH_RECALCULATION_INTERVAL = 20; // Recalculate path every 20 ticks (1 second)

        public ParticleTrail(Location start, Player target, int difficultyLevel) {
            this.startLocation = start.clone();
            this.currentLocation = start.clone();
            this.target = target;
            this.difficultyLevel = difficultyLevel;
            this.speed = 0.3 + (difficultyLevel * 0.1);
            this.world = start.getWorld();

            recalculatePath(this.startLocation, target.getLocation());
            this.lastTargetLoc = target.getLocation().clone();
        }

        private void recalculatePath(Location from, Location to) {
            java.util.List<Location> computed = AStarPathfinder.findPath(from, to, 1000);
            if (computed == null || computed.isEmpty()) {
                computed = java.util.Arrays.asList(from.clone(), to.clone());
            }
            this.path = computed;
            this.pathIndex = 0;
        }

        public void start() {
            moveTask = new BukkitRunnable() {
                @Override
                public void run() {
                    if (destroyed || target == null || !target.isOnline()) {
                        cleanup();
                        return;
                    }

                    // Throttle path recalculation to reduce performance impact
                    pathRecalculationTicks++;
                    if (pathRecalculationTicks >= PATH_RECALCULATION_INTERVAL) {
                        pathRecalculationTicks = 0;

                        // Only recalculate if player has moved significantly
                        if (target.getLocation().distance(lastTargetLoc) > 2) {
                            lastTargetLoc = target.getLocation().clone();
                            recalculatePath(currentLocation, lastTargetLoc);
                        }
                    }

                    if (pathIndex >= path.size()) {
                        return;
                    }
                    // Check if we are close enough to the target to explode
                    if (currentLocation.distance(target.getLocation()) < 1.5) {
                        explode();
                        cleanup();
                        return;
                    }

                    // Move towards next waypoint
                    Location targetWaypoint = path.get(pathIndex);
                    org.bukkit.util.Vector direction = targetWaypoint.clone().subtract(currentLocation).toVector();
                    double distance = direction.length();

                    if (distance < speed) {
                        // We have reached the waypoint – snap to it and advance.
                        currentLocation = targetWaypoint.clone();
                        pathIndex++;
                    } else {
                        direction.normalize().multiply(speed);
                        currentLocation.add(direction);
                    }

                    // Visual particle effect so the trail can be seen.
                    world.spawnParticle(Particle.SMOKE, currentLocation, 10, 0.1, 0.1, 0.1, 0);

                    // Safety – if the trail travels too far, clean up.
                    if (currentLocation.distance(startLocation) > 32) {
                        cleanup();
                        return;
                    }
                }
            }.runTaskTimer(plugin, 0, 2); // Update every 2 ticks for smooth movement
        }

        public boolean isNearLocation(Location eyeLoc, Vector direction, double maxDistance) {
            // Check if the eye location + direction vector passes near the current trail
            // location
            for (double d = 0; d <= maxDistance; d += 0.5) {
                Location checkLoc = eyeLoc.clone().add(direction.clone().multiply(d));
                if (checkLoc.distance(currentLocation) < 1.0) {
                    return true;
                }
            }
            return false;
        }

        public void destroy() {
            destroyed = true;
            // Create destruction effect
            currentLocation.getWorld().spawnParticle(Particle.EXPLOSION, currentLocation, 5, 0.3, 0.3, 0.3, 0.1);
            cleanup();
        }

        private void explode() {
            if (destroyed)
                return;
            World world = currentLocation.getWorld();
            // Create explosion effect
            world.spawnParticle(Particle.EXPLOSION, currentLocation, 1);
            world.spawnParticle(Particle.FLAME, currentLocation, 20, 5, 0.5, 5, 0.1);

            // Play explosion sound
            world.playSound(currentLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

            float power = 4.0f * (difficultyLevel / 3.0f);
            world.createExplosion(currentLocation, power, false, false);
        }

        public void cleanup() {
            destroyed = true;
            if (moveTask != null) {
                moveTask.cancel();
            }
        }
    }

    // public method to cleanup all trails
    public void cleanupAll() {
        trailTasks.values().forEach(BukkitTask::cancel);
        trailTasks.clear();
        activeTrails.values().forEach(trails -> trails.forEach(ParticleTrail::cleanup));
        activeTrails.clear();
    }
}