package model.items;

import model.characters.Character;

public class Potion extends Item implements Usable {

    private PotionType potionType;
    private int potency;
    private int remainingUses;
    private final int maxUses;

    public enum PotionType {
        HEALTH("Restores health points"),
        MANA("Restores mana points"),
        STRENGTH("Temporarily increases strength"),
        DEFENSE("Temporarily increases defense");

        private final String effect;

        PotionType(String effect) {
            this.effect = effect;
        }

        public String getEffect() {
            return effect;
        }
    }

    public Potion(String name, String description, int basePrice, ItemRarity rarity,
                  PotionType potionType, int potency, int maxUses) {
        super(name, description, 1, basePrice, rarity);
        this.potionType = potionType;
        this.potency = potency;
        this.maxUses = maxUses;
        this.remainingUses = maxUses;
    }

    @Override
    public boolean use(Character target) {
        if (!canUse(target)) {
            return false;
        }

        switch (potionType) {
            case HEALTH:
                target.heal(potency);
                break;
            case MANA:
                target.restoreMana(potency);
                break;
            default:
                break;
        }

        remainingUses--;
        return true;
    }

    @Override
    public boolean canUse(Character target) {
        if (remainingUses <= 0) {
            return false;
        }

        switch (potionType) {
            case HEALTH:
                return target.getCurrentHealth() < target.getMaxHealth();
            case MANA:
                return target.getCurrentMana() < target.getMaxMana();
            default:
                return true;
        }
    }

    @Override
    public int getRemainingUses() {
        return remainingUses;
    }

    @Override
    public boolean isSellable() {
        return remainingUses == maxUses;
    }

    public PotionType getPotionType() {
        return potionType;
    }

    public int getPotency() {
        return potency;
    }

    public int getMaxUses() {
        return maxUses;
    }

    @Override
    public String toString() {
        return String.format("%s | Type: %s | Potency: %d | Uses: %d/%d",
                super.toString(), potionType, potency, remainingUses, maxUses);
    }
}