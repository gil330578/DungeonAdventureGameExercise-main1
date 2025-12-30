package model.characters;

import model.exceptions.InvalidActionException;
import model.items.Weapon;
import model.items.Armor;
import model.items.Item;
import model.items.Potion;
import model.exceptions.InventoryFullException;
import model.exceptions.ItemNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Stack;

public abstract class Character implements Attackable {

    protected String name;
    protected int level;
    protected int experience;
    protected int gold;

    protected int currentHealth;
    protected int maxHealth;
    protected int currentMana;
    protected int maxMana;

    protected int baseStrength;
    protected int baseDefense;

    protected HashMap<Armor.ArmorSlot, Armor> equippedArmor;
    protected Weapon equippedWeapon;

    protected ArrayList<Item> inventory;
    protected Stack<Item> recentlyUsedItems;
    protected final int maxInventorySize;

    protected static final int EXPERIENCE_PER_LEVEL = 100;
    protected static final int DEFAULT_INVENTORY_SIZE = 20;

    public Character(String name, int maxHealth, int maxMana,
                     int baseStrength, int baseDefense) {
        this.name = name;
        this.level = 1;
        this.experience = 0;
        this.gold = 0;

        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.maxMana = maxMana;
        this.currentMana = maxMana;

        this.baseStrength = baseStrength;
        this.baseDefense = baseDefense;

        this.equippedArmor = new HashMap<>();
        this.equippedWeapon = null;

        this.inventory = new ArrayList<>();
        this.recentlyUsedItems = new Stack<>();
        this.maxInventorySize = DEFAULT_INVENTORY_SIZE;
    }

    @Override
    public void takeDamage(int damage) {
        int finalDamage = damage;
        if (finalDamage < 0) {
            finalDamage = 0;
        }
        this.currentHealth -= finalDamage;
        if (this.currentHealth < 0) {
            this.currentHealth = 0;
        }
    }

    @Override
    public boolean isAlive() {
        return currentHealth > 0;
    }

    @Override
    public int getCurrentHealth() {
        return currentHealth;
    }

    @Override
    public int getMaxHealth() {
        return maxHealth;
    }

    public void addItem(Item item) throws InventoryFullException {
        if (inventory.size() >= maxInventorySize) {
            throw new InventoryFullException(item.getName(),inventory.size());
        }
        inventory.add(item);
    }

    public Item removeItem(String itemName) throws ItemNotFoundException {
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i).getName().equals(itemName)) {
                return inventory.remove(i);
            }
        }
        throw new ItemNotFoundException("Item not found: " + itemName);
    }

    public <T extends Item> ArrayList<T> findItemsByType(Class<T> itemClass) {
        ArrayList<T> foundItems = new ArrayList<>();
        for (Item item : inventory) {
            if (itemClass.isInstance(item)) {
                foundItems.add(itemClass.cast(item));
            }
        }
        return foundItems;
    }

    public HashMap<Item.ItemRarity, ArrayList<Item>> getItemsByRarity() {
        HashMap<Item.ItemRarity, ArrayList<Item>> map = new HashMap<>();
        for (Item item : inventory) {
            if (!map.containsKey(item.getRarity())) {
                map.put(item.getRarity(), new ArrayList<>());
            }
            map.get(item.getRarity()).add(item);
        }
        return map;
    }

    public void equipWeapon(Weapon weapon) throws ItemNotFoundException, InventoryFullException {
        if (!inventory.contains(weapon)) {
            throw new ItemNotFoundException("Weapon not in inventory");
        }

        if (equippedWeapon != null) {
            if (inventory.size() >= maxInventorySize) {
                // Technically we are swapping, so size won't change,
                // but we check just in case logic changes later
            }
            inventory.add(equippedWeapon);
        }

        inventory.remove(weapon);
        this.equippedWeapon = weapon;
    }

    public void equipArmor(Armor armor) throws ItemNotFoundException, InventoryFullException {
        if (!inventory.contains(armor)) {
            throw new ItemNotFoundException("Armor not in inventory");
        }

        Armor.ArmorSlot slot = armor.getSlot();

        if (equippedArmor.containsKey(slot)) {
            inventory.add(equippedArmor.get(slot));
        }

        inventory.remove(armor);
        equippedArmor.put(slot, armor);
    }

    public int getTotalDefense() {
        int total = baseDefense;
        for (Armor armor : equippedArmor.values()) {
            total += armor.getDefense();
        }
        return total;
    }

    public void heal(int amount) {
        this.currentHealth += amount;
        if (this.currentHealth > maxHealth) {
            this.currentHealth = maxHealth;
        }
    }

    public void restoreMana(int amount) {
        this.currentMana += amount;
        if (this.currentMana > maxMana) {
            this.currentMana = maxMana;
        }
    }

    public boolean useMana(int amount) {
        if (currentMana >= amount) {
            currentMana -= amount;
            return true;
        }
        return false;
    }

    public void gainExperience(int amount) {
        this.experience += amount;
        while (this.experience >= EXPERIENCE_PER_LEVEL) {
            this.experience -= EXPERIENCE_PER_LEVEL;
            this.level++;
            onLevelUp();
        }
    }

    protected abstract void onLevelUp();

    public abstract int calculateAttackDamage();

    public abstract boolean useSpecialAbility(Character target) throws InvalidActionException;

    public void pushRecentlyUsed(Item item) {
        recentlyUsedItems.push(item);
    }

    public Item popRecentlyUsed() {
        if (recentlyUsedItems.isEmpty()) {
            return null;
        }
        return recentlyUsedItems.pop();
    }

    public Item peekRecentlyUsed() {
        if (recentlyUsedItems.isEmpty()) {
            return null;
        }
        return recentlyUsedItems.peek();
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public int getExperience() {
        return experience;
    }

    public int getGold() {
        return gold;
    }

    public void addGold(int amount) {
        this.gold += amount;
    }

    public boolean spendGold(int amount) {
        if (gold >= amount) {
            gold -= amount;
            return true;
        }
        return false;
    }

    public int getCurrentMana() {
        return currentMana;
    }

    public int getMaxMana() {
        return maxMana;
    }

    public int getBaseStrength() {
        return baseStrength;
    }

    public int getBaseDefense() {
        return baseDefense;
    }

    public Weapon getEquippedWeapon() {
        return equippedWeapon;
    }

    public HashMap<Armor.ArmorSlot, Armor> getEquippedArmor() {
        return new HashMap<>(equippedArmor);
    }

    public ArrayList<Item> getInventory() {
        return new ArrayList<>(inventory);
    }

    public int getInventorySize() {
        return inventory.size();
    }

    public int getMaxInventorySize() {
        return maxInventorySize;
    }

    @Override
    public String toString() {
        return String.format("%s (Level %d) - HP: %d/%d, Mana: %d/%d, Gold: %d",
                name, level, currentHealth, maxHealth, currentMana, maxMana, gold);
    }
}