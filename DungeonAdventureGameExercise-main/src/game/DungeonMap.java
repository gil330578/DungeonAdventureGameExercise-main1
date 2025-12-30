package game;

import model.exceptions.InvalidActionException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * מחלקה המייצגת את מפת המבוך.
 * משתמשת ב-HashMap למיפוי מזהי מיקום לאובייקטי GameLocation.
 */
public class DungeonMap {

    // HashMap ממזהה מיקום לאובייקט המיקום
    private HashMap<String, GameLocation> locations;
    private String currentLocationId;
    private String startLocationId;
    private String bossLocationId;

    public DungeonMap() {
        this.locations = new HashMap<>();
        this.currentLocationId = null;
        this.startLocationId = null;
        this.bossLocationId = null;
    }

    // ============================================================
    // ניהול מפה
    // ============================================================

    public void addLocation(GameLocation location) {
        locations.put(location.getId(), location);

        // אם זה המיקום הראשון שנוסף, או שאין נקודת התחלה מוגדרת
        if (startLocationId == null) {
            startLocationId = location.getId();
            currentLocationId = location.getId();
            location.markAsVisited(); // נקודת ההתחלה תמיד מבוקרת
        }
    }

    public void connectLocations(String locationId1, String locationId2)
            throws InvalidActionException {

        // 1. בדיקה ששני המיקומים קיימים
        if (!locations.containsKey(locationId1) || !locations.containsKey(locationId2)) {
            throw new InvalidActionException("Cannot connect locations: One or both IDs do not exist.","");
        }

        // 2. מניעת חיבור של חדר לעצמו
        if (locationId1.equals(locationId2)) {
            throw new InvalidActionException("Cannot connect a location to itself.","");
        }

        GameLocation loc1 = locations.get(locationId1);
        GameLocation loc2 = locations.get(locationId2);

        // 3. הוספת חיבור דו-כיווני
        loc1.addConnection(locationId2);
        loc2.addConnection(locationId1);
    }

    public GameLocation getLocation(String locationId) {
        return locations.get(locationId);
    }

    public GameLocation getCurrentLocation() {
        if (currentLocationId == null) return null;
        return locations.get(currentLocationId);
    }

    public void moveTo(String locationId) throws InvalidActionException {
        // 1. האם החדר קיים במפה?
        if (!locations.containsKey(locationId)) {
            throw new InvalidActionException("Location " + locationId + " does not exist.","");
        }

        if (currentLocationId == null) {
            throw new InvalidActionException("Start location not set.","");
        }

        GameLocation current = locations.get(currentLocationId);

        // 2. האם החדר שאליו רוצים ללכת מחובר לחדר הנוכחי?
        if (!current.getConnectedLocationIds().contains(locationId)) {
            throw new InvalidActionException("You cannot move there directly from here.","");
        }

        // 3. ביצוע המעבר
        this.currentLocationId = locationId;

        // 4. סימון שהיינו בחדר הזה
        GameLocation nextLocation = locations.get(locationId);
        nextLocation.markAsVisited();

        System.out.println("Moved to: " + nextLocation.getName());
    }

    public ArrayList<GameLocation> getAccessibleLocations() {
        ArrayList<GameLocation> accessible = new ArrayList<>();

        if (currentLocationId != null) {
            GameLocation current = locations.get(currentLocationId);
            // ממירים את רשימת ה-IDs לרשימה של אובייקטים
            for (String neighborId : current.getConnectedLocationIds()) {
                GameLocation loc = locations.get(neighborId);
                if (loc != null) {
                    accessible.add(loc);
                }
            }
        }
        return accessible;
    }

    public ArrayList<GameLocation> getVisitedLocations() {
        ArrayList<GameLocation> visited = new ArrayList<>();
        for (GameLocation loc : locations.values()) {
            if (loc.isVisited()) {
                visited.add(loc);
            }
        }
        return visited;
    }

    public ArrayList<GameLocation> getUnvisitedLocations() {
        ArrayList<GameLocation> unvisited = new ArrayList<>();
        for (GameLocation loc : locations.values()) {
            if (!loc.isVisited()) {
                unvisited.add(loc);
            }
        }
        return unvisited;
    }

    public HashMap<Integer, ArrayList<GameLocation>> getLocationsByDangerLevel() {
        HashMap<Integer, ArrayList<GameLocation>> dangerMap = new HashMap<>();

        for (GameLocation loc : locations.values()) {
            int danger = loc.getDangerLevel();

            // אם הרשימה לרמה הזו לא קיימת עדיין, יוצרים אותה
            dangerMap.putIfAbsent(danger, new ArrayList<>());

            // מוסיפים את המיקום לרשימה המתאימה
            dangerMap.get(danger).add(loc);
        }

        return dangerMap;
    }

    public double getExplorationProgress() {
        if (locations.isEmpty()) {
            return 0.0;
        }

        int visitedCount = getVisitedLocations().size();
        // המרה ל-double כדי לקבל תוצאה עשרונית (למשל 0.5) ולא 0
        return (double) visitedCount / locations.size();
    }

    // Setters for special locations
    public void setStartLocation(String locationId) {
        this.startLocationId = locationId;
        this.currentLocationId = locationId; // כשמגדירים התחלה, גם ממקמים את השחקן שם
        if (locations.containsKey(locationId)) {
            locations.get(locationId).markAsVisited();
        }
    }

    public void setBossLocation(String locationId) {
        this.bossLocationId = locationId;
        if (locations.containsKey(locationId)) {
            locations.get(locationId).setHasMaster(true);
        }
    }

    // Getters
    public String getCurrentLocationId() {
        return currentLocationId;
    }

    public String getStartLocationId() {
        return startLocationId;
    }

    public String getBossLocationId() {
        return bossLocationId;
    }

    public int getTotalLocations() {
        return locations.size();
    }

    public HashMap<String, GameLocation> getAllLocations() {
        return new HashMap<>(locations);
    }
}