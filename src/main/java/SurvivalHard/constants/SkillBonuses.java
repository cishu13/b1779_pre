package SurvivalHard.constants;

import SurvivalHard.managers.SkillManager;

public class SkillBonuses {
    private static final int SPECIAL_BONUS_LEVEL_1 = 25;
    private static final int SPECIAL_BONUS_LEVEL_2 = 50;

    // Custom crit chance and damage multiplier for Combat skill
    private static final double BASE_CRIT_CHANCE = 0.05; // 5% base chance
    private static final double CRIT_CHANCE_PER_LEVEL = 0.01; // +1% per level
    private static final double BASE_CRIT_MULTIPLIER = 1.5; // 50% more damage
    private static final double CRIT_MULTIPLIER_PER_LEVEL = 0.02; // +2% per level

    // Add constants for chain sweep bonus
    private static final int CHAIN_SWEEP_MIN_LEVEL = 25;
    private static final double BASE_CHAIN_DAMAGE_PERCENT = 0.2; // 20% of original damage
    private static final double CHAIN_DAMAGE_INCREMENT = 0.05; // +5% per 5 levels
    private static final double BASE_CHAIN_RANGE = 2.0;
    private static final double CHAIN_RANGE_INCREMENT = 0.5;
    private static final int BASE_CHAIN_TARGETS = 2;
    private static final int CHAIN_TARGETS_INCREMENT = 2; // +2 targets every 5 levels

    // Constants for Rapid Fire ability (level 50 bow ability)
    private static final int RAPID_FIRE_MIN_LEVEL = 50;
    private static final int RAPID_FIRE_ARROWS = 20; // Number of arrows in rapid fire
    private static final long RAPID_FIRE_DELAY = 5L; // Ticks between arrows
    private static final double RAPID_FIRE_DAMAGE_MULTIPLIER = 0.8; // 80% damage per arrow
    private static final double HOMING_RANGE = 4.0; // Range to find targets for homing
    private static final double AOE_RANGE = 5.0; // AoE explosion range
    private static final double AOE_DAMAGE_MULTIPLIER = 0.6; // 60% damage for AoE
    private static final long RAPID_FIRE_COOLDOWN = 30000; // 30 seconds cooldown

    // Constants for Shockwave ability (level 50 melee ability)
    private static final int SHOCKWAVE_MIN_LEVEL = 50;
    private static final double SHOCKWAVE_BASE_DAMAGE = 24; // Base flat damage
    private static final double SHOCKWAVE_PERCENT_DAMAGE = 0.25; // 25% of target's max health
    private static final double SHOCKWAVE_RANGE = 15.0; // Maximum range of the shockwave
    private static final double SHOCKWAVE_SPEED = 1.5; // Blocks per tick (medium speed)
    private static final long SHOCKWAVE_COOLDOWN = 10000; // 10 seconds cooldown
    private static final int SHOCKWAVE_KNOCKBACK = 2; // Strength of knockback effect


    public boolean canVeinMine(String skill, int level) {
        return (skill.equals(SkillManager.MINING) || skill.equals(SkillManager.TREE_FARMING))
                && level >= SPECIAL_BONUS_LEVEL_1;
    }

    public double getMiningBonus(int level) {
        double bonus = level * 0.04;
        return bonus;
    }

    public double getFarmingBonus(int level) {
        double bonus = level * 0.04;
        return bonus;
    }

    public double getTreeFarmingBonus(int level) {
        double bonus = level * 0.04;
        return bonus;
    }

    public double getCombatDamageBonus(int level) {
        double bonus = 1.0 + (level * 0.02); // +2% damage per level

        // Special bonuses at level 25 and 50
        if (level >= SPECIAL_BONUS_LEVEL_2) {
            bonus += 0.5; // Additional +50% at level 50
        } else if (level >= SPECIAL_BONUS_LEVEL_1) {
            bonus += 0.25; // Additional +25% at level 25
        }

        return bonus;
    }

    public boolean isCriticalHit(int level) {
        double critChance = getCombatCritChance(level);

        // Special bonuses at level 25 and 50
        if (level >= SPECIAL_BONUS_LEVEL_2) {
            critChance += 0.15; // Additional +15% at level 50
        } else if (level >= SPECIAL_BONUS_LEVEL_1) {
            critChance += 0.1; // Additional +10% at level 25
        }

        // Cap at 75% max crit chance
        critChance = Math.min(critChance, 0.75);

        return Math.random() < critChance;
    }

    public double getCombatCritChance(int level) {
        double critChance = BASE_CRIT_CHANCE + (level * CRIT_CHANCE_PER_LEVEL);
        return critChance;
    }

    public double getCriticalDamageMultiplier(int level) {
        double multiplier = BASE_CRIT_MULTIPLIER + (level * CRIT_MULTIPLIER_PER_LEVEL);

        // Special bonuses at level 25 and 50
        if (level >= SPECIAL_BONUS_LEVEL_2) {
            multiplier += 1.0; // Additional +100% at level 50 (x3.5 total at level 50)
        } else if (level >= SPECIAL_BONUS_LEVEL_1) {
            multiplier += 0.5; // Additional +50% at level 25
        }

        return multiplier;
    }

    public double getEnchantingBonus(int level) {
        double bonus = 1.0 + (level * 0.02); // +2% bonus per level
        return bonus;
    }

    public int getEnchantingLevelRefund(int level) {
        if (level >= SPECIAL_BONUS_LEVEL_2) {
            return 3;
        } else if (level >= SPECIAL_BONUS_LEVEL_1) {
            return 1;
        }
        return 0;
    }

    public double getAnvilDiscount(int level) {
        if (level >= SPECIAL_BONUS_LEVEL_2) {
            return 0.75;
        } else if (level >= SPECIAL_BONUS_LEVEL_1) {
            return 0.5;
        }
        return 0;
    }

    public double getFishingLuckBonus(int level) {
        double bonus = (level * 0.01);

        // Special bonuses at level 25 and 50
        if (level >= SPECIAL_BONUS_LEVEL_2) {
            bonus += 0.35; // Additional +35% at level 50
        } else if (level >= SPECIAL_BONUS_LEVEL_1) {
            bonus += 0.15; // Additional +15% at level 25
        }

        return bonus;
    }

    public double getBrewingDurationBonus(int level) {
        double bonus = 1.0 + (level * 0.03); // +3% duration per level

        // Special bonuses at level 25 and 50
        if (level >= SPECIAL_BONUS_LEVEL_2) {
            bonus += 0.5; // Additional +50% at level 50
        } else if (level >= SPECIAL_BONUS_LEVEL_1) {
            bonus += 0.25; // Additional +25% at level 25
        }

        return bonus;
    }

    public int getBrewingPotencyBonus(int level) {
        // At level 25, +1 amplifier level
        // At level 50, +2 amplifier levels
        if (level >= SPECIAL_BONUS_LEVEL_2) {
            return 2;
        } else if (level >= SPECIAL_BONUS_LEVEL_1) {
            return 1;
        }

        return 0;
    }

    // Add methods for chain sweep bonus
    public boolean hasChainSweep(int level) {
        return level >= CHAIN_SWEEP_MIN_LEVEL;
    }

    public double getChainSweepDamageMultiplier(int level) {
        if (!hasChainSweep(level))
            return 0.0;
        int tiers = (level - CHAIN_SWEEP_MIN_LEVEL) / 5;
        return BASE_CHAIN_DAMAGE_PERCENT + (tiers * CHAIN_DAMAGE_INCREMENT);
    }

    public double getChainSweepRange(int level) {
        if (!hasChainSweep(level))
            return 0.0;
        int tiers = (level - CHAIN_SWEEP_MIN_LEVEL) / 5;
        return BASE_CHAIN_RANGE + (tiers * CHAIN_RANGE_INCREMENT);
    }

    public int getChainSweepMaxTargets(int level) {
        if (!hasChainSweep(level))
            return 0;
        int tiers = (level - CHAIN_SWEEP_MIN_LEVEL) / 5; // Increment every 5
        return BASE_CHAIN_TARGETS + (tiers * CHAIN_TARGETS_INCREMENT);
    }

    // Add methods for rapid fire bow ability
    public boolean hasRapidFire(int level) {
        return level >= RAPID_FIRE_MIN_LEVEL;
    }

    public int getRapidFireArrows() {
        return RAPID_FIRE_ARROWS;
    }

    public long getRapidFireDelay() {
        return RAPID_FIRE_DELAY;
    }

    public double getRapidFireDamageMultiplier() {
        return RAPID_FIRE_DAMAGE_MULTIPLIER;
    }

    public double getHomingRange() {
        return HOMING_RANGE;
    }

    public double getAoERange() {
        return AOE_RANGE;
    }

    public double getAoEDamageMultiplier() {
        return AOE_DAMAGE_MULTIPLIER;
    }

    public long getRapidFireCooldown() {
        return RAPID_FIRE_COOLDOWN;
    }
    // Add methods for shockwave ability
    public boolean hasShockwave(int level) {
        return level >= SHOCKWAVE_MIN_LEVEL;
    }

    public double getShockwaveBaseDamage() {
        return SHOCKWAVE_BASE_DAMAGE;
    }

    public double getShockwavePercentDamage() {
        return SHOCKWAVE_PERCENT_DAMAGE;
    }

    public double getShockwaveRange() {
        return SHOCKWAVE_RANGE;
    }

    public double getShockwaveSpeed() {
        return SHOCKWAVE_SPEED;
    }

    public long getShockwaveCooldown() {
        return SHOCKWAVE_COOLDOWN;
    }

    public int getShockwaveKnockback() {
        return SHOCKWAVE_KNOCKBACK;
    }
}