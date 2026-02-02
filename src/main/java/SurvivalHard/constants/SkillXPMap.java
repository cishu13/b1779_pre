package SurvivalHard.constants;

import java.util.Map;
import java.util.HashMap;

import org.bukkit.Material;

import org.bukkit.entity.EntityType;


public class SkillXPMap {
    private final Map<Material, Integer> miningXpMap = new HashMap<>();
    private final Map<EntityType, Integer> combatXpMap = new HashMap<>();
    private final Map<Material, Integer> fishingXpMap = new HashMap<>();
    private final Map<Material, Integer> treeFarmingXpMap = new HashMap<>();
    private final Map<Material, Integer> farmingXpMap = new HashMap<>();

    public SkillXPMap() {
        initializeMiningXpValues();
        initializeCombatXpValues();
        initializeTreeFarmingXpValues();
        initializeFarmingXpValues();
        initializeFishingXpValues();
    }


    public int getMiningXp(Material material) {
        return miningXpMap.getOrDefault(material, 0);
    }

    public int getCombatXp(EntityType entityType) {
        return combatXpMap.getOrDefault(entityType, 0);
    }

    public int getTreeFarmingXp(Material material) {
        return treeFarmingXpMap.getOrDefault(material, 0);
    }

    public int getFarmingXp(Material material) {
        return farmingXpMap.getOrDefault(material, 0);
    }

    public int getFishingXp(Material material) {
        return fishingXpMap.getOrDefault(material, 0);
    }

    private void initializeMiningXpValues() {
        // Common blocks
        miningXpMap.put(Material.STONE, 1);
        miningXpMap.put(Material.COBBLESTONE, 1);
        miningXpMap.put(Material.DIRT, 1);
        miningXpMap.put(Material.GRAVEL, 1);
        miningXpMap.put(Material.SAND, 1);
        miningXpMap.put(Material.RED_SAND, 1);
        miningXpMap.put(Material.GRASS_BLOCK, 1);
        miningXpMap.put(Material.DIRT, 1);
        miningXpMap.put(Material.PODZOL, 1);
        miningXpMap.put(Material.COARSE_DIRT, 1);
        miningXpMap.put(Material.ROOTED_DIRT, 1);
        miningXpMap.put(Material.MYCELIUM, 1);
        miningXpMap.put(Material.CRIMSON_NYLIUM, 1);
        miningXpMap.put(Material.POLISHED_BASALT, 1);

        // Ores - increasing value based on rarity
        miningXpMap.put(Material.COAL_ORE, 4);
        miningXpMap.put(Material.IRON_ORE, 6);
        miningXpMap.put(Material.COPPER_ORE, 6);
        miningXpMap.put(Material.GOLD_ORE, 16);
        miningXpMap.put(Material.REDSTONE_ORE, 16);
        miningXpMap.put(Material.LAPIS_ORE, 32);
        miningXpMap.put(Material.DIAMOND_ORE, 128);
        miningXpMap.put(Material.EMERALD_ORE, 128);
        miningXpMap.put(Material.ANCIENT_DEBRIS, 256);

        // Deep slate variants (slightly more XP)
        miningXpMap.put(Material.DEEPSLATE_COAL_ORE, 8);
        miningXpMap.put(Material.DEEPSLATE_IRON_ORE, 8);
        miningXpMap.put(Material.DEEPSLATE_COPPER_ORE, 8);
        miningXpMap.put(Material.DEEPSLATE_GOLD_ORE, 16);
        miningXpMap.put(Material.DEEPSLATE_REDSTONE_ORE, 16);
        miningXpMap.put(Material.DEEPSLATE_LAPIS_ORE, 32);
        miningXpMap.put(Material.DEEPSLATE_DIAMOND_ORE, 128);
        miningXpMap.put(Material.DEEPSLATE_EMERALD_ORE, 128);
    }

    private void initializeCombatXpValues() {
        combatXpMap.put(EntityType.SILVERFISH, 1);
        combatXpMap.put(EntityType.SKELETON, 1);
        combatXpMap.put(EntityType.SPIDER, 1);
        combatXpMap.put(EntityType.DROWNED, 1);
        combatXpMap.put(EntityType.ZOMBIE, 1);
        combatXpMap.put(EntityType.HUSK, 2);
        combatXpMap.put(EntityType.CREEPER, 2);

        combatXpMap.put(EntityType.PILLAGER, 3);
        combatXpMap.put(EntityType.BOGGED, 3);
        combatXpMap.put(EntityType.STRAY, 3);
        combatXpMap.put(EntityType.ZOMBIFIED_PIGLIN, 3);
        combatXpMap.put(EntityType.PIGLIN, 3);
        combatXpMap.put(EntityType.ZOMBIE_VILLAGER, 3);
        combatXpMap.put(EntityType.MAGMA_CUBE, 3);
        combatXpMap.put(EntityType.SLIME, 3);

        combatXpMap.put(EntityType.HOGLIN, 4);

        combatXpMap.put(EntityType.WITCH, 5);
        combatXpMap.put(EntityType.BREEZE, 5);

        combatXpMap.put(EntityType.BLAZE, 8);
        combatXpMap.put(EntityType.GHAST, 8);
        combatXpMap.put(EntityType.ZOGLIN, 8);
        combatXpMap.put(EntityType.ENDERMITE, 8);

        combatXpMap.put(EntityType.WITHER_SKELETON, 10);
        combatXpMap.put(EntityType.GUARDIAN, 10);
        combatXpMap.put(EntityType.ENDERMAN, 10);
        combatXpMap.put(EntityType.CREAKING, 10);


        combatXpMap.put(EntityType.PHANTOM, 16);
        combatXpMap.put(EntityType.SHULKER, 16);
        combatXpMap.put(EntityType.VINDICATOR, 16);


        combatXpMap.put(EntityType.PIGLIN_BRUTE, 32);
        combatXpMap.put(EntityType.VEX, 32);

        combatXpMap.put(EntityType.ILLUSIONER, 48);
        combatXpMap.put(EntityType.EVOKER, 48);

        combatXpMap.put(EntityType.RAVAGER, 64);

        combatXpMap.put(EntityType.ELDER_GUARDIAN, 128);
        combatXpMap.put(EntityType.PLAYER, 128);

        combatXpMap.put(EntityType.WITHER, 256);

        combatXpMap.put(EntityType.WARDEN, 512);

        combatXpMap.put(EntityType.ENDER_DRAGON, 1024);
    }

    private void initializeTreeFarmingXpValues() {
        treeFarmingXpMap.put(Material.ACACIA_LEAVES, 1);
        treeFarmingXpMap.put(Material.BIRCH_LEAVES, 1);
        treeFarmingXpMap.put(Material.DARK_OAK_LEAVES, 1);
        treeFarmingXpMap.put(Material.JUNGLE_LEAVES, 1);
        treeFarmingXpMap.put(Material.OAK_LEAVES, 1);
        treeFarmingXpMap.put(Material.SPRUCE_LEAVES, 1);
        treeFarmingXpMap.put(Material.AZALEA_LEAVES, 1);
        treeFarmingXpMap.put(Material.FLOWERING_AZALEA_LEAVES, 1);
        treeFarmingXpMap.put(Material.MANGROVE_LEAVES, 1);
        treeFarmingXpMap.put(Material.MANGROVE_ROOTS, 1);
        treeFarmingXpMap.put(Material.MANGROVE_PROPAGULE, 1);


        treeFarmingXpMap.put(Material.ACACIA_LOG, 4);
        treeFarmingXpMap.put(Material.BIRCH_LOG, 4);
        treeFarmingXpMap.put(Material.DARK_OAK_LOG, 4);
        treeFarmingXpMap.put(Material.JUNGLE_LOG, 4);
        treeFarmingXpMap.put(Material.OAK_LOG, 4);
        treeFarmingXpMap.put(Material.SPRUCE_LOG, 4);
        treeFarmingXpMap.put(Material.MANGROVE_LOG, 4);
        treeFarmingXpMap.put(Material.CHERRY_LOG, 4);
        treeFarmingXpMap.put(Material.PALE_OAK_LOG, 4);
        treeFarmingXpMap.put(Material.CRIMSON_STEM, 4);
        treeFarmingXpMap.put(Material.WARPED_STEM, 4);
    }

    private void initializeFarmingXpValues() {
        farmingXpMap.put(Material.WHEAT, 1);
        farmingXpMap.put(Material.POTATOES, 1);
        farmingXpMap.put(Material.CARROTS, 1);
        farmingXpMap.put(Material.BEETROOTS, 1);
        farmingXpMap.put(Material.NETHER_WART, 1);
        farmingXpMap.put(Material.CACTUS, 1);
        farmingXpMap.put(Material.SUGAR_CANE, 1);
        farmingXpMap.put(Material.BAMBOO, 1);
        farmingXpMap.put(Material.BAMBOO_SAPLING, 1);
        farmingXpMap.put(Material.KELP, 1);
        farmingXpMap.put(Material.KELP_PLANT, 1);
        farmingXpMap.put(Material.PUMPKIN, 1);
        farmingXpMap.put(Material.MELON, 1);
        farmingXpMap.put(Material.SWEET_BERRY_BUSH, 1);
        farmingXpMap.put(Material.VINE, 1);

        farmingXpMap.put(Material.MANGROVE_PROPAGULE, 1);
        farmingXpMap.put(Material.MANGROVE_ROOTS, 1);
        farmingXpMap.put(Material.MANGROVE_ROOTS, 1);
    }

    private void initializeFishingXpValues() {
        fishingXpMap.put(Material.COD, 4);
        fishingXpMap.put(Material.SALMON, 16);
        fishingXpMap.put(Material.TROPICAL_FISH, 64);
        fishingXpMap.put(Material.PUFFERFISH, 16);

        fishingXpMap.put(Material.BOW, 128);
        fishingXpMap.put(Material.FISHING_ROD, 128);
        fishingXpMap.put(Material.NAME_TAG, 128);
        fishingXpMap.put(Material.NAUTILUS_SHELL, 128);
        fishingXpMap.put(Material.SADDLE, 128);
        fishingXpMap.put(Material.ENCHANTED_BOOK, 128);
        // lily pad, bowl, leather, leather boots, rotten flesh, stic, string , water bottle, bone, inc sac, tripwire hook,bamboo, 

        fishingXpMap.put(Material.LILY_PAD, 32);
        fishingXpMap.put(Material.BOWL, 32);
        fishingXpMap.put(Material.LEATHER, 32);
        fishingXpMap.put(Material.LEATHER_BOOTS, 32);
        fishingXpMap.put(Material.ROTTEN_FLESH, 32);
        fishingXpMap.put(Material.STRING, 32);
        fishingXpMap.put(Material.POTION, 32);

        fishingXpMap.put(Material.BONE, 32);
        fishingXpMap.put(Material.INK_SAC, 32);
        fishingXpMap.put(Material.TRIPWIRE_HOOK, 32);
        fishingXpMap.put(Material.BAMBOO, 32);
    }

}
