package SurvivalHard.listeners.entitylisteners;

import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.entity.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.Location;
import java.util.Random;
import java.util.List;
import org.bukkit.metadata.MetadataValue;
import java.util.Map;
import SurvivalHard.managers.ConsumableManager;
import SurvivalHard.effects.Effect;
import SurvivalHard.effects.WarriorsStew;

public class MobAttackListener implements Listener {
    private final Random random = new Random();
    private final ConsumableManager effectManager;

    public MobAttackListener(ConsumableManager effectManager) {
        this.effectManager = effectManager;
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player) && event.getEntity() instanceof Player) {
            Entity mob = event.getDamager();
            Player player = (Player) event.getEntity();
            
            // Get the difficulty of the mob that attacked the player
            int localDifficulty = 1;
            List<MetadataValue> metadata = mob.getMetadata("difficulty");
            if (metadata.size() > 0) {
                localDifficulty = (int) metadata.get(0).asInt();
            } 
            applyMobHitEffects(mob, player, localDifficulty);
        }

        // Increase incoming damage
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            Map<String, Effect> effects = effectManager.getPlayerEffects(player);
            for (Effect effect : effects.values()) {
                if (effect instanceof WarriorsStew) {
                    WarriorsStew warriorsStew = (WarriorsStew) effect;
                    event.setDamage(warriorsStew.modifyIncomingDamage(player, event.getDamage()));
                }
            }
        }
    }

    private void applyMobHitEffects(Entity mob, Player player, int difficultyLevel) {
        if (mob instanceof Zombie) {
            // Zombie: Rage Mode - Speed boost and chance to summon allies
            ((Zombie) mob).addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40 + (difficultyLevel * 20), 1));

            if (random.nextDouble() < 0.1 * difficultyLevel) {
                Location loc = mob.getLocation();
                for (int i = 0; i < difficultyLevel / 2; i++) { // Scale summons
                    loc.getWorld().spawnEntity(loc, EntityType.ZOMBIE);
                }
            }
        } else if (mob instanceof Skeleton) {
            if (random.nextDouble() < 0.1 * difficultyLevel) {
                // Add slowness to the player
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40 + (difficultyLevel * 20), 1));
            }
        } else if (mob instanceof Spider) {
            if (random.nextDouble() < 0.1 * difficultyLevel) {
                // Add poison to the player
                player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 40 + (difficultyLevel * 20), 1));
            }
        } else if (mob instanceof Creeper) {
            if (random.nextDouble() < 0.1 * difficultyLevel) {
                // Light the player on fire
                player.setFireTicks(100 + (difficultyLevel * 20));
            }
        }
    }
}