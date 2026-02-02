package SurvivalHard.managers;

import SurvivalHard.SurvivalHard;
import SurvivalHard.events.MeteorShowerEvent;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class EventManager {
    private final SurvivalHard plugin;
    private final Random random;
    private final Map<String, Long> lastEventTimes;
    private static final long METEOR_SHOWER_COOLDOWN = 3600000; // 1 hour in milliseconds
    private static final double METEOR_SHOWER_CHANCE = 0.1; // 10% chance per check
    
    public EventManager(SurvivalHard plugin) {
        this.plugin = plugin;
        this.random = new Random();
        this.lastEventTimes = new HashMap<>();
        startNaturalEventScheduler();
    }
    
    private void startNaturalEventScheduler() {
        new BukkitRunnable() {
            @Override
            public void run() {
                checkForNaturalEvents();
            }
        }.runTaskTimer(plugin, 6000L, 6000L); // Check every 5 minutes
    }
    
    private void checkForNaturalEvents() {
        for (World world : Bukkit.getWorlds()) {
            if (world.getEnvironment() != World.Environment.NORMAL) continue;
            
            // Check if it's night time (13000-23000 ticks)
            long time = world.getTime();
            if (time >= 13000 && time <= 23000) {
                // Check if enough time has passed since last meteor shower
                String worldKey = "meteor_" + world.getName();
                long lastTime = lastEventTimes.getOrDefault(worldKey, 0L);
                long currentTime = System.currentTimeMillis();
                
                if (currentTime - lastTime >= METEOR_SHOWER_COOLDOWN) {
                    if (random.nextDouble() < METEOR_SHOWER_CHANCE) {
                        // Trigger natural meteor shower
                        triggerMeteorShower(world, null);
                        lastEventTimes.put(worldKey, currentTime);
                    }
                }
            }
        }
    }
    
    public boolean triggerEvent(String eventName, Player targetPlayer) {
        switch (eventName.toLowerCase()) {
            case "meteorshower":
                return triggerMeteorShower(targetPlayer.getWorld(), targetPlayer);
            default:
                return false;
        }
    }
    
    private boolean triggerMeteorShower(World world, Player targetPlayer) {
        MeteorShowerEvent meteorEvent = new MeteorShowerEvent(plugin, world, targetPlayer);
        meteorEvent.start();
        return true;
    }
}