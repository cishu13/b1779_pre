package SurvivalHard.items.armor;

import org.bukkit.Material;

public class ArmorStats {
    private final String materialName;
    private final Material material;
    private final int armorValue;
    private final int toughness;
    private final String piece;

    public ArmorStats(String materialName, Material material, int armorValue, int toughness, String piece) {
        this.materialName = materialName;
        this.material = material;
        this.armorValue = armorValue;
        this.toughness = toughness;
        this.piece = piece.toLowerCase();
    }

    public String getMaterialName() {
        return materialName;
    }

    public Material getMaterial() {
        return material;
    }

    public int getArmorValue() {
        return armorValue;
    }

    public int getToughness() {
        return toughness;
    }

    public String getPiece() {
        return piece;
    }

    public static class Builder {
        private String materialName;
        private Material material;
        private int armorValue;
        private int toughness;
        private String piece;

        public Builder materialName(String materialName) {
            this.materialName = materialName;
            return this;
        }

        public Builder material(Material material) {
            this.material = material;
            return this;
        }

        public Builder armorValue(int armorValue) {
            this.armorValue = armorValue;
            return this;
        }

        public Builder toughness(int toughness) {
            this.toughness = toughness;
            return this;
        }

        public Builder piece(String piece) {
            this.piece = piece;
            return this;
        }

        public ArmorStats build() {
            return new ArmorStats(materialName, material, armorValue, toughness, piece);
        }
    }
}