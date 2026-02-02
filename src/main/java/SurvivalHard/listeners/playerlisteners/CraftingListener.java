package SurvivalHard.listeners.playerlisteners;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import SurvivalHard.items.armor.ArmorFactory;
import SurvivalHard.items.armor.Armor;
import SurvivalHard.items.weapons.WeaponFactory;
import SurvivalHard.items.weapons.Weapon;
import org.bukkit.event.inventory.PrepareItemCraftEvent;

public class CraftingListener implements Listener {

    @EventHandler
    public void onCraftItem(CraftItemEvent event) {
        ItemStack result = event.getRecipe().getResult();
        Material resultType = result.getType();

        // Check if the crafted item is vanilla armor
        if (isVanillaArmor(resultType)) {
            // Get the armor piece type from the result
            String armorPiece = getArmorPieceFromMaterial(resultType);
            String armorMaterial = getArmorMaterialFromMaterial(resultType);

            if (armorPiece != null && armorMaterial != null) {
                // Create our custom armor
                Armor customArmor = createCustomArmor(armorMaterial, armorPiece);
                if (customArmor != null) {
                    // Set the custom armor as the result
                    event.getInventory().setResult(customArmor.getItem());
                }
            }
        }

        // Check if the crafted item is vanilla weapon
        if (isVanillaWeapon(resultType)) {
            String weaponType = getWeaponTypeFromMaterial(resultType);
            String weaponMaterial = getWeaponMaterialFromMaterial(resultType);

            if (weaponType != null && weaponMaterial != null) {
                // Create our custom weapon
                Weapon customWeapon = createCustomWeapon(weaponMaterial, weaponType);
                if (customWeapon != null) {
                    // Set the custom weapon as the result
                    event.getInventory().setResult(customWeapon.getItem());
                }
            }
        }
    }

    @EventHandler
    public void onPrepareItemCraft(PrepareItemCraftEvent event) {
        ItemStack result = event.getInventory().getResult();
        if (result == null) {
            return;
        }

        Material resultType = result.getType();

        // Handle armor preview
        if (isVanillaArmor(resultType)) {
            String armorPiece = getArmorPieceFromMaterial(resultType);
            String armorMaterial = getArmorMaterialFromMaterial(resultType);

            if (armorPiece != null && armorMaterial != null) {
                Armor customArmor = createCustomArmor(armorMaterial, armorPiece);
                if (customArmor != null) {
                    event.getInventory().setResult(customArmor.getItem());
                }
            }
        }

        // Handle weapon preview
        if (isVanillaWeapon(resultType)) {
            String weaponType = getWeaponTypeFromMaterial(resultType);
            String weaponMaterial = getWeaponMaterialFromMaterial(resultType);

            if (weaponType != null && weaponMaterial != null) {
                Weapon customWeapon = createCustomWeapon(weaponMaterial, weaponType);
                if (customWeapon != null) {
                    event.getInventory().setResult(customWeapon.getItem());
                }
            }
        }
    }

    // === ARMOR METHODS (existing) ===
    private boolean isVanillaArmor(Material material) {
        return material.name().contains("_HELMET") ||
                material.name().contains("_CHESTPLATE") ||
                material.name().contains("_LEGGINGS") ||
                material.name().contains("_BOOTS");
    }

    private String getArmorPieceFromMaterial(Material material) {
        String name = material.name();
        if (name.contains("_HELMET"))
            return "helmet";
        if (name.contains("_CHESTPLATE"))
            return "chestplate";
        if (name.contains("_LEGGINGS"))
            return "leggings";
        if (name.contains("_BOOTS"))
            return "boots";
        return null;
    }

    private String getArmorMaterialFromMaterial(Material material) {
        String name = material.name();
        if (name.contains("LEATHER_"))
            return "Leather";
        if (name.contains("GOLDEN_"))
            return "Gold";
        if (name.contains("CHAINMAIL_"))
            return "Chainmail";
        if (name.contains("IRON_"))
            return "Iron";
        if (name.contains("DIAMOND_"))
            return "Diamond";
        if (name.contains("NETHERITE_"))
            return "Netherite";
        return null;
    }

    private Armor createCustomArmor(String material, String piece) {
        return switch (material) {
            case "Leather" -> ArmorFactory.createLeatherArmor(piece);
            case "Gold" -> ArmorFactory.createGoldArmor(piece);
            case "Chainmail" -> ArmorFactory.createChainmailArmor(piece);
            case "Iron" -> ArmorFactory.createIronArmor(piece);
            case "Diamond" -> ArmorFactory.createDiamondArmor(piece);
            case "Netherite" -> ArmorFactory.createNetheriteArmor(piece);
            default -> null;
        };
    }

    // === WEAPON METHODS (new) ===
    private boolean isVanillaWeapon(Material material) {
        return material.name().contains("_SWORD") ||
                material.name().contains("_AXE") ||
                material == Material.MACE ||
                material == Material.TRIDENT ||
                material == Material.BOW ||
                material == Material.CROSSBOW ||
                material == Material.STICK; // Add stick for boomerang
    }

    private String getWeaponTypeFromMaterial(Material material) {
        String name = material.name();
        if (name.contains("_SWORD"))
            return "sword";
        if (name.contains("_AXE"))
            return "axe";
        if (name.equals("MACE"))
            return "mace";
        if (name.equals("TRIDENT"))
            return "trident";
        if (name.equals("BOW"))
            return "bow";
        if (name.equals("CROSSBOW"))
            return "crossbow";
        if (name.equals("STICK"))
            return "boomerang";
        return null;
    }

    private String getWeaponMaterialFromMaterial(Material material) {
        String name = material.name();
        if (name.contains("WOODEN_"))
            return "wooden";
        if (name.contains("STONE_"))
            return "stone";
        if (name.contains("IRON_"))
            return "iron";
        if (name.contains("GOLDEN_"))
            return "golden";
        if (name.contains("DIAMOND_"))
            return "diamond";
        if (name.contains("NETHERITE_"))
            return "netherite";
        if (name.equals("MACE"))
            return "heavy";
        if (name.equals("TRIDENT"))
            return "prismarine";
        if (name.equals("BOW"))
            return "hunting";
        if (name.equals("CROSSBOW"))
            return "mechanical";
        if (name.equals("STICK"))
            return "wooden";
        return null;
    }

    private Weapon createCustomWeapon(String material, String weaponType) {
        return WeaponFactory.createWeapon(material, weaponType);
    }
}