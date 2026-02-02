package SurvivalHard.listeners.skilllisteners;

import SurvivalHard.SurvivalHard;
import SurvivalHard.managers.SkillManager;
import SurvivalHard.constants.SkillXPMap;
import SurvivalHard.constants.SkillBonuses;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;

import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.Sound;
import org.bukkit.Bukkit;

import org.bukkit.inventory.ItemStack;

import java.util.*; // Added for Queue, Set, etc.
import java.time.*;

public class SkillXPListener implements Listener {
    private final SurvivalHard plugin;
    private final SkillManager skillManager;
    private final SkillXPMap skillXPMap;
    private final SkillBonuses skillBonuses;

    private static final Set<Material> VEIN_ORES = Set.of(
            Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE, Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE, Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
            Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE, Material.NETHER_QUARTZ_ORE,
            Material.NETHER_GOLD_ORE);

    private static final Set<Material> VEIN_LOGS = Set.of(
            Material.OAK_LOG, Material.SPRUCE_LOG, Material.BIRCH_LOG, Material.JUNGLE_LOG, Material.ACACIA_LOG,
            Material.DARK_OAK_LOG, Material.CRIMSON_STEM, Material.WARPED_STEM, Material.PALE_OAK_LOG,
            Material.CHERRY_LOG,
            Material.BAMBOO, Material.MANGROVE_LOG);

    public SkillXPListener(SurvivalHard plugin, SkillManager skillManager, SkillXPMap skillXPMap, SkillBonuses skillBonuses) {
        this.plugin = plugin;
        this.skillManager = skillManager;
        this.skillBonuses = skillBonuses;
        this.skillXPMap = skillXPMap;
    }

    private String getMaterialDisplayName(Material material) {
        return material.toString().replace('_', ' ').toLowerCase();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        // Don't award XP in creative or spectator mode
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }

        String skill = null;
        int xp = 0;
        Material blockType = block.getType();

        if (skillXPMap.getMiningXp(blockType) > 0 && VEIN_ORES.contains(blockType)) {
            skill = SkillManager.MINING;
            xp = skillXPMap.getMiningXp(blockType);
        } else if (skillXPMap.getTreeFarmingXp(blockType) > 0 && VEIN_LOGS.contains(blockType)) {
            skill = SkillManager.TREE_FARMING;
            xp = skillXPMap.getTreeFarmingXp(blockType);
        } else if (skillXPMap.getFarmingXp(blockType) > 0) {
            skill = SkillManager.FARMING;
            xp = skillXPMap.getFarmingXp(blockType);
        } else {
            return;
        }

        // Check for vein mining eligibility
        boolean isVeinMining = skillBonuses.canVeinMine(skill, skillManager.getSkillLevel(player, skill));
        ItemStack tool = player.getInventory().getItemInMainHand();

        if (isVeinMining && tool.getType() != Material.AIR && block.getDrops(tool).size() > 0) { // Ensure valid tool
            handleVeinMining(player, block, skill, xp, tool, blockType, event);
        } else {
            // Default behavior for non-vein mining
            skillManager.increaseDrops(player, blockType, skill, event);
            skillManager.addSkillXP(player, skill, xp, getMaterialDisplayName(blockType));
        }

    }

    private void handleVeinMining(Player player, Block block, String skill, int xp, ItemStack tool, Material blockType,
            BlockBreakEvent event) {
        // Perform vein mining using BFS for connected blocks
        Set<Block> visited = new HashSet<>();
        Queue<Block> queue = new LinkedList<>();
        queue.add(block);
        visited.add(block);
        List<Block> veinBlocks = new ArrayList<>();
        veinBlocks.add(block); // Include initial block

        int maxVeinSize = 64; // Prevent overly large veins for performance
        while (!queue.isEmpty() && veinBlocks.size() < maxVeinSize) {
            Block current = queue.poll();
            // Check adjacent blocks (6 directions: up, down, north, south, east, west)
            for (Block adjacent : getAdjacentBlocks(current)) {
                if (!visited.contains(adjacent) && adjacent.getType() == blockType
                        && adjacent.getDrops(tool).size() > 0) {
                    visited.add(adjacent);
                    queue.add(adjacent);
                    veinBlocks.add(adjacent);
                }
            }
        }

        // Process the vein: Break blocks, apply drops, and handle durability
        final int unbreakingLevel = tool.getEnchantmentLevel(Enchantment.UNBREAKING);

        Sound breakSound = VEIN_LOGS.contains(blockType) ? Sound.BLOCK_WOOD_BREAK : Sound.BLOCK_STONE_BREAK;

        for (int i = 0; i < veinBlocks.size(); i++) {
            // set the finals for the thread
            final Block veinBlock = veinBlocks.get(i);
            final String newSkill = skill;
            final int newXp = xp;
            final Player newPlayer = player;

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (veinBlock.getType() != blockType) {
                    return;
                }

                // Get the current tool from player's hand (not the cached one)
                ItemStack currentTool = newPlayer.getInventory().getItemInMainHand();
                if (currentTool.getType() == Material.AIR || currentTool.getType() != tool.getType()) {
                    return; // Tool was removed or changed, stop vein mining
                }

                ItemMeta currentToolMeta = currentTool.getItemMeta();
                if (!(currentToolMeta instanceof Damageable)) {
                    return;
                }

                Damageable currentDmg = (Damageable) currentToolMeta;

                newPlayer.playSound(veinBlock.getLocation(), breakSound, 1.0F, 1.0F);

                BlockBreakEvent newEvent = new BlockBreakEvent(veinBlock, newPlayer);
                skillManager.increaseDrops(newPlayer, veinBlock.getType(), newSkill, newEvent);
                skillManager.addSkillXP(newPlayer, newSkill, newXp, getMaterialDisplayName(veinBlock.getType()));

                // Manually break the block and force a block update
                veinBlock.setType(Material.AIR);
                veinBlock.getState().update(true);

                // Handle tool durability with current tool
                double chance = 1.0 / (unbreakingLevel + 1);
                if (Math.random() < chance) {
                    int newDamage = currentDmg.getDamage() + 1;
                    int maxDurability = currentTool.getType().getMaxDurability();

                    if (newDamage >= maxDurability) {
                        // Tool breaks
                        newPlayer.getInventory().setItemInMainHand(null);
                        newPlayer.playSound(newPlayer.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0F, 1.0F);
                    } else {
                        // Update tool damage
                        currentDmg.setDamage(newDamage);
                        currentTool.setItemMeta(currentDmg);
                        newPlayer.getInventory().setItemInMainHand(currentTool);
                    }
                }
            }, 1L * i); // add a small delay for effect
        }

        event.setCancelled(true); // Cancel original event since we handled the break

    }

    private List<Block> getAdjacentBlocks(Block block) {
        List<Block> adjacent = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0)
                        continue;
                    adjacent.add(block.getRelative(x, y, z));
                }
            }
        }
        return adjacent;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getKiller() instanceof Player) {
            Player player = (Player) event.getEntity().getKiller();
            if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
                return;
            }

            EntityType entityType = event.getEntityType();
            int xp = skillXPMap.getCombatXp(entityType);
            if (xp > 0) {
                skillManager.addSkillXP(player, SkillManager.COMBAT, xp,
                        entityType.name().replace('_', ' ').toLowerCase());
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH && event.getCaught() instanceof Item) {
            Player player = event.getPlayer();
            if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
                return;
            }

            Item caughtItem = (Item) event.getCaught();
            Material material = caughtItem.getItemStack().getType();
            int xp = skillXPMap.getFishingXp(material);
            if (xp > 0) {
                skillManager.addSkillXP(player, SkillManager.FISHING, xp, getMaterialDisplayName(material));
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEnchantItem(EnchantItemEvent event) {
        Player player = event.getEnchanter();
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }

        // Award XP equal to the enchantment cost
        int xp = event.getExpLevelCost() * 10; // Multiply by 10 to make it more substantial
        skillManager.addSkillXP(player, SkillManager.ENCHANTING, xp,
                "enchanting " + getMaterialDisplayName(event.getItem().getType()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBrew(BrewEvent event) {
        if (event.getBlock().getWorld().getPlayers().stream()
                .anyMatch(player -> player.getLocation().distance(event.getBlock().getLocation()) < 10)) {
            // Find the nearest player within 10 blocks
            Player player = event.getBlock().getWorld().getPlayers().stream()
                    .filter(p -> p.getLocation().distance(event.getBlock().getLocation()) < 10)
                    .min((p1, p2) -> Double.compare(
                            p1.getLocation().distance(event.getBlock().getLocation()),
                            p2.getLocation().distance(event.getBlock().getLocation())))
                    .orElse(null);

            if (player != null && player.getGameMode() != GameMode.CREATIVE
                    && player.getGameMode() != GameMode.SPECTATOR) {
                int xp = 0;
                String source = "brewing ";
                for (ItemStack result : event.getResults()) {
                    if (result != null && result.getItemMeta() instanceof PotionMeta) {
                        PotionMeta meta = (PotionMeta) result.getItemMeta();
                        PotionType type = meta.getBasePotionType();
                        if (type != null) {
                            // Award more XP for more complex potions
                            xp += type.isExtendable() ? 50 : 25;
                            source += type.name().toLowerCase() + " ";
                        } else {
                            xp += 25;
                        }
                    }
                }
                if (xp > 0) {
                    skillManager.addSkillXP(player, SkillManager.BREWING, xp, source.trim());
                }
            }
        }
    }
}