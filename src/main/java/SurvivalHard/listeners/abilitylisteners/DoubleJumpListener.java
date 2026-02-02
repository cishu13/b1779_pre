package SurvivalHard.listeners.abilitylisteners;


import SurvivalHard.managers.ManaManager;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.GameMode;
import org.bukkit.Particle;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.util.Vector;


public class DoubleJumpListener implements Listener {
    private final ManaManager manaManager;
    private final int DOUBLE_JUMP_MANA_COST = 5;

    public DoubleJumpListener(ManaManager manaManager) {
        this.manaManager = manaManager;
    }


    @EventHandler
    public void onDoubleJump(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();

        if (!canDoubleJump(player)) {
            return;
        }

        if (player == null || !player.isOnline() || player.isDead()) {
            return;
        }

        // Get the player's velocity and direction
        Vector velocity = player.getVelocity();
        Vector lookDirection = player.getLocation().getDirection();

        // Set the player's velocity to the direction they are looking (always jump upward)
        velocity.setY(Math.max(0.8, velocity.getY()));
        velocity.setX(lookDirection.getX() * 0.8);
        velocity.setZ(lookDirection.getZ() * 0.8);

        player.setVelocity(velocity);
 

        // Visual and audio effects
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 10, 0.3, 0.1, 0.3, 0.1);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 0.5f, 1.5f);

        // Send feedback message
        player.sendMessage(ChatColor.AQUA + "✈ Double Jump! (-" + DOUBLE_JUMP_MANA_COST + " mana)");
    }

    private boolean canDoubleJump(Player player) {
        // Only allow for survival/adventure players
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return false;
        }

        // Only activate on toggle sneak on
        if (player.isSneaking()) {
            return false;
        }

        // Only activate if player is in the air
        Location location = player.getLocation();
        if (location.clone().subtract(0, 0.1, 0).getBlock().getType() != Material.AIR) {
            return false;
        }

        // Only activate if player has enough mana
        if (!manaManager.consumeMana(player, DOUBLE_JUMP_MANA_COST)) {
            manaManager.sendInsufficientManaMessage(player, DOUBLE_JUMP_MANA_COST);
            return false;
        }

        return true;
    }
}