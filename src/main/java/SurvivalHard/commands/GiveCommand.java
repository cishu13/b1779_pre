package SurvivalHard.commands;

import SurvivalHard.SurvivalHard;
import SurvivalHard.items.consumables.Consumables;
import SurvivalHard.items.tools.GrapplingHook;
import SurvivalHard.items.tools.Backpack;
import SurvivalHard.utils.ChatUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import SurvivalHard.items.weapons.WeaponFactory;
import SurvivalHard.items.weapons.Weapon;

public class GiveCommand implements CommandExecutor, TabCompleter {
    private final SurvivalHard plugin;
    private final Consumables consumables;
    private final GrapplingHook grapplingHook;
    private final Backpack backpack;
    private final ChatUtils chatUtils;
    private final Map<String, ItemStack> itemRegistry;

    public GiveCommand(SurvivalHard plugin, Consumables consumables, GrapplingHook grapplingHook, Backpack backpack,
            ChatUtils chatUtils) {
        this.plugin = plugin;
        this.consumables = consumables;
        this.grapplingHook = grapplingHook;
        this.backpack = backpack;
        this.chatUtils = chatUtils;
        this.itemRegistry = new HashMap<>();
        initializeItemRegistry();
    }

    private void initializeItemRegistry() {
        // Add consumables
        for (String consumableName : consumables.getAllNames()) {
            ItemStack item = consumables.getConsumableItem(consumableName);
            if (item != null) {
                itemRegistry.put(consumableName.toLowerCase(), item);
            }
        }

        // Add tools
        ItemStack grapplingHookItem = grapplingHook.createGrapplingHook();
        if (grapplingHookItem != null) {
            itemRegistry.put("grapplinghook", grapplingHookItem);
        }

        ItemStack backpackItem = backpack.createBackpack();
        if (backpackItem != null) {
            itemRegistry.put("backpack", backpackItem);
        }

        // Add weapons
        Weapon boomerang = WeaponFactory.createBoomerang();
        if (boomerang != null) {
            itemRegistry.put("boomerang", boomerang.getItem());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("survivalhard.admin.give")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command.");
            return true;
        }

        if (args.length != 3) {
            sender.sendMessage(ChatColor.RED + "Usage: /" + label + " <player> <item_name> <amount>");
            sender.sendMessage(ChatColor.GRAY + "Available items: " + String.join(", ", itemRegistry.keySet()));
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found or not online.");
            return true;
        }

        String itemName = args[1].toLowerCase();
        ItemStack itemToGive = itemRegistry.get(itemName);

        if (itemToGive == null) {
            sender.sendMessage(ChatColor.RED + "Unknown item: " + args[1]);
            sender.sendMessage(ChatColor.GRAY + "Available items: " + String.join(", ", itemRegistry.keySet()));
            return true;
        }

        int amount;
        try {
            amount = Integer.parseInt(args[2]);
            if (amount <= 0 || amount > 64) {
                sender.sendMessage(ChatColor.RED + "Amount must be between 1 and 64.");
                return true;
            }
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Invalid amount. Must be a number between 1 and 64.");
            return true;
        }

        // Clone the item and set the amount
        ItemStack finalItem = itemToGive.clone();
        finalItem.setAmount(amount);

        // Give the item to the player
        if (target.getInventory().firstEmpty() == -1) {
            // Inventory is full, drop at player's feet
            target.getWorld().dropItemNaturally(target.getLocation(), finalItem);
            sender.sendMessage(ChatColor.YELLOW + "Gave " + amount + "x " +
                    getItemDisplayName(finalItem) + " to " + target.getName() +
                    " (dropped at feet - inventory full)");
            target.sendMessage(ChatColor.GREEN + "You received " + amount + "x " +
                    getItemDisplayName(finalItem) + " (dropped at your feet)");
        } else {
            // Add to inventory
            target.getInventory().addItem(finalItem);
            sender.sendMessage(ChatColor.GREEN + "Gave " + amount + "x " +
                    getItemDisplayName(finalItem) + " to " + target.getName());
            target.sendMessage(ChatColor.GREEN + "You received " + amount + "x " +
                    getItemDisplayName(finalItem));
        }

        return true;
    }

    private String getItemDisplayName(ItemStack item) {
        if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
            return item.getItemMeta().getDisplayName();
        }
        return item.getType().name().toLowerCase().replace("_", " ");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase().startsWith(args[0].toLowerCase())) {
                    completions.add(player.getName());
                }
            }
        } else if (args.length == 2) {
            String itemName = args[1].toLowerCase();
            for (String name : itemRegistry.keySet()) {
                if (name.startsWith(itemName)) {
                    completions.add(name);
                }
            }
        }

        return completions;
    }
}