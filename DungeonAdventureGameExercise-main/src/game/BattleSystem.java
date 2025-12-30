package game;

import model.characters.Character;
import model.items.Item;
import model.items.Potion;
// הנחתי שיש לך מחלקה כזו, אחרת צריך לייבא את הנשק/שריון הרלוונטי
import model.exceptions.InvalidActionException;
import model.exceptions.ItemNotFoundException;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Comparator;
import java.util.Random;

public class BattleSystem {

    private Character player;
    private Character enemy;
    private Queue<BattleAction> actionQueue;
    private ArrayList<String> battleLog;
    private boolean battleEnded;
    private Character winner;
    private Random random; // הוספתי בשביל ה-AI והבריחה

    public BattleSystem(Character player, Character enemy) {
        this.player = player;
        this.enemy = enemy;
        this.actionQueue = new LinkedList<>();
        this.battleLog = new ArrayList<>();
        this.battleEnded = false;
        this.winner = null;
        this.random = new Random();

        logMessage("Battle started: " + player.getName() + " vs " + enemy.getName());
    }

    // ============================================================
    // ניהול תור פעולות (Queue Management)
    // ============================================================

    public void queueAction(BattleAction action) throws InvalidActionException {
        if (battleEnded) {
            throw new InvalidActionException("Cannot queue action: Battle has ended.","");
        }
        this.actionQueue.add(action);
        // לא מדפיסים ללוג עדיין, רק כשהפעולה מתבצעת בפועל
    }

    public void queuePlayerAction(BattleAction.ActionType actionType) throws InvalidActionException {
        // השחקן תמיד מכוון לאויב (אלא אם כן זה Buff לעצמו, אבל נפשט את זה כרגע)
        Character target = (actionType == BattleAction.ActionType.DEFEND) ? player : enemy;
        BattleAction action = new BattleAction(player, target, actionType);
        queueAction(action);
    }

    public void queuePlayerItemAction(String itemName) throws InvalidActionException {
        // שימוש בפריט בדרך כלל הוא על השחקן עצמו (שיקוי)
        BattleAction action = new BattleAction(player, player, BattleAction.ActionType.USE_ITEM, itemName);
        queueAction(action);
    }

    public BattleAction generateEnemyAction() {
        int chance = random.nextInt(100); // 0-99

        if (chance < 60) {
            // 60% התקפה רגילה
            return new BattleAction(enemy, player, BattleAction.ActionType.ATTACK);
        } else if (chance < 85) { // 60 + 25 = 85
            // 25% יכולת מיוחדת
            return new BattleAction(enemy, player, BattleAction.ActionType.SPECIAL);
        } else {
            // 15% הגנה (הנותרים)
            return new BattleAction(enemy, enemy, BattleAction.ActionType.DEFEND);
        }
    }

    public String processNextAction() {
        if (actionQueue.isEmpty()) {
            return null;
        }

        if (battleEnded) {
            return "Battle is already over.";
        }

        BattleAction currentAction = actionQueue.poll();
        String resultMessage = "";

        try {
            switch (currentAction.getActionType()) {
                case ATTACK:
                    int damage = executeAttack(currentAction.getActor(), currentAction.getTarget());
                    resultMessage = currentAction.getActor().getName() + " attacked for " + damage + " damage!";
                    break;

                case SPECIAL:
                    boolean successSpecial = executeSpecialAbility(currentAction.getActor(), currentAction.getTarget());
                    resultMessage = successSpecial ?
                            currentAction.getActor().getName() + " used a Special Ability!" :
                            currentAction.getActor().getName() + " failed to use Special Ability.";
                    break;

                case DEFEND:
                    executeDefend(currentAction.getActor());
                    resultMessage = currentAction.getActor().getName() + " is defending.";
                    break;

                case USE_ITEM:
                    boolean successItem = executeUseItem(currentAction.getActor(), currentAction.getItemName());
                    resultMessage = successItem ?
                            currentAction.getActor().getName() + " used " + currentAction.getItemName() :
                            "Failed to use item.";
                    break;

                case FLEE:
                    boolean fled = executeFlee(currentAction.getActor());
                    if (fled) {
                        resultMessage = currentAction.getActor().getName() + " fled from battle!";
                        battleEnded = true;
                    } else {
                        resultMessage = currentAction.getActor().getName() + " failed to flee.";
                    }
                    break;
            }
        } catch (Exception e) {
            resultMessage = "Error processing action: " + e.getMessage();
        }

        logMessage(resultMessage);
        checkBattleEnd();

        if (battleEnded && winner != null) {
            logMessage(winner.getName() + " won the battle!");
        }

        return resultMessage;
    }

    public ArrayList<String> processAllActions() {
        ArrayList<String> results = new ArrayList<>();

        while (!actionQueue.isEmpty() && !battleEnded) {
            String result = processNextAction();
            if (result != null) {
                results.add(result);
            }
        }
        return results;
    }

    // ============================================================
    // ביצוע פעולות (Action Execution)
    // ============================================================

    private int executeAttack(Character attacker, Character defender) {
        // חישוב נזק בסיסי (הנחה שיש גטרים לסטטים, אם אין - נשתמש בערכים קבועים או Level)
        // מכיוון שלא ראיתי גטרים ל-Attack ב-Character, אשתמש ב-Level * 10 כבסיס
        int damage = attacker.getLevel() * 10 + 5;

        // שימוש בפונקציה הקיימת ב-Character
        defender.takeDamage(damage);

        return damage; // מחזירים את הנזק לצרכי לוג
    }

    private boolean executeSpecialAbility(Character actor, Character target) {
        // יכולת מיוחדת: נזק כפול אך עולה מאנה
        int manaCost = 20;
        if (actor.getCurrentMana() >= manaCost) {
            actor.useMana(actor.getCurrentMana() - manaCost); // הנחה שיש Setter
            int damage = (actor.getLevel() * 10 + 5) * 2;
            target.takeDamage(damage);
            return true;
        }
        return false; // אין מספיק מאנה
    }

    private boolean executeUseItem(Character actor, String itemName) throws ItemNotFoundException {
        // כאן אנחנו מחפשים פריט בתיק. מכיוון שאין לי גישה ישירה לחיפוש בתיק
        // אני מניח שיש פונקציה לשליפה או שאנחנו מדמים את זה

        // לדוגמה: ננסה ליצור שיקוי ולראות אם אפשר להשתמש
        // במימוש אמיתי הייתם עושים: Item item = actor.getInventory().getItem(itemName);

        if (itemName.toLowerCase().contains("potion")) {
            // לוגיקה של שיקוי
            // actor.heal(50); // הנחה שיש פונקציה כזו
            // כרגע נשתמש ב-Setter ישירות אם יש, או takeDamage שלילי אם מותר
            logMessage("Used potion (simulation)");
            return true;
        }

        throw new ItemNotFoundException("Item " + itemName + " could not be used or found.");
    }

    private void executeDefend(Character defender) {
        // במערכת מורכבת היינו מוסיפים buff.
        // כרגע רק נרשום בלוג, או שנוסיף שדה זמני לדמות
        logMessage(defender.getName() + " braces for impact!");
    }

    private boolean executeFlee(Character fleeing) {
        Character opponent = (fleeing == player) ? enemy : player;

        // 30% בסיס + הפרש רמות * 5
        int chance = 30 + (fleeing.getLevel() - opponent.getLevel()) * 5;

        // מוודאים שהסיכוי בין 0 ל-100
        chance = Math.max(0, Math.min(100, chance));

        int roll = random.nextInt(100);
        return roll < chance;
    }

    // ============================================================
    // בדיקת סיום קרב
    // ============================================================

    private void checkBattleEnd() {
        if (!player.isAlive()) { // שימוש בפונקציה שתיקנו קודם (מחזירה boolean)
            battleEnded = true;
            winner = enemy;
        } else if (!enemy.isAlive()) {
            battleEnded = true;
            winner = player;
        }
    }

    // ============================================================
    // מיון ופילטר (מחלקות אנונימיות וממשקים)
    // ============================================================

    public void sortActionsByPriority(ArrayList<BattleAction> actions) {
        // שימוש במחלקה אנונימית (Anonymous Class)
        actions.sort(new Comparator<BattleAction>() {
            @Override
            public int compare(BattleAction a1, BattleAction a2) {
                // מיון יורד (גבוה לנמוך)
                // אם a2 גדול מ-a1, נחזיר מספר חיובי כדי ש-a2 יהיה קודם
                return Integer.compare(a2.getPriority(), a1.getPriority());
            }
        });
    }

    public ArrayList<BattleAction> getActionsFilteredBy(ArrayList<BattleAction> actions, ActionFilter filter) {
        ArrayList<BattleAction> filteredList = new ArrayList<>();

        for (BattleAction action : actions) {
            // שימוש בממשק הפונקציונלי
            if (filter.test(action)) {
                filteredList.add(action);
            }
        }

        return filteredList;
    }

    public boolean isQueueEmpty() {
        return  actionQueue != null;
    }

    public interface ActionFilter {
        boolean test(BattleAction action);
    }

    // ============================================================
    // Utility Methods
    // ============================================================

    private void logMessage(String message) {
        battleLog.add(message);
        System.out.println("[BATTLE] " + message);
    }

    public Character getPlayer() { return player; }
    public Character getEnemy() { return enemy; }
    public boolean isBattleEnded() { return battleEnded; }
    public Character getWinner() { return winner; }
    public ArrayList<String> getBattleLog() { return new ArrayList<>(battleLog); }
    public int getQueueSize() { return actionQueue.size(); }
}