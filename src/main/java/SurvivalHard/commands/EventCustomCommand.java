package SurvivalHard.commands;

import SurvivalHard.SurvivalHard;
import SurvivalHard.managers.EventManager;
import SurvivalHard.utils.ChatUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.List;

public class EventCustomCommand implements CommandExecutor, TabCompleter {
    private final SurvivalHard plugin;
    private final ChatUtils chatUtils;
    private final EventManager eventManager;

    public EventCustomCommand(SurvivalHard plugin, ChatUtils chatUtils) {
        this.plugin = plugin;
        this.chatUtils = chatUtils;
        this.eventManager = new EventManager(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("survivalhard.admin.event")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command.");
            return true;
        }

        if (args.length != 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /" + label + " <player> <event_name>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found or not online.");
            return true;
        }

        String eventName = args[1];
        
        // Trigger the event
        boolean success = eventManager.triggerEvent(eventName, target);
        
        if (success) {
            sender.sendMessage(ChatColor.GREEN + "Successfully triggered event '" + eventName + "' for player " + target.getName());
        } else {
            sender.sendMessage(ChatColor.RED + "Unknown event: " + eventName);
            sender.sendMessage(ChatColor.YELLOW + "Available events: MeteorShower");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // Tab complete for player names
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase().startsWith(args[0].toLowerCase())) {
                    completions.add(player.getName());
                }
            }
        } else if (args.length == 2) {
            // Tab complete for event names
            String eventName = args[1].toLowerCase();
            String[] availableEvents = {
                    "MeteorShower"
            };

            for (String event : availableEvents) {
                if (event.toLowerCase().startsWith(eventName)) {
                    completions.add(event);
                }
            }
        }

        return completions;
    }
    
    public EventManager getEventManager() {
        return eventManager;
    }
}