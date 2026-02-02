package SurvivalHard.listeners.skilllisteners;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Item;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

import SurvivalHard.SurvivalHard;
import SurvivalHard.managers.SkillManager;
import org.bukkit.ChatColor;
import SurvivalHard.constants.SkillBonuses;

public class FishingSkillListener implements Listener {
    private final SurvivalHard plugin;
    private final SkillManager skillManager;
    private final SkillBonuses skillBonuses;
    public FishingSkillListener(SurvivalHard plugin, SkillManager skillManager, SkillBonuses skillBonuses) {
        this.plugin = plugin;
        this.skillManager = skillManager;
        this.skillBonuses = skillBonuses;
    }

    @EventHandler
    public void onPlayerCatchFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH) {
            Player player = event.getPlayer();
            // The caught entity/item:
            Entity caught = event.getCaught();


            // If you want the caught item (like a fish item):
            if (caught instanceof Item) {
                Item item = (Item) caught;
                ItemStack stack = item.getItemStack();
                double doubleDropsChance = skillBonuses.getFishingLuckBonus(skillManager.getSkillLevel(player, SkillManager.FISHING));
                if (Math.random() < doubleDropsChance) {
                    stack.setAmount((int) (stack.getAmount() * 2));
                    item.setItemStack(stack);
                    player.sendMessage(ChatColor.GREEN + "You caught a double drop!");
                }
            }
        }
    }

}
