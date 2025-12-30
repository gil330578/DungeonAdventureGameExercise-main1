package game;

import model.characters.Character;
import model.items.Item;
import model.items.Weapon;
import model.items.Armor;
import model.items.Potion;
import model.exceptions.InventoryFullException;
import model.exceptions.ItemNotFoundException;
import model.exceptions.InsufficientGoldException;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * מחלקה המייצגת חנות במשחק.
 * מאפשרת קנייה ומכירה של פריטים.
 */
public class Shop {

    private String name;
    private ArrayList<Item> inventory; // רשימת סוגי הפריטים שיש בחנות
    private HashMap<String, Integer> stock; // מיפוי שם פריט לכמות במלאי

    public Shop(String name) {
        this.name = name;
        this.inventory = new ArrayList<>();
        this.stock = new HashMap<>();
    }

    // ============================================================
    // ניהול מלאי החנות
    // ============================================================

    public void addItemToShop(Item item, int quantity) {
        // 1. בדיקה אם הפריט כבר קיים ברשימת הפריטים, אם לא - מוסיפים אותו
        boolean exists = false;
        for (Item i : inventory) {
            if (i.getName().equals(item.getName())) {
                exists = true;
                break;
            }
        }
        if (!exists) {
            inventory.add(item);
        }

        // 2. עדכון הכמות ב-HashMap
        // getOrDefault מביא את הכמות הנוכחית או 0 אם לא קיים, ואז מוסיפים את הכמות החדשה
        int currentStock = stock.getOrDefault(item.getName(), 0);
        stock.put(item.getName(), currentStock + quantity);
    }

    public ArrayList<Item> getAvailableItems() {
        ArrayList<Item> available = new ArrayList<>();

        for (Item item : inventory) {
            // בודקים אם יש לפחות 1 במלאי
            if (stock.getOrDefault(item.getName(), 0) > 0) {
                available.add(item);
            }
        }
        return available;
    }

    public ArrayList<Item> getItemsByCategory(String category) {
        ArrayList<Item> result = new ArrayList<>();
        String cat = category.toLowerCase(); // המרה לאותיות קטנות למניעת טעויות

        for (Item item : inventory) {
            // בודקים רק פריטים שיש במלאי
            if (stock.getOrDefault(item.getName(), 0) > 0) {
                if (cat.equals("weapon") && item instanceof Weapon) {
                    result.add(item);
                } else if (cat.equals("armor") && item instanceof Armor) {
                    result.add(item);
                } else if (cat.equals("potion") && item instanceof Potion) {
                    result.add(item);
                }
            }
        }
        return result;
    }

    // ============================================================
    // קנייה ומכירה
    // ============================================================

    public Item buyItem(Character customer, String itemName)
            throws ItemNotFoundException, InsufficientGoldException,
            InventoryFullException {

        // 1. חיפוש הפריט בחנות
        Item itemToBuy = null;
        for (Item item : inventory) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                itemToBuy = item;
                break;
            }
        }

        // 2. בדיקה שהפריט נמצא ושיש ממנו במלאי
        if (itemToBuy == null || stock.getOrDefault(itemToBuy.getName(), 0) <= 0) {
            throw new ItemNotFoundException("Item '" + itemName + "' is out of stock or does not exist.");
        }

        // 3. בדיקה שיש לשחקן מספיק זהב
        // (הנחה: לדמות יש גטר לזהב. אם אין, צריך להוסיף ב-Character)
        if (customer.getGold() < itemToBuy.getBuyPrice()) {
            throw new InsufficientGoldException(itemToBuy.getBuyPrice(), customer.getGold());
        }

        // 4. ניסיון הוספה לתיק השחקן
        // חשוב לעשות זאת *לפני* שמורידים כסף, כי הפעולה יכולה להיכשל אם התיק מלא
        customer.addItem(itemToBuy); // פונקציה זו זורקת InventoryFullException אם אין מקום

        // 5. ביצוע העסקה: הורדת כסף ועדכון מלאי
        customer.addGold(-itemToBuy.getBuyPrice());

        int currentStock = stock.get(itemToBuy.getName());
        stock.put(itemToBuy.getName(), currentStock - 1);

        System.out.println("Bought " + itemName + " for " + itemToBuy.getBuyPrice() + " gold.");
        return itemToBuy;
    }

    public int sellItem(Character seller, String itemName)
            throws ItemNotFoundException {

        // 1. חיפוש הפריט בתיק של השחקן (הנחה שיש גישה לרשימה או פונקציית חיפוש)
        ArrayList<Item> playerItems = seller.getInventory(); // נניח שיש גטר כזה
        Item itemToSell = null;

        for (Item item : playerItems) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                itemToSell = item;
                break;
            }
        }

        if (itemToSell == null) {
            throw new ItemNotFoundException("You don't have '" + itemName + "' to sell.");
        }

        // 2. חישוב מחיר מכירה (נניח חצי מחיר)
        int sellPrice = itemToSell.getSellPrice();

        // 3. העברת הפריט מהשחקן לחנות
        // קודם מסירים מהשחקן
        // הערה: כאן אני מניח שיש removeItem, או שאנחנו מסירים מהרשימה ישירות
        playerItems.remove(itemToSell);

        // מוסיפים לחנות
        addItemToShop(itemToSell, 1);

        // 4. נתינת הזהב לשחקן
        seller.addGold(seller.getGold() + sellPrice);

        System.out.println("Sold " + itemName + " for " + sellPrice + " gold.");
        return sellPrice;
    }

    public int getItemStock(String itemName) {
        return stock.getOrDefault(itemName, 0);
    }

    public int getTotalValue() {
        int totalValue = 0;
        for (Item item : inventory) {
            int count = stock.getOrDefault(item.getName(), 0);
            totalValue += (item.getBuyPrice() * count);
        }
        return totalValue;
    }

    // ============================================================
    // דוחות
    // ============================================================

    public HashMap<String, String> getInventoryReport() {
        HashMap<String, String> report = new HashMap<>();

        for (Item item : inventory) {
            int count = stock.getOrDefault(item.getName(), 0);
            String info = "Price: " + item.getBuyPrice() + ", Stock: " + count;
            report.put(item.getName(), info);
        }

        return report;
    }

    public HashMap<String, int[]> getPriceComparison() {
        HashMap<String, int[]> comparison = new HashMap<>();

        for (Item item : inventory) {
            int buyPrice = item.getBuyPrice();
            int sellPrice = item.getSellPrice(); // אותו היגיון כמו ב-sellItem

            int[] prices = {buyPrice, sellPrice};
            comparison.put(item.getName(), prices);
        }

        return comparison;
    }

    // Getters
    public String getName() {
        return name;
    }

    public int getUniqueItemCount() {
        return inventory.size();
    }

    public int getTotalItemCount() {
        int total = 0;
        for (int count : stock.values()) {
            total += count;
        }
        return total;
    }

    @Override
    public String toString() {
        return String.format("Shop: %s | Items: %d unique, %d total",
                name, getUniqueItemCount(), getTotalItemCount());
    }
}