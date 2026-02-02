package SurvivalHard.items.weapons;

import org.bukkit.Material;

/**
 * Factory class for creating weapons using composition.
 * Provides convenient methods to create different types of weapons.
 */
public class WeaponFactory {

    // === SWORDS ===
    public static Weapon createWoodenSword() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Wooden")
                .material(Material.WOODEN_SWORD)
                .attackDamage(4.0)
                .attackSpeed(1.6)
                .weaponType("sword")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createStoneSword() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Stone")
                .material(Material.STONE_SWORD)
                .attackDamage(5.0)
                .attackSpeed(1.6)
                .weaponType("sword")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createIronSword() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Iron")
                .material(Material.IRON_SWORD)
                .attackDamage(6.0)
                .attackSpeed(1.6)
                .weaponType("sword")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createGoldSword() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Golden")
                .material(Material.GOLDEN_SWORD)
                .attackDamage(4.0)
                .attackSpeed(1.6)
                .weaponType("sword")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createDiamondSword() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Diamond")
                .material(Material.DIAMOND_SWORD)
                .attackDamage(7.0)
                .attackSpeed(1.6)
                .weaponType("sword")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createNetheriteSword() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Netherite")
                .material(Material.NETHERITE_SWORD)
                .attackDamage(8.0)
                .attackSpeed(1.6)
                .weaponType("sword")
                .build();
        return new Weapon(stats);
    }

    // === AXES ===
    public static Weapon createWoodenAxe() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Wooden")
                .material(Material.WOODEN_AXE)
                .attackDamage(7.0)
                .attackSpeed(0.8)
                .weaponType("axe")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createStoneAxe() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Stone")
                .material(Material.STONE_AXE)
                .attackDamage(9.0)
                .attackSpeed(0.8)
                .weaponType("axe")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createIronAxe() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Iron")
                .material(Material.IRON_AXE)
                .attackDamage(9.0)
                .attackSpeed(0.9)
                .weaponType("axe")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createGoldAxe() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Golden")
                .material(Material.GOLDEN_AXE)
                .attackDamage(7.0)
                .attackSpeed(1.0)
                .weaponType("axe")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createDiamondAxe() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Diamond")
                .material(Material.DIAMOND_AXE)
                .attackDamage(9.0)
                .attackSpeed(1.0)
                .weaponType("axe")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createNetheriteAxe() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Netherite")
                .material(Material.NETHERITE_AXE)
                .attackDamage(10.0)
                .attackSpeed(1.0)
                .weaponType("axe")
                .build();
        return new Weapon(stats);
    }

    // === SPECIAL WEAPONS ===
    public static Weapon createMace() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Heavy")
                .material(Material.MACE)
                .attackDamage(5.0)
                .attackSpeed(0.6)
                .weaponType("mace")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createTrident() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Prismarine")
                .material(Material.TRIDENT)
                .attackDamage(9.0)
                .attackSpeed(1.1)
                .weaponType("trident")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createBow() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Hunting")
                .material(Material.BOW)
                .attackDamage(2.0) // Base arrow damage
                .attackSpeed(1.0) // Draw speed modifier
                .weaponType("bow")
                .build();
        return new Weapon(stats);
    }

    public static Weapon createCrossbow() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Mechanical")
                .material(Material.CROSSBOW)
                .attackDamage(11.0) // Higher base damage than bow
                .attackSpeed(0.25) // Much slower reload
                .weaponType("crossbow")
                .build();
        return new Weapon(stats);
    }

    // === BOOMERANG ===
    public static Weapon createBoomerang() {
        WeaponStats stats = new WeaponStats.Builder()
                .materialName("Wooden")
                .material(Material.STICK)
                .attackDamage(3.0) // Lower damage but ranged
                .attackSpeed(1.2) // Fast throw speed
                .weaponType("boomerang")
                .build();
        return new Weapon(stats);
    }

    // Helper method to create weapons based on material and type
    public static Weapon createWeapon(String material, String weaponType) {
        return switch (material.toLowerCase() + "_" + weaponType.toLowerCase()) {
            // Swords
            case "wooden_sword" -> createWoodenSword();
            case "stone_sword" -> createStoneSword();
            case "iron_sword" -> createIronSword();
            case "golden_sword" -> createGoldSword();
            case "diamond_sword" -> createDiamondSword();
            case "netherite_sword" -> createNetheriteSword();

            // Axes
            case "wooden_axe" -> createWoodenAxe();
            case "stone_axe" -> createStoneAxe();
            case "iron_axe" -> createIronAxe();
            case "golden_axe" -> createGoldAxe();
            case "diamond_axe" -> createDiamondAxe();
            case "netherite_axe" -> createNetheriteAxe();

            // Special weapons
            case "heavy_mace" -> createMace();
            case "prismarine_trident" -> createTrident();
            case "hunting_bow" -> createBow();
            case "mechanical_crossbow" -> createCrossbow();
            case "wooden_boomerang" -> createBoomerang();

            default -> null;
        };
    }
}