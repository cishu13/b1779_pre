package SurvivalHard.utils;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.Sound;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;

public class ChatUtils {
    public void sendUpdateDifficultyMessage(Player player, int level) {
        // Send the update difficulty message to the player's chat
        ChatColor color = getDifficultyColor(level);

        player.sendMessage(ChatColor.GREEN + "Difficulty set to " +
        color + "" + (level >= 6 ? ChatColor.BOLD : "") + getDifficultyName(level) +
        ChatColor.GREEN  + " (Level " + level + ")");

        if (level == 7){
            player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0F, 1.0F);
        } else {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.0F);
        }

    }

    public void sendUpdateSkillMessage(Player player, String skillName) {
        // Display the debug message for the skills
        player.sendMessage(ChatColor.YELLOW + "Debug: Clicked on " + skillName + " skill");
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.0F);
    }

    // Specify different colors for each difficulty
    public ChatColor getDifficultyColor(int level) {
        return switch (level) {
            case 1 -> ChatColor.GREEN;
            case 2 -> ChatColor.DARK_GREEN;
            case 3 -> ChatColor.YELLOW;
            case 4 -> ChatColor.GOLD;
            case 5 -> ChatColor.RED;
            case 6 -> ChatColor.DARK_RED;
            case 7 -> ChatColor.DARK_PURPLE;
            default -> ChatColor.WHITE;
        };
    }

    public String getDifficultyName(int level) {
        return switch (level) {
            case 1 -> "Easy";
            case 2 -> "Medium";
            case 3 -> "Hard";
            case 4 -> "Very Hard";
            case 5 -> "Extreme";
            case 6 -> "Apocalypse";
            case 7 -> "Impossible";
            default -> "Unknown";
        };
    }

    public void sendLevelUpMessage(Player player, String skill, int newLevel, int levelsGained) {
            // Send level up messages
            if (levelsGained > 0) {
                if (levelsGained == 1) {
                    player.sendMessage(ChatColor.GOLD + "✨ " + ChatColor.YELLOW + "Your " +
                            ChatColor.AQUA + skill + ChatColor.YELLOW + " skill increased to " +
                            ChatColor.GREEN + "Level " + newLevel + ChatColor.YELLOW + "!");
                } else {
                    player.sendMessage(ChatColor.GOLD + "✨ " + ChatColor.YELLOW + "Your " +
                            ChatColor.AQUA + skill + ChatColor.YELLOW + " skill increased by " +
                            ChatColor.GREEN + levelsGained + " levels" + ChatColor.YELLOW + " to " +
                            ChatColor.GREEN + "Level " + newLevel + ChatColor.YELLOW + "!");
                }
            }
    }

    public void sendXPGainMessage(Player player, String skill, int amount, String nameOfXPSource) {
            // play sound
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.03f, 1.0f);

            // Send action bar message
            Component message = Component.text("+" + amount + " " + skill + " XP (" + nameOfXPSource + ")")
                    .color(TextColor.color(0x169c9d));
            ((Audience) player).sendActionBar(message);

    }

    public void sendManaInsufficientMessage(Player player, int required, int current) {
        player.sendMessage(ChatColor.RED + "⚡ Insufficient mana! Required: " + required + ", Current: " + current);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
    }

    public void displayPlayerMana(Player player, int currentMana, int maxMana) {

        Audience audience = (Audience) player;

        Component manaBar = Component.text("Mana: ").color(TextColor.color(0x169c9d)).append(Component.text(currentMana + "/" + maxMana).color(TextColor.color(0x169c9d)));

        audience.sendActionBar(manaBar);
    }
}


