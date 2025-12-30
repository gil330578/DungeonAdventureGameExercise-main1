package model.items;

public class Armor extends Item {

    private int defense;
    private ArmorSlot slot;

    public enum ArmorSlot {
        HEAD("Head", 0.15),
        CHEST("Chest", 0.40),
        LEGS("Legs", 0.25),
        BOOTS("Boots", 0.10),
        GLOVES("Gloves", 0.10);

        private final String displayName;
        private final double defenseContribution;

        ArmorSlot(String displayName, double defenseContribution) {
            this.displayName = displayName;
            this.defenseContribution = defenseContribution;
        }

        public String getDisplayName() {
            return displayName;
        }

        public double getDefenseContribution() {
            return defenseContribution;
        }
    }

    public Armor(String name, String description, int weight, int basePrice,
                 ItemRarity rarity, int defense, ArmorSlot slot) {
        super(name, description, weight, basePrice, rarity);
        this.defense = defense;
        this.slot = slot;
    }

    public double calculateDamageReduction() {
        double reduction = (defense * slot.getDefenseContribution()) / 100.0;
        return Math.min(reduction, 0.75);
    }

    public int reduceDamage(int incomingDamage) {
        double reduction = calculateDamageReduction();
        double damageAfterReduction = incomingDamage * (1 - reduction);
        return (int) Math.ceil(damageAfterReduction);
    }

    public int getDefense() {
        return defense;
    }

    public ArmorSlot getSlot() {
        return slot;
    }

    @Override
    public String toString() {
        return String.format("%s | Defense: %d | Slot: %s",
                super.toString(), defense, slot.getDisplayName());
    }
}