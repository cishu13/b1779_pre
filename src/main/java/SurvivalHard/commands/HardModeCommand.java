// src/main/java/SurvivalHard/commands/HardModeCommand.java
package SurvivalHard.commands;

import SurvivalHard.SurvivalHard;
import SurvivalHard.utils.InventoryUtils;
import SurvivalHard.utils.ChatUtils;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HardModeCommand implements CommandExecutor, TabCompleter {
    private final SurvivalHard plugin;
    private final InventoryUtils inventoryUtils;

    public HardModeCommand(SurvivalHard plugin, InventoryUtils inventoryUtils) {
        this.plugin = plugin;
        this.inventoryUtils = inventoryUtils;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("survivalhard.hardmode")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command.");
            return true;
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players.");
            return true;
        }

        Player player = (Player) sender;
        inventoryUtils.openSkillsUI(player);
        return true;
    }


    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        // No tab completions needed anymore since we're using a GUI
        return new ArrayList<>();
    }
}