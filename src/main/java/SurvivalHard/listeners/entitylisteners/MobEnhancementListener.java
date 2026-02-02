package SurvivalHard.listeners.entitylisteners;

import SurvivalHard.SurvivalHard;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.Random;
import SurvivalHard.managers.DifficultyManager;

public class MobEnhancementListener implements Listener {
    private final SurvivalHard plugin;
    private final Random random = new Random();
    private final DifficultyManager difficultyManager;

    public MobEnhancementListener(SurvivalHard plugin, DifficultyManager difficultyManager) {
        this.plugin = plugin;
        this.difficultyManager = difficultyManager;
    }

    @EventHandler
    public void onEntitySpawn(EntitySpawnEvent event) {
        Entity entity = event.getEntity();
        
        // Calculate local difficulty based on nearby players
        int localDifficulty = difficultyManager.calculateLocalDifficulty(entity.getLocation());
        
        // Skip if difficulty is set to normal (0 or 1)
        if (localDifficulty <= 1)
            return;

        // Only enhance the four most common hostile mobs
        if (entity instanceof Zombie) {
            enhanceZombie((Zombie) entity, localDifficulty);
        } else if (entity instanceof Skeleton) {
            enhanceSkeleton((Skeleton) entity, localDifficulty);
        } else if (entity instanceof Spider) {
            enhanceSpider((Spider) entity, localDifficulty);
        } else if (entity instanceof Creeper) {
            enhanceCreeper((Creeper) entity, localDifficulty);
        } else {
            return;
        }
        entity.setMetadata("difficulty", new FixedMetadataValue(plugin, localDifficulty));
    }


    private void addEquipment(Entity entity, int difficultyLevel) {
        if (!(entity instanceof LivingEntity))
            return;
        if (entity instanceof Spider || entity instanceof Creeper)
            return;

        LivingEntity living = (LivingEntity) entity;

        // Update to max level difficulty of 7
        int minProtectionLevel = Math.max(difficultyLevel - 2, 0);
        int maxProtectionLevel = Math.min(difficultyLevel + 2, 6);

        int tier = Math.min(random.nextInt(maxProtectionLevel - minProtectionLevel + 1) + minProtectionLevel, 6);
        
        if (tier <= 1)
            return;

        Material[] chestMaterials = {
                Material.AIR,
                Material.LEATHER_CHESTPLATE,
                Material.GOLDEN_CHESTPLATE,
                Material.CHAINMAIL_CHESTPLATE,
                Material.IRON_CHESTPLATE,
                Material.DIAMOND_CHESTPLATE,
                Material.NETHERITE_CHESTPLATE
        };

        Material[] helmetMaterials = {
                Material.AIR,
                Material.LEATHER_HELMET,
                Material.GOLDEN_HELMET,
                Material.CHAINMAIL_HELMET,
                Material.IRON_HELMET,
                Material.DIAMOND_HELMET,
                Material.NETHERITE_HELMET
        };

        Material[] leggingsMaterials = {
                Material.AIR,
                Material.LEATHER_LEGGINGS,
                Material.GOLDEN_LEGGINGS,
                Material.CHAINMAIL_LEGGINGS,
                Material.IRON_LEGGINGS,
                Material.DIAMOND_LEGGINGS,
                Material.NETHERITE_LEGGINGS
        };

        Material[] bootsMaterials = {
                Material.AIR,
                Material.LEATHER_BOOTS,
                Material.GOLDEN_BOOTS,
                Material.CHAINMAIL_BOOTS,
                Material.IRON_BOOTS,
                Material.DIAMOND_BOOTS,
                Material.NETHERITE_BOOTS
        };

        Material[] swordMaterials = {
                Material.AIR,
                Material.WOODEN_SWORD,
                Material.STONE_SWORD,
                Material.GOLDEN_SWORD,
                Material.IRON_SWORD,
                Material.DIAMOND_SWORD,
                Material.NETHERITE_SWORD
        };

        ItemStack helmet = new ItemStack(helmetMaterials[tier]);
        ItemStack chest = new ItemStack(chestMaterials[tier]);
        ItemStack leggings = new ItemStack(leggingsMaterials[tier]);
        ItemStack boots = new ItemStack(bootsMaterials[tier]);

        ItemMeta helmetMeta = helmet.getItemMeta();
        ItemMeta chestMeta = chest.getItemMeta();
        ItemMeta leggingsMeta = leggings.getItemMeta();
        ItemMeta bootsMeta = boots.getItemMeta();

        // Add Protection
        helmetMeta.addEnchant(Enchantment.PROTECTION, tier, true);
        chestMeta.addEnchant(Enchantment.PROTECTION, tier, true);
        leggingsMeta.addEnchant(Enchantment.PROTECTION, tier, true);
        bootsMeta.addEnchant(Enchantment.PROTECTION, tier, true);

        helmet.setItemMeta(helmetMeta);
        chest.setItemMeta(chestMeta);
        leggings.setItemMeta(leggingsMeta);
        boots.setItemMeta(bootsMeta);

        living.getEquipment().setHelmet(helmet);
        living.getEquipment().setChestplate(chest);
        living.getEquipment().setLeggings(leggings);
        living.getEquipment().setBoots(boots);

        // Scale weapons too if desired
        if (living instanceof Zombie) {
            ItemStack sword = new ItemStack(swordMaterials[tier]);
            ItemMeta swordMeta = sword.getItemMeta();
            swordMeta.addEnchant(Enchantment.SHARPNESS, tier, true);
            sword.setItemMeta(swordMeta);
            living.getEquipment().setItemInMainHand(sword);
        }
        if (living instanceof Skeleton) {
            ItemStack bow = new ItemStack(Material.BOW);
            ItemMeta bowMeta = bow.getItemMeta();
            bowMeta.addEnchant(Enchantment.POWER, tier, true);
            bowMeta.addEnchant(Enchantment.PUNCH, tier / 2, true);
            bowMeta.addEnchant(Enchantment.FLAME, random.nextInt(1), true);
            bow.setItemMeta(bowMeta);
            living.getEquipment().setItemInMainHand(bow);
        }

    }


    private void enhanceZombie(Zombie zombie, int level) {
        // Base enhancements for all levels

        // Scale health based on difficulty
        double baseHealth = zombie.getAttribute(Attribute.MAX_HEALTH).getBaseValue();
        zombie.getAttribute(Attribute.MAX_HEALTH).setBaseValue(baseHealth * (1 + 0.2 * level));
        zombie.setHealth(zombie.getAttribute(Attribute.MAX_HEALTH).getValue());

        addEquipment(zombie, level);

        // Scale speed based on difficulty
        double baseSpeed = zombie.getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue();
        zombie.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(baseSpeed * (1 + 0.1 * level));

        // Level-specific enhancements
        switch (level) {
            case 2 -> zombie.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 0));
            case 3 -> {
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 0));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0));
            }
            case 4 -> {
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 1));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 0));
            }
            case 5 -> {
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 1));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 1));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0));
            }
            case 6 -> {
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 1));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 1));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 1));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 1));
            }
            case 7 -> {
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 2));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 1));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 2));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 1));
                zombie.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));
            }
        }
    }

    private void enhanceSkeleton(Skeleton skeleton, int level) {
        // Scale health based on difficulty
        double baseHealth = skeleton.getAttribute(Attribute.MAX_HEALTH).getBaseValue();
        skeleton.getAttribute(Attribute.MAX_HEALTH).setBaseValue(baseHealth * (1 + 0.2 * level));
        skeleton.setHealth(skeleton.getAttribute(Attribute.MAX_HEALTH).getValue());

        addEquipment(skeleton, level);

        // Level-specific enhancements
        switch (level) {
            case 2 -> skeleton.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0));
            case 3 -> {
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0));
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0));
            }
            case 4 -> {
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0));
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
            }
            case 5 -> {
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0));
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
            }
            case 6 -> {
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0));
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
            }
            case 7 -> {
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2));
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0));
                skeleton.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
            }
        }
    }

    private void enhanceSpider(Spider spider, int level) {
        // Scale health based on difficulty
        double baseHealth = spider.getAttribute(Attribute.MAX_HEALTH).getBaseValue();
        spider.getAttribute(Attribute.MAX_HEALTH).setBaseValue(baseHealth * (1 + 0.2 * level));
        spider.setHealth(spider.getAttribute(Attribute.MAX_HEALTH).getValue());

        // Scale speed based on difficulty
        double baseSpeed = spider.getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue();
        spider.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(baseSpeed * (1 + 0.1 * level));

        // Level-specific enhancements
        switch (level) {
            case 2 -> spider.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, Integer.MAX_VALUE, 1));
            case 3 -> {
                spider.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, Integer.MAX_VALUE, 2));
                spider.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 0));
            }
            case 4 -> {
                spider.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, Integer.MAX_VALUE, 3));
                spider.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 0));
                spider.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 0));
            }
            case 5 -> {
                spider.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, Integer.MAX_VALUE, 4));
                spider.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 1));
                spider.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 1));

                // 25% chance to spawn a jockey at highest difficulty
                if (random.nextDouble() < 0.25) {
                    Skeleton rider = (Skeleton) spider.getWorld().spawnEntity(spider.getLocation(),
                            EntityType.SKELETON);
                    spider.addPassenger(rider);
                    rider.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0));
                }
            }
            case 6 -> {
                spider.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, Integer.MAX_VALUE, 5));
                spider.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 1));
                spider.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 1));

                // 50% chance to spawn a jockey at highest difficulty
                if (random.nextDouble() < 0.5) {
                    Skeleton rider = (Skeleton) spider.getWorld().spawnEntity(spider.getLocation(),
                            EntityType.SKELETON);
                    spider.addPassenger(rider);
                    rider.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0));
                }
            }
            case 7 -> {
                spider.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, Integer.MAX_VALUE, 6));
                spider.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 1));
                spider.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 1));

                // 75% chance to spawn a jockey at highest difficulty
                if (random.nextDouble() < 0.75) {
                    Skeleton rider = (Skeleton) spider.getWorld().spawnEntity(spider.getLocation(),
                            EntityType.SKELETON);
                    spider.addPassenger(rider);
                    rider.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0));
                }
            }
        }
    }

    private void enhanceCreeper(Creeper creeper, int level) {
        // Scale health based on difficulty
        double baseHealth = creeper.getAttribute(Attribute.MAX_HEALTH).getBaseValue();
        creeper.getAttribute(Attribute.MAX_HEALTH).setBaseValue(baseHealth * (1 + 0.2 * level));
        creeper.setHealth(creeper.getAttribute(Attribute.MAX_HEALTH).getValue());

        // Scale speed based on difficulty
        double baseSpeed = creeper.getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue();
        creeper.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(baseSpeed * (1 + 0.1 * level));

        // Level-specific enhancements
        switch (level) {
            case 2 -> creeper.setPowered(random.nextDouble() < 0.1); // 10% chance of being charged
            case 3 -> {
                creeper.setPowered(random.nextDouble() < 0.2); // 20% chance of being charged
                creeper.setExplosionRadius(creeper.getExplosionRadius() + level / 3);
            }
            case 4 -> {
                creeper.setPowered(random.nextDouble() < 0.3); // 30% chance of being charged
                creeper.setExplosionRadius(creeper.getExplosionRadius() + level / 2);
                creeper.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0));
            }
            case 5 -> {
                creeper.setPowered(random.nextDouble() < 0.4); // 40% chance of being charged
                creeper.setExplosionRadius(creeper.getExplosionRadius() + level);
                creeper.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));
                creeper.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
            }

            case 6 -> {
                creeper.setPowered(random.nextDouble() < 0.5); // 50% chance of being charged
                creeper.setExplosionRadius(creeper.getExplosionRadius() + level * 2);
                creeper.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));
                creeper.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
            }
            case 7 -> {
                creeper.setPowered(random.nextDouble() < 0.75); // 75% chance of being charged
                creeper.setExplosionRadius(creeper.getExplosionRadius() + level * 3);
                creeper.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2));
                creeper.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
                creeper.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 1));
            }
        }
    }
}