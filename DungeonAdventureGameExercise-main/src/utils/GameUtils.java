package utils;

import model.characters.Character;
import model.items.Item;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * מחלקת עזר עם פונקציות שימושיות למשחק.
 * מימוש מלא באמצעות מחלקות אנונימיות (Anonymous Classes).
 */
public class GameUtils {

    // ============================================================
    // TODO: מיון פריטים (שימוש במחלקות אנונימיות)
    // ============================================================

    /**
     * ממיין רשימת פריטים לפי מחיר קנייה (מהזול ליקר).
     */
    public static void sortItemsByPrice(ArrayList<Item> items) {
        if (items == null) return;

        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item item1, Item item2) {
                // שימוש ב-getBuyPrice() כפי שביקשת
                return Integer.compare(item1.getBuyPrice(), item2.getBuyPrice());
            }
        });
    }

    /**
     * ממיין רשימת פריטים לפי מחיר קנייה (מהיקר לזול).
     */
    public static void sortItemsByPriceDescending(ArrayList<Item> items) {
        if (items == null) return;

        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item item1, Item item2) {
                // סדר הפוך (item2 לפני item1)
                return Integer.compare(item2.getBuyPrice(), item1.getBuyPrice());
            }
        });
    }

    /**
     * ממיין רשימת פריטים לפי נדירות (מהנפוץ לנדיר ביותר).
     */
    public static void sortItemsByRarity(ArrayList<Item> items) {
        if (items == null) return;

        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item item1, Item item2) {
                // Assuming getRarity() returns the Enum (COMMON, RARE, etc.)
                return Integer.compare(item1.getRarity().ordinal(), item2.getRarity().ordinal());
            }
        });
    }

    /**
     * ממיין רשימת פריטים לפי שם (אלפביתי).
     */
    public static void sortItemsByName(ArrayList<Item> items) {
        if (items == null) return;

        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item item1, Item item2) {
                return item1.getName().compareTo(item2.getName());
            }
        });
    }

    /**
     * ממיין רשימת פריטים לפי משקל (מהקל לכבד).
     */
    public static void sortItemsByWeight(ArrayList<Item> items) {
        if (items == null) return;

        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item item1, Item item2) {
                // Assuming getWeight() returns a double or float
                return Double.compare(item1.getWeight(), item2.getWeight());
            }
        });
    }

    // ============================================================
    // TODO: מיון דמויות
    // ============================================================

    /**
     * ממיין רשימת דמויות לפי בריאות נוכחית (מהנמוך לגבוה).
     */
    public static void sortCharactersByHealth(ArrayList<Character> characters) {
        if (characters == null) return;

        characters.sort(new Comparator<Character>() {
            @Override
            public int compare(Character c1, Character c2) {
                // Assuming getCurrentHealth() or getHP()
                return Integer.compare(c1.getCurrentHealth(), c2.getCurrentHealth());
            }
        });
    }

    /**
     * ממיין רשימת דמויות לפי רמה (מהגבוה לנמוך).
     */
    public static void sortCharactersByLevel(ArrayList<Character> characters) {
        if (characters == null) return;

        characters.sort(new Comparator<Character>() {
            @Override
            public int compare(Character c1, Character c2) {
                return Integer.compare(c2.getLevel(), c1.getLevel());
            }
        });
    }

    // ============================================================
    // TODO: סינון (Filtering)
    // ============================================================

    /**
     * ממשק פונקציונלי לסינון פריטים.
     */
    public interface ItemFilter {
        boolean accept(Item item);
    }

    /**
     * מימוש filterItems
     * לולאה שעוברת על הרשימה ובודקת את התנאי ב-filter.
     */
    public static ArrayList<Item> filterItems(ArrayList<Item> items, ItemFilter filter) {
        ArrayList<Item> result = new ArrayList<>();
        if (items == null) return result;

        for (Item item : items) {
            if (filter.accept(item)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * מסנן פריטים שהשחקן יכול לקנות.
     */
    public static ArrayList<Item> filterAffordableItems(ArrayList<Item> items, int playerGold) {
        return filterItems(items, new ItemFilter() {
            @Override
            public boolean accept(Item item) {
                // שימוש ב-getBuyPrice() כאן
                return item.getBuyPrice() <= playerGold;
            }
        });
    }

    /**
     * מסנן פריטים לפי נדירות מינימלית.
     */
    public static ArrayList<Item> filterByRarity(ArrayList<Item> items, Item.ItemRarity minRarity) {
        return filterItems(items, new ItemFilter() {
            @Override
            public boolean accept(Item item) {
                return item.getRarity().ordinal() >= minRarity.ordinal();
            }
        });
    }

    /**
     * מסנן פריטים קלים (עד משקל מסוים).
     */
    public static ArrayList<Item> filterLightItems(ArrayList<Item> items, double maxWeight) {
        return filterItems(items, new ItemFilter() {
            @Override
            public boolean accept(Item item) {
                return item.getWeight() <= maxWeight;
            }
        });
    }

    // ============================================================
    // TODO: פונקציות עזר נוספות
    // ============================================================

    /**
     * מוצא את הפריט ה"טוב ביותר" לפי קריטריון מסוים (Comparator).
     */
    public static Item findBestItem(ArrayList<Item> items, Comparator<Item> comparator) {
        if (items == null || items.isEmpty()) {
            return null;
        }

        Item bestItem = items.get(0);
        for (int i = 1; i < items.size(); i++) {
            Item currentItem = items.get(i);
            // אם currentItem "גדול" יותר מ-bestItem לפי ה-Comparator
            if (comparator.compare(currentItem, bestItem) > 0) {
                bestItem = currentItem;
            }
        }
        return bestItem;
    }

    /**
     * מחשב את המשקל הכולל.
     */
    public static double calculateTotalWeight(ArrayList<Item> items) {
        double total = 0;
        if (items != null) {
            for (Item item : items) {
                total += item.getWeight();
            }
        }
        return total;
    }

    /**
     * מחשב את הערך הכולל של כל הפריטים.
     */
    public static int calculateTotalValue(ArrayList<Item> items) {
        int total = 0;
        if (items != null) {
            for (Item item : items) {
                // שימוש ב-getBuyPrice() (או getSellPrice אם קיים)
                total += item.getBuyPrice();
            }
        }
        return total;
    }
}