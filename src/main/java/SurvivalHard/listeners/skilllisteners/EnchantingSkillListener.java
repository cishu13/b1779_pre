package SurvivalHard.listeners.skilllisteners;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.InventoryType.SlotType;
import org.bukkit.entity.HumanEntity;
import org.bukkit.ChatColor;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.event.player.PlayerExpChangeEvent;

import SurvivalHard.SurvivalHard;
import SurvivalHard.managers.SkillManager;
import SurvivalHard.constants.SkillBonuses;

public class EnchantingSkillListener implements Listener {
    private final SurvivalHard plugin;
    private final SkillManager skillManager;
    private final SkillBonuses skillBonuses;

    public EnchantingSkillListener(SurvivalHard plugin, SkillManager skillManager, SkillBonuses skillBonuses) {
        this.plugin = plugin;
        this.skillManager = skillManager;
        this.skillBonuses = skillBonuses;
    }

    @EventHandler
    public void onEnchantItem(EnchantItemEvent event) {
        Player player = event.getEnchanter();
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }

        int enchantCost = event.getLevelHint();

        int levelRefund = skillBonuses.getEnchantingLevelRefund(skillManager.getSkillLevel(player, SkillManager.ENCHANTING));

        player.giveExpLevels(Math.min(levelRefund, enchantCost));
        player.sendMessage(ChatColor.GREEN + "You have been refunded " + levelRefund + " levels of experience.");
    }

    @EventHandler
    public void onAnvilPrepare(PrepareAnvilEvent event) {
        InventoryView view = event.getView();
    
        // Cast to AnvilView (Paper / modern Spigot)
        if (!(view instanceof AnvilView anvilView)) return;
    
        // Get the current XP level cost
        int cost = anvilView.getRepairCost(); // current required XP
        int materialCount = anvilView.getRepairItemCountCost(); // how many materials
    
        Player player = (Player) view.getPlayer();
    
        double discount = skillBonuses.getAnvilDiscount(skillManager.getSkillLevel(player, SkillManager.ENCHANTING));
        anvilView.setRepairCost((int) (cost * discount));
        anvilView.setRepairItemCountCost(materialCount + 1);
    }

    @EventHandler
    public void onPLayerGainXP(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        int amount = event.getAmount();
        double bonus = skillBonuses.getEnchantingBonus(skillManager.getSkillLevel(player, SkillManager.ENCHANTING));
        event.setAmount((int) (amount * bonus));

    }
}