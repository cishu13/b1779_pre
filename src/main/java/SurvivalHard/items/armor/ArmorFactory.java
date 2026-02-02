package SurvivalHard.items.armor;

import org.bukkit.Material;

/**
 * Factory class for creating armor pieces using composition.
 * Provides convenient methods to create different types of armor.
 */
public class ArmorFactory {

    public static Armor createLeatherArmor(String piece) {
        ArmorStats stats = new ArmorStats.Builder()
                .materialName("Leather")
                .material(getLeatherMaterial(piece))
                .armorValue(getLeatherArmorValue(piece))
                .toughness(0)
                .piece(piece)
                .build();

        return new Armor(stats);
    }

    public static Armor createIronArmor(String piece) {
        ArmorStats stats = new ArmorStats.Builder()
                .materialName("Iron")
                .material(getIronMaterial(piece))
                .armorValue(getIronArmorValue(piece))
                .toughness(0)
                .piece(piece)
                .build();

        return new Armor(stats);
    }

    public static Armor createGoldArmor(String piece) {
        ArmorStats stats = new ArmorStats.Builder()
                .materialName("Gold")
                .material(getGoldMaterial(piece))
                .armorValue(getGoldArmorValue(piece))
                .toughness(0)
                .piece(piece)
                .build();

        return new Armor(stats);
    }

    public static Armor createChainmailArmor(String piece) {
        ArmorStats stats = new ArmorStats.Builder()
                .materialName("Chainmail")
                .material(getChainmailMaterial(piece))
                .armorValue(getChainmailArmorValue(piece))
                .toughness(0)
                .piece(piece)
                .build();

        return new Armor(stats);
    }

    public static Armor createDiamondArmor(String piece) {
        ArmorStats stats = new ArmorStats.Builder()
                .materialName("Diamond")
                .material(getDiamondMaterial(piece))
                .armorValue(getDiamondArmorValue(piece))
                .toughness(2)
                .piece(piece)
                .build();

        return new Armor(stats);
    }

    public static Armor createNetheriteArmor(String piece) {
        ArmorStats stats = new ArmorStats.Builder()
                .materialName("Netherite")
                .material(getNetheriteMaterial(piece))
                .armorValue(getNetheriteArmorValue(piece))
                .toughness(3)
                .piece(piece)
                .build();

        return new Armor(stats);
    }

    // Helper methods for leather armor
    private static Material getLeatherMaterial(String piece) {
        return switch (piece.toLowerCase()) {
            case "helmet" -> Material.LEATHER_HELMET;
            case "chestplate" -> Material.LEATHER_CHESTPLATE;
            case "leggings" -> Material.LEATHER_LEGGINGS;
            case "boots" -> Material.LEATHER_BOOTS;
            default -> Material.LEATHER_HELMET;
        };
    }

    private static int getLeatherArmorValue(String piece) {
        return switch (piece.toLowerCase()) {
            case "helmet", "boots" -> 1;
            case "chestplate" -> 3;
            case "leggings" -> 2;
            default -> 1;
        };
    }

    // Helper methods for iron armor
    private static Material getIronMaterial(String piece) {
        return switch (piece.toLowerCase()) {
            case "helmet" -> Material.IRON_HELMET;
            case "chestplate" -> Material.IRON_CHESTPLATE;
            case "leggings" -> Material.IRON_LEGGINGS;
            case "boots" -> Material.IRON_BOOTS;
            default -> Material.IRON_HELMET;
        };
    }

    private static int getIronArmorValue(String piece) {
        return switch (piece.toLowerCase()) {
            case "helmet", "boots" -> 2;
            case "chestplate" -> 6;
            case "leggings" -> 5;
            default -> 2;
        };
    }

    // Helper methods for gold armor
    private static Material getGoldMaterial(String piece) {
        return switch (piece.toLowerCase()) {
            case "helmet" -> Material.GOLDEN_HELMET;
            case "chestplate" -> Material.GOLDEN_CHESTPLATE;
            case "leggings" -> Material.GOLDEN_LEGGINGS;
            case "boots" -> Material.GOLDEN_BOOTS;
            default -> Material.GOLDEN_HELMET;
        };
    }

    private static int getGoldArmorValue(String piece) {
        return switch (piece.toLowerCase()) {
            case "helmet", "boots" -> 2;
            case "chestplate" -> 5;
            case "leggings" -> 3;
            default -> 2;
        };
    }

    // Helper methods for chainmail armor
    private static Material getChainmailMaterial(String piece) {
        return switch (piece.toLowerCase()) {
            case "helmet" -> Material.CHAINMAIL_HELMET;
            case "chestplate" -> Material.CHAINMAIL_CHESTPLATE;
            case "leggings" -> Material.CHAINMAIL_LEGGINGS;
            case "boots" -> Material.CHAINMAIL_BOOTS;
            default -> Material.CHAINMAIL_HELMET;
        };
    }

    private static int getChainmailArmorValue(String piece) {
        return switch (piece.toLowerCase()) {
            case "helmet", "boots" -> 2;
            case "chestplate" -> 5;
            case "leggings" -> 4;
            default -> 2;
        };
    }

    // Helper methods for diamond armor
    private static Material getDiamondMaterial(String piece) {
        return switch (piece.toLowerCase()) {
            case "helmet" -> Material.DIAMOND_HELMET;
            case "chestplate" -> Material.DIAMOND_CHESTPLATE;
            case "leggings" -> Material.DIAMOND_LEGGINGS;
            case "boots" -> Material.DIAMOND_BOOTS;
            default -> Material.DIAMOND_HELMET;
        };
    }

    private static int getDiamondArmorValue(String piece) {
        return switch (piece.toLowerCase()) {
            case "helmet", "boots" -> 3;
            case "chestplate" -> 8;
            case "leggings" -> 6;
            default -> 3;
        };
    }

    // Helper methods for netherite armor
    private static Material getNetheriteMaterial(String piece) {
        return switch (piece.toLowerCase()) {
            case "helmet" -> Material.NETHERITE_HELMET;
            case "chestplate" -> Material.NETHERITE_CHESTPLATE;
            case "leggings" -> Material.NETHERITE_LEGGINGS;
            case "boots" -> Material.NETHERITE_BOOTS;
            default -> Material.NETHERITE_HELMET;
        };
    }

    private static int getNetheriteArmorValue(String piece) {
        return switch (piece.toLowerCase()) {
            case "helmet", "boots" -> 3;
            case "chestplate" -> 8;
            case "leggings" -> 6;
            default -> 3;
        };
    }
}