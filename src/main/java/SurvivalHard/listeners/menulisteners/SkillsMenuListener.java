package SurvivalHard.listeners.menulisteners;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Bukkit;
import org.bukkit.Material;

import SurvivalHard.utils.InventoryUtils;

public class SkillsMenuListener implements Listener {
    private final InventoryUtils inventoryUtils;

    public SkillsMenuListener(InventoryUtils inventoryUtils) {
        this.inventoryUtils = inventoryUtils;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();
        if (!title.equals(ChatColor.DARK_RED + "Skills & Difficulty")) {
            return;
        }

        event.setCancelled(true); // Prevent taking items

        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getItemMeta() == null) {
            return;
        }

        int slot = event.getRawSlot();

        // Handle skill items (second row)
        if (slot >= 10 && slot <= 16 && clickedItem != null && clickedItem.getItemMeta() != null) {
            String skillName = ChatColor.stripColor(clickedItem.getItemMeta().getDisplayName().replace(" Skill", ""));
            // Open detailed skill GUI instead of sending a message
            inventoryUtils.skillDetailDisplay(player, skillName);
        }
    }

    @EventHandler
    public void onSkillDetailsClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();
        if (!title.contains("Skill Details")) {
            return;
        }

        event.setCancelled(true); // Prevent taking items

        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getItemMeta() == null) {
            return;
        }

        // Handle back button
        if (event.getRawSlot() == 26 && clickedItem.getType() == Material.ARROW) {
            // Close current inventory and open main skills menu
            player.closeInventory();
            // Use the command to reopen the main skills menu
            Bukkit.dispatchCommand(player, "hardmode");
        }
    }

}