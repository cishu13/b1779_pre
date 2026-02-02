package SurvivalHard.events;

import SurvivalHard.SurvivalHard;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.entity.MagmaCube;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MeteorShowerEvent {
    private final SurvivalHard plugin;
    private final World world;
    private final Player targetPlayer;
    private final Random random;
    private final List<Meteor> activeMeteors;
    private static final int METEOR_COUNT = 16; // Number of meteors in shower
    private static final int EVENT_DURATION = 300; // 15 seconds (300 ticks)
    private static final int METEOR_SPAWN_RADIUS = 96; // Radius around player/world spawn
    private static final int METEOR_HEIGHT = 96; // Height above ground to spawn meteors
    private static final int MAX_LIFE = 100;
    private static final long END_TIME = 0;

    public MeteorShowerEvent(SurvivalHard plugin, World world, Player targetPlayer) {
        this.plugin = plugin;
        this.world = world;
        this.targetPlayer = targetPlayer;
        this.random = new Random();
        this.activeMeteors = new ArrayList<>();
    }

    public void start() {
        // Announce the event
        announceEvent();

        // Spawn meteors over time
        new BukkitRunnable() {
            int ticksElapsed = 0;
            int meteorsSpawned = 0;

            @Override
            public void run() {
                // End the event if it reaches the duration or becomes morning or if all meteors have spawned
                if (ticksElapsed >= EVENT_DURATION || world.getTime() >= END_TIME && world.getTime() < 12000 || meteorsSpawned >= METEOR_COUNT) {
                    cleanupAllMeteors();
                    this.cancel();
                    return;
                }

                // Spawn meteors at random intervals
                if (random.nextInt(20) == 0) {
                    spawnMeteor();
                    meteorsSpawned++;
                }

                // Update existing meteors
                updateMeteors();

                ticksElapsed++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void announceEvent() {
        String message = ChatColor.GOLD + "⭐ " + ChatColor.YELLOW + "A meteor shower illuminates the night sky!"
                + ChatColor.GOLD + " ⭐";

        if (targetPlayer != null) {
            // Announce to players near the target
            for (Player player : world.getPlayers()) {
                if (player.getLocation().distance(targetPlayer.getLocation()) <= 256) {
                    player.sendMessage(message);
                    player.playSound(player.getLocation(), Sound.AMBIENT_CAVE, 0.5f, 0.1f);
                }
            }
        } else {
            // Announce to all players in the world
            for (Player player : world.getPlayers()) {
                player.sendMessage(message);
                player.playSound(player.getLocation(), Sound.AMBIENT_CAVE, 0.5f, 0.1f);
            }
        }
    }

    private void spawnMeteor() {
        Location spawnLocation = getRandomSpawnLocation();
        if (spawnLocation == null)
            return;

        Meteor meteor = new Meteor(spawnLocation);
        activeMeteors.add(meteor);
    }

    private Location getRandomSpawnLocation() {
        Location center;

        if (targetPlayer != null) {
            center = targetPlayer.getLocation();
        } else {
            center = world.getSpawnLocation();
        }

        // Random location within radius
        double angle = random.nextDouble() * 2 * Math.PI;
        double distance = random.nextDouble() * METEOR_SPAWN_RADIUS;

        double x = center.getX() + Math.cos(angle) * distance;
        double z = center.getZ() + Math.sin(angle) * distance;
        double y = world.getHighestBlockYAt((int) x, (int) z) + METEOR_HEIGHT;

        return new Location(world, x, y, z);
    }

    private void updateMeteors() {
        activeMeteors.removeIf(meteor -> {
            meteor.update();
            if (meteor.isFinished()) {
                meteor.cleanup();
                return true;
            }
            return false;
        });
    }

    private void cleanupAllMeteors() {
        // Clean up all remaining meteors
        for (Meteor meteor : activeMeteors) {
            meteor.cleanup();
        }
        activeMeteors.clear();

        // Also clean up any remaining magma cube entities that might be from this event
        for (MagmaCube entity : world.getEntitiesByClass(MagmaCube.class)) {
            if (entity.isGlowing() && !entity.hasAI() && entity.isInvulnerable()) {
                entity.remove();
            }
        }
    }



    private class Meteor {
        private Location location;
        private Vector velocity;
        private int life;
        private final int maxLife = MAX_LIFE; // 5 seconds
        private boolean hasImpacted = false;
        private MagmaCube meteor;
        private int size;

        public Meteor(Location startLocation) {
            this.location = startLocation.clone();
            // 45-degree angle trajectory with random direction
            double angle = random.nextDouble() * 2 * Math.PI; // Random horizontal direction
            double speed = 2.0 + random.nextDouble() * 0.5; // Speed between 1.0 and 1.5

            // Calculate velocity components for 45-degree angle
            // At 45 degrees, horizontal and vertical components are equal
            double horizontalSpeed = speed * Math.cos(Math.PI / 2.5);
            double verticalSpeed = -speed * Math.sin(Math.PI / 2.5);

            this.velocity = new Vector(
                    Math.cos(angle) * horizontalSpeed, // X component
                    verticalSpeed, // Y component (downward)
                    Math.sin(angle) * horizontalSpeed // Z component
            );
            this.meteor = (MagmaCube) world.spawnEntity(location, EntityType.MAGMA_CUBE);
            // this.meteor.setAI(false);

            this.size = getSize();
            meteor.setAI(false);
            meteor.setGravity(false);
            meteor.setSize(size);
            meteor.setInvulnerable(true);
            meteor.setInvisible(false);
            meteor.setCanPickupItems(false);
            meteor.setGlowing(true);

            meteor.setVelocity(velocity); // Set initial velocity once
            this.life = 0;
        }

        private int getSize() {
            int roll = random.nextInt(100);
            if (roll < 60)
                return 1; // 60% chance size 1 (tiny)
            else if (roll < 90)
                return 2; // 30% chance size 2 (small)
            else if (roll < 98)
                return 3; // 8% chance size 3 (medium)
            else
                return 4; // 2% chance size 4 (massive meteor)
        }

        public void update() {
            life++;

            // Check if meteor entity is still valid
            if (meteor == null || meteor.isDead()) {
                hasImpacted = true;
                return;
            }

            location = meteor.getLocation().add(velocity);
            if (!location.getChunk().isLoaded()) {
                cleanup();
                return;
            }

            meteor.teleport(location);

            createVisualEffects();
            if (!hasImpacted && location.getY() <= world.getHighestBlockYAt(location) + 1
                    || location.getBlock().getType() != Material.AIR || life >= maxLife) {
                impact();
                hasImpacted = true;
            }
        }

        private void createVisualEffects() {
            // Main meteor particle (visible from far away)
            world.spawnParticle(Particle.FLAME, location, 3, 0.1, 0.1, 0.1, 0.02);
            world.spawnParticle(Particle.LAVA, location, 1, 0.05, 0.05, 0.05, 0);

            // Trail effect
            Location trailLoc = location.clone().subtract(velocity.clone().multiply(0.5));
            world.spawnParticle(Particle.SMOKE, trailLoc, 2, 0.1, 0.1, 0.1, 0.01);
            world.spawnParticle(Particle.FIREWORK, trailLoc, 1, 0.1, 0.1, 0.1, 0.05);

            // Glowing effect for visibility
            world.spawnParticle(Particle.END_ROD, location, 1, 0, 0, 0, 0);

            // Sound effect (audible from distance)
            if (life % 10 == 0) { // Every half second
                world.playSound(location, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 0.3f, 0.1f);
            }
        }

        private void impact() {
            meteor.remove();
            Location groundLoc = new Location(world, location.getX(),
                    world.getHighestBlockYAt(location), location.getZ());

            world.createExplosion(groundLoc, size * 4.0f, true, true);
        }

        public void cleanup() {
            if (meteor != null && !meteor.isDead()) {
                meteor.remove();
            }
            meteor = null;
        }

        public boolean isFinished() {
            return life >= maxLife || hasImpacted;
        }
    }
}