package SurvivalHard.listeners.skilllisteners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import org.bukkit.potion.PotionEffect;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.Sound;
import java.util.ArrayList;
import SurvivalHard.SurvivalHard;
import SurvivalHard.managers.SkillManager;
import SurvivalHard.constants.SkillBonuses;
import java.util.List;

public class BrewingSkillListener implements Listener {
    private final SurvivalHard plugin;
    private final SkillManager skillManager;
    private final SkillBonuses skillBonuses;

    public BrewingSkillListener(SurvivalHard plugin, SkillManager skillManager, SkillBonuses skillBonuses) {
        this.plugin = plugin;
        this.skillManager = skillManager;
        this.skillBonuses = skillBonuses;
    }

    @EventHandler
    public void onPotionConsume(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();

        if (item.getType() == Material.POTION) {
            event.setCancelled(true); // Cancel default consumption

            Player player = event.getPlayer();
            PotionMeta meta = (PotionMeta) item.getItemMeta();

            List<PotionEffect> oldEffects = meta.getCustomEffects();
            List<PotionEffect> newEffects = new ArrayList<>();

            // Add base potion effects with bonuses
            if (meta.getBasePotionType() != null) {
                for (PotionEffect baseEff : meta.getBasePotionType().getPotionEffects()) {
                    int newDuration = (int) (baseEff.getDuration() * skillBonuses.getBrewingDurationBonus(skillManager.getSkillLevel(player, SkillManager.BREWING)));
                    int newAmp = baseEff.getAmplifier() + skillBonuses.getBrewingPotencyBonus(skillManager.getSkillLevel(player, SkillManager.BREWING));

                    PotionEffect newEff = new PotionEffect(
                            baseEff.getType(),
                            newDuration,
                            newAmp,
                            baseEff.isAmbient(),
                            baseEff.hasParticles(),
                            baseEff.hasIcon());
                    newEffects.add(newEff);
                }
            }

            // Add custom effects with bonuses
            for (PotionEffect eff : oldEffects) {
                int newDuration = (int) (eff.getDuration() * skillBonuses.getBrewingDurationBonus(skillManager.getSkillLevel(player, SkillManager.BREWING)));
                int newAmp = eff.getAmplifier() + skillBonuses.getBrewingPotencyBonus(skillManager.getSkillLevel(player, SkillManager.BREWING));

                PotionEffect newEff = new PotionEffect(
                        eff.getType(),
                        newDuration,
                        newAmp,
                        eff.isAmbient(),
                        eff.hasParticles(),
                        eff.hasIcon());

                newEffects.add(newEff);
            }

            player.addPotionEffects(newEffects); // Add all at once here

            player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_DRINK, 1.0f, 1.0f);

            // Handle item consumption manually
            if (item.getAmount() > 1) {
                item.setAmount(item.getAmount() - 1);
            } else {
                player.getInventory().setItemInMainHand(new ItemStack(Material.GLASS_BOTTLE));
            }
        }
    }
}
