// src/main/java/SurvivalHard/commands/SkillAdminCommand.java
package SurvivalHard.commands;

import SurvivalHard.SurvivalHard;
import SurvivalHard.managers.SkillManager;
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
import java.util.stream.Collectors;

public class SkillAdminCommand implements CommandExecutor, TabCompleter {
    private final SurvivalHard plugin;
    private final SkillManager skillManager;
    private final ChatUtils chatUtils;

    public SkillAdminCommand(SurvivalHard plugin, SkillManager skillManager, ChatUtils chatUtils) {
        this.plugin = plugin;
        this.skillManager = skillManager;
        this.chatUtils = chatUtils;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("survivalhard.admin.setskill")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command.");
            return true;
        }

        if (args.length < 4) {
            sender.sendMessage(ChatColor.RED + "Usage: /" + label + " <player> <skill> <xp|level> <amount>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found or not online.");
            return true;
        }

        String skill = args[1];
        // Validate skill (using constants from SkillManager)
        List<String> validSkills = Arrays.asList(SkillManager.MINING, SkillManager.COMBAT, SkillManager.FARMING,
                SkillManager.TREE_FARMING, SkillManager.ENCHANTING, SkillManager.FISHING, SkillManager.BREWING);
        if (!validSkills.contains(skill)) {
            sender.sendMessage(ChatColor.RED + "Invalid skill. Valid skills: " + String.join(", ", validSkills));
            return true;
        }

        String type = args[2].toLowerCase();
        if (!type.equals("xp") && !type.equals("level")) {
            sender.sendMessage(ChatColor.RED + "Invalid type. Must be either 'xp' or 'level'.");
            return true;
        }

        try {
            if (type.equals("level")) {
                int level = Integer.parseInt(args[3]);
                skillManager.setSkillLevel(target, skill, level);
                sender.sendMessage(
                        ChatColor.GREEN + "Set " + target.getName() + "'s " + skill + " level to " + level + ".");
            } else { // type.equals("xp")
                long xp = Long.parseLong(args[3]);
                skillManager.setSkillXP(target, skill, xp);
                sender.sendMessage(
                        ChatColor.GREEN + "Set " + xp + " XP for " + target.getName() + "'s " + skill + " skill.");
            }
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Invalid number for amount.");
        } catch (IllegalArgumentException e) {
            sender.sendMessage(ChatColor.RED + e.getMessage());
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            // Suggest online player names
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase().startsWith(args[0].toLowerCase())) {
                    completions.add(player.getName());
                }
            }
        } else if (args.length == 2) {
            // Suggest valid skills from SkillManager
            List<String> validSkills = Arrays.asList(SkillManager.MINING, SkillManager.COMBAT, SkillManager.FARMING,
                    SkillManager.TREE_FARMING, SkillManager.ENCHANTING, SkillManager.FISHING, SkillManager.BREWING);
            String skill = args[1];
            for (String validSkill : validSkills) {
                if (validSkill.toLowerCase().startsWith(skill.toLowerCase())) {
                    completions.add(validSkill);
                }
            }
        } else if (args.length == 3) {
            // Suggest xp or level
            String type = args[2].toLowerCase();
            if ("xp".startsWith(type)) {
                completions.add("xp");
            }
            if ("level".startsWith(type)) {
                completions.add("level");
            }
        }
        return completions;
    }
}