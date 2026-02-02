package SurvivalHard.commands;

import SurvivalHard.SurvivalHard;
import SurvivalHard.utils.ChatUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DifficultyCommand implements CommandExecutor, TabCompleter {
    private final SurvivalHard plugin;
    private final ChatUtils chatUtils;

    public DifficultyCommand(SurvivalHard plugin, ChatUtils chatUtils) {
        this.plugin = plugin;
        this.chatUtils = chatUtils;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Check permission
        if (!sender.hasPermission("survivalhard.admin.difficulty")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command.");
            return true;
        }

        // Usage: /difficulty <player> <level>
        if (args.length != 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /difficulty <player> <level>");
            sender.sendMessage(ChatColor.YELLOW + "Difficulty levels: 1 (Easy) - 7 (Impossible)");
            return true;
        }

        String playerName = args[0];
        Player targetPlayer = Bukkit.getPlayerExact(playerName);

        if (targetPlayer == null) {
            sender.sendMessage(ChatColor.RED + "Player '" + playerName + "' not found or not online.");
            return true;
        }

        int difficultyLevel;
        try {
            difficultyLevel = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Invalid difficulty level. Please enter a number between 1 and 7.");
            return true;
        }

        if (difficultyLevel < 1 || difficultyLevel > 7) {
            sender.sendMessage(ChatColor.RED + "Difficulty level must be between 1 and 7.");
            sender.sendMessage(ChatColor.YELLOW
                    + "1 (Easy), 2 (Medium), 3 (Hard), 4 (Very Hard), 5 (Extreme), 6 (Apocalypse), 7 (Impossible)");
            return true;
        }

        // Set the per-player difficulty level
        plugin.getDifficultyManager().setPlayerDifficultyLevel(targetPlayer, difficultyLevel);

        // Send confirmation message to command sender
        if (sender != targetPlayer) {
            sender.sendMessage(ChatColor.GREEN + "Set " + targetPlayer.getName() + "'s difficulty to " +
                    chatUtils.getDifficultyColor(difficultyLevel) + chatUtils.getDifficultyName(difficultyLevel) +
                    ChatColor.GREEN + " (Level " + difficultyLevel + ")");
        }

        // Send update message to target player only
        chatUtils.sendUpdateDifficultyMessage(targetPlayer, difficultyLevel);

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // Tab complete player names
            String partial = args[0].toLowerCase();
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase().startsWith(partial)) {
                    completions.add(player.getName());
                }
            }
        } else if (args.length == 2) {
            // Tab complete difficulty levels
            String partial = args[1];
            List<String> levels = Arrays.asList("1", "2", "3", "4", "5", "6", "7");
            for (String level : levels) {
                if (level.startsWith(partial)) {
                    completions.add(level);
                }
            }
        }

        return completions;
    }
}
