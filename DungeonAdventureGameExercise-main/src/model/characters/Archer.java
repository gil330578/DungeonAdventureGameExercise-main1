package model.characters;

import model.exceptions.InvalidActionException;

import java.util.Random;

/**
 * מחלקה המייצגת קשת במשחק.
 * יורשת מ-Character.
 * הקשת מתמחה בהתקפות מרחוק ובסיכוי לפגיעה קריטית.
 */
public class Archer extends Character {
    
    private double criticalChance;
    private double criticalMultiplier;
    private int arrows;
    private static final int MAX_ARROWS = 30;
    private static final int MULTISHOT_ARROW_COST = 3;
    
    public Archer(String name) {
        // קשת: חיים בינוניים, מאנה בינונית, כוח בינוני, הגנה נמוכה
        super(name, 100, 80, 12, 5);
        this.criticalChance = 0.15; // 15% סיכוי לקריטי
        this.criticalMultiplier = 2.0; // נזק כפול בקריטי
        this.arrows = MAX_ARROWS;
    }
    
    // ============================================================
    // TODO: מימוש מתודות אבסטרקטיות
    // ============================================================
    
    /**
     * TODO: מימוש onLevelUp
     * כאשר קשת עולה רמה:
     * - maxHealth עולה ב-12
     * - maxMana עולה ב-10
     * - baseStrength עולה ב-2
     * - baseDefense עולה ב-1
     * - criticalChance עולה ב-0.02 (מקסימום 0.5)
     * - arrows מתמלאים למקסימום
     * - currentHealth ו-currentMana מתמלאים למקסימום
     */
    @Override
    protected void onLevelUp() {
        // TODO: Implement this method
        maxHealth += 12;
        maxMana += 10;
        baseStrength += 2;
        baseDefense++;
        criticalChance += 0.02;
        arrows = MAX_ARROWS;
        currentHealth = maxHealth;

    }
    
    /**
     * TODO: מימוש calculateAttackDamage
     * נזק קשת = baseStrength + נזק נשק (אם יש)
     * יש סיכוי של criticalChance לפגיעה קריטית (נזק * criticalMultiplier)
     * השתמש ב-Math.random() לקביעת קריטי
     * 
     * @return נזק ההתקפה (עם או בלי קריטי)
     */
    @Override
    public int calculateAttackDamage() {
        int totalDamage = 0;
        if (equippedWeapon != null) {
            totalDamage = equippedWeapon.calculateDamage();
        } else {
            totalDamage = baseStrength;
        }
        if (Math.random() < this.criticalChance) {
            System.out.println("Critical Hit!");
            totalDamage *= 2; // Critical hits usually deal double damage
        }

        return totalDamage;
    }
    
    /**
     * TODO: מימוש useSpecialAbility - Multishot
     * יכולת מיוחדת: ירי מרובה
     * - עולה MULTISHOT_ARROW_COST חיצים
     * - יורה 3 חיצים, כל אחד גורם 70% מנזק רגיל
     * - כל חץ יכול להיות קריטי בנפרד
     * - מחזיר true אם הצליח, false אם אין מספיק חיצים
     * 
     * @param target היריב
     * @return true אם היכולת בוצעה
     */
    @Override
    public boolean useSpecialAbility(Character target)throws InvalidActionException {
        Random rnd = new Random();
        if (MULTISHOT_ARROW_COST > getArrows())
        {
            throw new InvalidActionException("lack of arrows","need more arrows");
        }
        for (int i = 0; i < 3; i++) {
            target.takeDamage(calculateAttackDamage());
            arrows--;
        }
        return true;
    }
    
    // ============================================================
    // TODO: מתודות ייחודיות לקשת
    // ============================================================
    
    /**
     * TODO: מימוש shootArrow
     * יורה חץ בודד ביריב.
     * - עולה חץ אחד
     * - נזק רגיל עם סיכוי לקריטי
     * 
     * @param target היריב
     * @return הנזק שנגרם, או -1 אם אין חיצים
     */
    public int shootArrow(Character target) {
        if (arrows < 1){
            return -1;
        }
        int damage = calculateAttackDamage();
        target.takeDamage(damage);
        arrows--;
        return damage;
    }
    
    /**
     * TODO: מימוש refillArrows
     * ממלא חיצים בחזרה למקסימום.
     * עולה 5 זהב לכל חץ שחסר.
     * 
     * @return true אם המילוי הצליח, false אם אין מספיק זהב
     */
    public boolean refillArrows() throws InvalidActionException{
        if (arrows >= MAX_ARROWS){
            throw new InvalidActionException("arrow is full","arrow is full");
        }
        int cost = MAX_ARROWS - arrows;
        arrows = MAX_ARROWS;
        gold -= 5 * cost;
        return true;
    }
    
    /**
     * TODO: מימוש evasiveManeuver
     * תמרון התחמקות - סיכוי להתחמק מהתקפה.
     * סיכוי ההתחמקות = criticalChance * 1.5
     * עולה 15 מאנה
     * 
     * @return true אם ההתחמקות הצליחה
     */
    public boolean evasiveManeuver()throws InvalidActionException {
        // TODO: Implement this method
        if (currentMana < 15){
            throw new InvalidActionException("Mana insufficient","Not enough mana");
        }
        useMana(15);
        return Math.random() > criticalChance * 1.5;
    }
    
    // Getters
    public double getCriticalChance() {
        return criticalChance;
    }
    
    public double getCriticalMultiplier() {
        return criticalMultiplier;
    }
    
    public int getArrows() {
        return arrows;
    }
    
    public int getMaxArrows() {
        return MAX_ARROWS;
    }
    
    @Override
    public String toString() {
        return "Archer: " + super.toString() + 
               String.format(" | Arrows: %d/%d | Crit: %.0f%%", 
                   arrows, MAX_ARROWS, criticalChance * 100);
    }
}
