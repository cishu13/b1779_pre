package SurvivalHard.items.weapons;


import org.bukkit.Material;

public class WeaponStats {
    private final String materialName;
    private final Material material;
    private final double attackDamage;
    private final double attackSpeed;
    private final String weaponType;

    public WeaponStats(String materialName, Material material, double attackDamage, double attackSpeed, String weaponType) {
        this.materialName = materialName;
        this.material = material;
        this.attackDamage = attackDamage;
        this.attackSpeed = attackSpeed;
        this.weaponType = weaponType.toLowerCase();
    }

    public String getMaterialName() {
        return materialName;
    }

    public Material getMaterial() {
        return material;
    }

    public double getAttackDamage() {
        return attackDamage;
    }

    public double getAttackSpeed() {
        return attackSpeed;
    }

    public String getWeaponType() {
        return weaponType;
    }

    public static class Builder {
        private String materialName;
        private Material material;
        private double attackDamage;
        private double attackSpeed;
        private String weaponType;

        public Builder materialName(String materialName) {
            this.materialName = materialName;
            return this;
        }

        public Builder material(Material material) {
            this.material = material;
            return this;
        }

        public Builder attackDamage(double attackDamage) {
            this.attackDamage = attackDamage;
            return this;
        }

        public Builder attackSpeed(double attackSpeed) {
            this.attackSpeed = attackSpeed;
            return this;
        }

        public Builder weaponType(String weaponType) {
            this.weaponType = weaponType;
            return this;
        }

        public WeaponStats build() {
            return new WeaponStats(materialName, material, attackDamage, attackSpeed, weaponType);
        }
    }
} 