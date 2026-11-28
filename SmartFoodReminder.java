package smartfood;

import java.util.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.logging.*;

/*
 * ============================================================
 *  SMART FOOD REMINDER SYSTEM FOR REFRIGERATOR
 *  A software-based food management app (Fruits & Vegetables)
 * ============================================================
 *  Modules : Dashboard, Food Inventory, Reminders, Use First,
 *            Recipes, Shopping List, Reports & Analytics, Settings
 *
 *  Concepts used (marked in comments below):
 *   3.1 ENCAPSULATION      3.2 INHERITANCE      3.3 POLYMORPHISM
 *   3.4 INTERFACE          3.5 EXCEPTION HANDLING
 *   3.6 EVENT HANDLING     3.7 FILE I/O         3.8 STRING HANDLING
 *   3.9 COLLECTIONS        3.10 LOGGING         3.11 THREADING
 *
 *  NOTE: Reminders use only the dates you enter. This app cannot
 *        tell whether food is actually fresh or safe to eat.
 * ============================================================
 */

// ============================================================
// 3.5 EXCEPTION HANDLING - Custom exception
// ============================================================
class FoodException extends Exception {
    FoodException(String msg) {
        super(msg);
    }
}

// ============================================================
// 3.2 INHERITANCE + 3.1 ENCAPSULATION
// Abstract parent class for every food item kept in the fridge
// ============================================================
abstract class FoodItem {

    // 3.1 ENCAPSULATION - private fields, accessed via getters/setters
    private static int counter = 1;

    private int id;
    private String name;
    private double quantity;
    private String unit;
    private LocalDate addedDate;
    private LocalDate reminderDate;
    private String note;
    private boolean used;
    private boolean reminderCompleted;

    FoodItem(String name, double quantity, String unit,
             LocalDate addedDate, LocalDate reminderDate, String note) {
        this.id = counter++;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.addedDate = addedDate;
        this.reminderDate = reminderDate;
        this.note = note;
    }

    // ----- Getters -----
    public int getId() { return id; }
    public String getName() { return name; }
    public double getQuantity() { return quantity; }
    public String getUnit() { return unit; }
    public LocalDate getAddedDate() { return addedDate; }
    public LocalDate getReminderDate() { return reminderDate; }
    public String getNote() { return note; }
    public boolean isUsed() { return used; }
    public boolean isReminderCompleted() { return reminderCompleted; }

    // ----- Setters with validation -----
    public void setQuantity(double quantity) throws FoodException {
        if (quantity < 0) {
            throw new FoodException("Quantity cannot be negative!");
        }
        this.quantity = quantity;
    }

    public void setReminderDate(LocalDate date) { this.reminderDate = date; }
    public void setNote(String note) { this.note = note; }
    public void setUsed(boolean used) { this.used = used; }
    public void setReminderCompleted(boolean c) { this.reminderCompleted = c; }

    public static void resetCounter() { counter = 1; }

    // Days left until reminder date (negative = date passed)
    public long daysLeft() {
        return ChronoUnit.DAYS.between(LocalDate.now(), reminderDate);
    }

    // 3.8 STRING HANDLING - build a readable status label
    public String getStatus(int remindBeforeDays) {
        long d = daysLeft();
        if (d < 0) return "Reminder date passed " + Math.abs(d) + "d ago";
        if (d == 0) return "Due today";
        if (d <= remindBeforeDays) return d + " day(s) to reminder date";
        return d + " days to go";
    }

    // 3.8 STRING HANDLING - remove trailing ".0" from quantity
    public String getQuantityText() {
        String q = (quantity == Math.floor(quantity))
                ? String.valueOf((long) quantity)
                : String.valueOf(quantity);
        return q + " " + unit;
    }

    // Abstract methods -> overridden in child classes (Polymorphism)
    abstract String getCategory();

    abstract String getStorageTip();

    // 3.3 POLYMORPHISM - common display, child adds its own tip
    void display(int remindBeforeDays) {
        System.out.printf("[%d] %-10s | %-9s | %-8s | Added: %s | Reminder: %s | %s%n",
                id, name, getCategory(), getQuantityText(),
                addedDate, reminderDate, getStatus(remindBeforeDays));
        if (note != null && !note.isEmpty()) {
            System.out.println("     Note: " + note);
        }
    }

    // 3.7 FILE I/O + 3.8 STRING HANDLING - convert object to one CSV line
    String toFileString() {
        return String.join("|",
                getCategory(), name, String.valueOf(quantity), unit,
                addedDate.toString(), reminderDate.toString(),
                (note == null ? "" : note.replace("|", "/")),
                String.valueOf(used), String.valueOf(reminderCompleted));
    }
}

// ============================================================
// 3.2 INHERITANCE - Fruit is a FoodItem
// ============================================================
class Fruit extends FoodItem {

    Fruit(String name, double qty, String unit,
          LocalDate added, LocalDate reminder, String note) {
        super(name, qty, unit, added, reminder, note);
    }

    // 3.3 POLYMORPHISM (Overriding)
    @Override
    String getCategory() {
        return "Fruit";
    }

    @Override
    String getStorageTip() {
        return "Keep fruits in the crisper drawer, away from vegetables.";
    }
}

// ============================================================
// 3.2 INHERITANCE - Vegetable is a FoodItem
// ============================================================
class Vegetable extends FoodItem {

    Vegetable(String name, double qty, String unit,
              LocalDate added, LocalDate reminder, String note) {
        super(name, qty, unit, added, reminder, note);
    }

    // 3.3 POLYMORPHISM (Overriding)
    @Override
    String getCategory() {
        return "Vegetable";
    }

    @Override
    String getStorageTip() {
        return "Wrap leafy vegetables in paper towel to absorb moisture.";
    }
}

// ============================================================
// Shopping list item
// ============================================================
class ShoppingItem {
    // 3.1 ENCAPSULATION
    private String name;
    private String quantity;
    private boolean purchased;

    ShoppingItem(String name, String quantity) {
        this.name = name;
        this.quantity = quantity;
    }

    public String getName() { return name; }
    public String getQuantity() { return quantity; }
    public boolean isPurchased() { return purchased; }
    public void setPurchased(boolean p) { this.purchased = p; }

    String toFileString() {
        return name + "|" + quantity + "|" + purchased;
    }
}

// ============================================================
// Recipe class - suggestions built from inventory
// ============================================================
class Recipe {
    private String name;
    private List<String> ingredients;
    private String steps;

    Recipe(String name, String steps, String... ingredients) {
        this.name = name;
        this.steps = steps;
        this.ingredients = Arrays.asList(ingredients);
    }

    public String getName() { return name; }
    public List<String> getIngredients() { return ingredients; }
    public String getSteps() { return steps; }
}

// ============================================================
// User settings (Profile + notification preferences)
// ============================================================
class Settings {
    // 3.1 ENCAPSULATION
    private String userName = "Demo User";
    private String email = "demo@foodreminder.app";
    private int remindBeforeDays = 3;
    private boolean notificationsOn = true;

    public String getUserName() { return userName; }
    public String getEmail() { return email; }
    public int getRemindBeforeDays() { return remindBeforeDays; }
    public boolean isNotificationsOn() { return notificationsOn; }

    public void setUserName(String n) { this.userName = n; }
    public void setNotificationsOn(boolean on) { this.notificationsOn = on; }

    public void setRemindBeforeDays(int d) throws FoodException {
        if (d < 0 || d > 30) {
            throw new FoodException("Reminder days must be between 0 and 30!");
        }
        this.remindBeforeDays = d;
    }
}

// ============================================================
// 3.4 INTERFACE - contract for the food management service
// ============================================================
interface FoodManageable {

    void addFood(String category, String name, double qty, String unit,
                 LocalDate reminderDate, String note) throws FoodException;

    void markUsed(int id) throws FoodException;

    void deleteFood(int id) throws FoodException;

    List<FoodItem> getUseFirstList();
}

// ============================================================
// 3.6 EVENT HANDLING - Listener interface + event object
// Whenever something happens (add, use, delete, reminder...)
// an event is fired and every registered listener reacts.
// ============================================================
class FoodEvent {
    private String type;
    private FoodItem item;

    FoodEvent(String type, FoodItem item) {
        this.type = type;
        this.item = item;
    }

    public String getType() { return type; }
    public FoodItem getItem() { return item; }
}

interface FoodEventListener {
    void onFoodEvent(FoodEvent event);
}

// Listener 1: prints notification on screen
class NotificationListener implements FoodEventListener {
    private Settings settings;

    NotificationListener(Settings settings) {
        this.settings = settings;
    }

    @Override
    public void onFoodEvent(FoodEvent e) {
        if (!settings.isNotificationsOn()) return;
        String name = (e.getItem() == null) ? "" : e.getItem().getName();
        switch (e.getType()) {
            case "ADDED":
                System.out.println("[Notification] " + name + " added to fridge.");
                break;
            case "USED":
                System.out.println("[Notification] " + name + " marked as used. Good job!");
                break;
            case "DELETED":
                System.out.println("[Notification] " + name + " removed from fridge.");
                break;
            case "REMINDER":
                System.out.println("[Reminder] Don't forget your " + name + " -> "
                        + e.getItem().getStatus(settings.getRemindBeforeDays()));
                break;
            case "REMINDER_COMPLETED":
                System.out.println("[Notification] Reminder for " + name + " completed.");
                break;
            default:
                System.out.println("[Notification] " + e.getType());
        }
    }
}

// Listener 2: writes every event to the log
class LogListener implements FoodEventListener {
    private Logger logger;

    LogListener(Logger logger) {
        this.logger = logger;
    }

    @Override
    public void onFoodEvent(FoodEvent e) {
        String name = (e.getItem() == null) ? "-" : e.getItem().getName();
        logger.info("Event: " + e.getType() + " -> " + name);
    }
}

// ============================================================
// 3.11 THREADING - background thread checks reminders on start
// ============================================================
class ReminderThread extends Thread {
    private FoodService service;

    ReminderThread(FoodService service) {
        this.service = service;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(300); // small delay, simulates background check
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        service.checkReminders();
    }
}

// ============================================================
// 3.9 COLLECTIONS + 3.10 LOGGING + 3.7 FILE I/O
// Main service class implementing the interface
// ============================================================
class FoodService implements FoodManageable {

    // 3.9 COLLECTIONS
    private ArrayList<FoodItem> inventory = new ArrayList<>();
    private ArrayList<ShoppingItem> shoppingList = new ArrayList<>();
    private ArrayList<Recipe> recipes = new ArrayList<>();
    private List<FoodEventListener> listeners = new ArrayList<>();
    private HashMap<String, Integer> stats = new HashMap<>();

    private Settings settings = new Settings();

    // 3.10 LOGGING
    private Logger logger = Logger.getLogger("FoodLogger");

    private static final String FOOD_FILE = "food_data.txt";
    private static final String SHOP_FILE = "shopping_list.txt";
    private static final String LOG_FILE = "food_app.log";

    FoodService() {
        setupLogger();
        loadRecipes();

        // 3.6 EVENT HANDLING - register listeners
        addListener(new NotificationListener(settings));
        addListener(new LogListener(logger));

        // 3.7 FILE I/O - load saved data, otherwise sample data
        if (!loadFromFile()) {
            loadSampleData();
        }
        stats.putIfAbsent("used", 0);
        stats.putIfAbsent("remindersCompleted", 0);
    }

    public Settings getSettings() { return settings; }

    // ---------------- LOGGING SETUP ----------------
    private void setupLogger() {
        try {
            logger.setUseParentHandlers(false); // keep console clean
            FileHandler fh = new FileHandler(LOG_FILE, true);
            fh.setFormatter(new SimpleFormatter());
            logger.addHandler(fh);
            logger.setLevel(Level.INFO);
        } catch (IOException e) {
            System.out.println("Logger error: " + e.getMessage());
        }
    }

    // ---------------- EVENT HANDLING ----------------
    void addListener(FoodEventListener l) {
        listeners.add(l);
    }

    private void fireEvent(String type, FoodItem item) {
        FoodEvent event = new FoodEvent(type, item);
        for (FoodEventListener l : listeners) {
            l.onFoodEvent(event);
        }
    }

    // ---------------- SAMPLE DATA ----------------
    void loadSampleData() {
        inventory.clear();
        shoppingList.clear();
        FoodItem.resetCounter();
        LocalDate t = LocalDate.now();

        inventory.add(new Vegetable("Spinach", 2, "pack", t.minusDays(21), t.minusDays(12), "Check leaves"));
        inventory.add(new Vegetable("Tomato", 6, "pcs", t.minusDays(14), t.minusDays(10), ""));
        inventory.add(new Vegetable("Onion", 1, "kg", t.minusDays(17), t.minusDays(1), ""));
        inventory.add(new Vegetable("Potato", 2, "kg", t.minusDays(16), t.plusDays(1), ""));
        inventory.add(new Vegetable("Carrot", 500, "g", t.minusDays(2), t.plusDays(2), ""));
        inventory.add(new Vegetable("Capsicum", 3, "pcs", t.minusDays(1), t.plusDays(6), ""));
        inventory.add(new Fruit("Banana", 6, "pcs", t.minusDays(13), t.minusDays(7), ""));
        inventory.add(new Fruit("Apple", 4, "pcs", t.minusDays(3), t.plusDays(10), ""));
        inventory.add(new Fruit("Grapes", 500, "g", t.minusDays(2), t.plusDays(3), "Wash before eating"));
        inventory.add(new Fruit("Mango", 3, "pcs", t, t.plusDays(5), ""));

        shoppingList.add(new ShoppingItem("Cucumber", "4 pcs"));
        shoppingList.add(new ShoppingItem("Orange", "1 kg"));
        shoppingList.get(0).setPurchased(true);

        stats.put("used", 0);
        stats.put("remindersCompleted", 0);
        logger.info("Sample data loaded");
    }

    // ---------------- RECIPES (fruit & veg only) ----------------
    private void loadRecipes() {
        recipes.add(new Recipe("Palak Curry", "Puree blanched spinach, fry onion-tomato masala, mix and simmer.",
                "spinach", "onion", "tomato"));
        recipes.add(new Recipe("Aloo Tomato Curry", "Saute onion, add tomato and spices, add cubed potato, simmer 20 min.",
                "potato", "tomato", "onion"));
        recipes.add(new Recipe("Potato Fry", "Slice potato and onion, shallow-fry with spices until golden.",
                "potato", "onion"));
        recipes.add(new Recipe("Carrot Capsicum Stir Fry", "Slice carrot and capsicum, stir-fry 5 min with salt & pepper.",
                "carrot", "capsicum"));
        recipes.add(new Recipe("Mixed Veg Sabzi", "Chop all vegetables, cook with spices until soft.",
                "potato", "carrot", "capsicum", "onion"));
        recipes.add(new Recipe("Fruit Salad", "Chop fruits, mix in a bowl, add lemon and chaat masala.",
                "apple", "banana", "grapes"));
        recipes.add(new Recipe("Banana Smoothie", "Blend banana with a little water/ice until smooth.",
                "banana"));
        recipes.add(new Recipe("Mango Juice", "Peel mango, blend with water and a pinch of sugar.",
                "mango"));
        recipes.add(new Recipe("Tomato Onion Chutney", "Fry onion and tomato, grind with salt and chilli.",
                "tomato", "onion"));
    }

    // ============================================================
    // 3.4 INTERFACE METHOD IMPLEMENTATIONS
    // ============================================================

    // 3.5 EXCEPTION HANDLING + 3.8 STRING HANDLING
    @Override
    public void addFood(String category, String name, double qty, String unit,
                        LocalDate reminderDate, String note) throws FoodException {

        name = StringUtil.capitalize(name);
        if (name.isEmpty()) {
            throw new FoodException("Food name cannot be empty!");
        }
        if (!name.matches("[A-Za-z ]+")) {
            throw new FoodException("Food name must contain letters only!");
        }
        if (qty <= 0) {
            throw new FoodException("Quantity must be greater than 0!");
        }
        if (reminderDate.isBefore(LocalDate.now())) {
            throw new FoodException("Reminder date cannot be in the past!");
        }

        FoodItem item;
        // 3.3 POLYMORPHISM - parent reference, child object
        if (category.equalsIgnoreCase("fruit")) {
            item = new Fruit(name, qty, unit, LocalDate.now(), reminderDate, note);
        } else if (category.equalsIgnoreCase("vegetable")) {
            item = new Vegetable(name, qty, unit, LocalDate.now(), reminderDate, note);
        } else {
            throw new FoodException("Only Fruits and Vegetables are allowed!");
        }

        inventory.add(item);
        System.out.println("Tip: " + item.getStorageTip()); // polymorphic call
        fireEvent("ADDED", item);
        saveToFile();
    }

    // 3.3 POLYMORPHISM (Overloading) - add with default unit "pcs"
    public void addFood(String category, String name, double qty,
                        LocalDate reminderDate) throws FoodException {
        addFood(category, name, qty, "pcs", reminderDate, "");
    }

    @Override
    public void markUsed(int id) throws FoodException {
        FoodItem item = findById(id);
        item.setUsed(true);
        inventory.remove(item);
        stats.merge("used", 1, Integer::sum);
        fireEvent("USED", item);
        saveToFile();
    }

    @Override
    public void deleteFood(int id) throws FoodException {
        FoodItem item = findById(id);
        inventory.remove(item);
        fireEvent("DELETED", item);
        saveToFile();
    }

    // Use First: sort by reminder date (earliest first)
    @Override
    public List<FoodItem> getUseFirstList() {
        List<FoodItem> list = new ArrayList<>(inventory);
        list.sort(Comparator.comparing(FoodItem::getReminderDate));
        return list;
    }

    // ============================================================
    // HELPER METHODS
    // ============================================================
    FoodItem findById(int id) throws FoodException {
        for (FoodItem f : inventory) {
            if (f.getId() == id) return f;
        }
        throw new FoodException("Food ID " + id + " not found!");
    }

    void changeQuantity(int id, double change) throws FoodException {
        FoodItem item = findById(id);
        double newQty = item.getQuantity() + change;
        item.setQuantity(newQty);
        if (newQty == 0) {
            System.out.println(item.getName() + " quantity is 0. Marking as used.");
            markUsed(id);
            return;
        }
        logger.info("Quantity changed: " + item.getName() + " -> " + newQty);
        saveToFile();
    }

    void editFood(int id, LocalDate newDate, String newNote) throws FoodException {
        FoodItem item = findById(id);
        if (newDate != null) {
            item.setReminderDate(newDate);
            item.setReminderCompleted(false);
        }
        if (newNote != null) item.setNote(newNote);
        logger.info("Food edited: " + item.getName());
        saveToFile();
    }

    // Items that need a reminder: overdue, due today, or within N days
    List<FoodItem> getPendingReminders() {
        List<FoodItem> list = new ArrayList<>();
        for (FoodItem f : getUseFirstList()) {
            if (!f.isReminderCompleted() && f.daysLeft() <= settings.getRemindBeforeDays()) {
                list.add(f);
            }
        }
        return list;
    }

    void checkReminders() {
        List<FoodItem> pending = getPendingReminders();
        if (pending.isEmpty()) return;
        System.out.println("\n*** You have " + pending.size() + " reminder(s) ***");
        for (FoodItem f : pending) {
            fireEvent("REMINDER", f);
        }
    }

    // ============================================================
    // MODULE 1: DASHBOARD
    // ============================================================
    void showDashboard() {
        System.out.println("\n========== DASHBOARD ==========");
        System.out.println("Hello, " + settings.getUserName().split(" ")[0] + "! Here is your fridge at a glance.");
        System.out.println("(Reminders use only the dates you enter.)");

        long shoppingPending = shoppingList.stream().filter(s -> !s.isPurchased()).count();

        System.out.println("Total food items        : " + inventory.size());
        System.out.println("Approaching reminders   : " + getPendingReminders().size());
        System.out.println("Marked as used          : " + stats.get("used"));
        System.out.println("Shopping-list items     : " + shoppingPending);

        System.out.println("\n-- Use First (top 5) --");
        List<FoodItem> uf = getUseFirstList();
        for (int i = 0; i < Math.min(5, uf.size()); i++) {
            FoodItem f = uf.get(i);
            System.out.printf("  %-10s %-8s %s  [%s]%n", f.getName(), f.getQuantityText(),
                    f.getReminderDate(), f.getStatus(settings.getRemindBeforeDays()));
        }

        System.out.println("\n-- Food by category --");
        for (Map.Entry<String, Integer> e : getCategoryCount().entrySet()) {
            System.out.println("  " + e.getKey() + " : " + e.getValue());
        }

        System.out.println("\n-- Recently added --");
        List<FoodItem> recent = new ArrayList<>(inventory);
        recent.sort(Comparator.comparing(FoodItem::getAddedDate).reversed());
        for (int i = 0; i < Math.min(3, recent.size()); i++) {
            System.out.println("  " + recent.get(i).getName() + "  " + recent.get(i).getAddedDate());
        }
    }

    // ============================================================
    // MODULE 2: FOOD INVENTORY
    // ============================================================
    void viewInventory(String filterCategory) {
        System.out.println("\n========== FOOD INVENTORY ==========");
        boolean found = false;
        for (FoodItem f : inventory) {
            if (filterCategory.equalsIgnoreCase("all")
                    || f.getCategory().equalsIgnoreCase(filterCategory)) {
                f.display(settings.getRemindBeforeDays()); // polymorphic call
                found = true;
            }
        }
        if (!found) System.out.println("No food items found.");
    }

    // 3.8 STRING HANDLING - case-insensitive partial search
    void searchFood(String keyword) {
        String key = keyword.trim().toLowerCase();
        System.out.println("\nSearch results for \"" + key + "\":");
        boolean found = false;
        for (FoodItem f : inventory) {
            if (f.getName().toLowerCase().contains(key)) {
                f.display(settings.getRemindBeforeDays());
                found = true;
            }
        }
        if (!found) System.out.println("No match found.");
    }

    // ============================================================
    // MODULE 3: REMINDERS
    // ============================================================
    void viewReminders() {
        System.out.println("\n========== REMINDERS ==========");
        System.out.println("You are reminded " + settings.getRemindBeforeDays()
                + " day(s) before each reminder date.");
        List<FoodItem> list = getPendingReminders();
        if (list.isEmpty()) {
            System.out.println("No pending reminders. Your fridge is in good shape!");
            return;
        }
        for (FoodItem f : list) {
            String msg = f.daysLeft() < 0 ? "reminder date has passed"
                    : "reminder date " + f.getReminderDate();
            System.out.printf("[%d] %-10s - %-28s [%s]%n", f.getId(), f.getName(), msg,
                    f.getStatus(settings.getRemindBeforeDays()));
        }
    }

    void completeReminder(int id) throws FoodException {
        FoodItem item = findById(id);
        if (item.isReminderCompleted()) {
            throw new FoodException("Reminder already completed!");
        }
        item.setReminderCompleted(true);
        stats.merge("remindersCompleted", 1, Integer::sum);
        fireEvent("REMINDER_COMPLETED", item);
        saveToFile();
    }

    // ============================================================
    // MODULE 4: USE FIRST (grouped: Overdue / Due today / Approaching)
    // ============================================================
    void viewUseFirst() {
        System.out.println("\n========== USE FIRST ==========");
        // 3.9 COLLECTIONS - LinkedHashMap keeps group order
        Map<String, List<FoodItem>> groups = new LinkedHashMap<>();
        groups.put("Overdue reminder dates", new ArrayList<>());
        groups.put("Due today", new ArrayList<>());
        groups.put("Approaching", new ArrayList<>());

        for (FoodItem f : getUseFirstList()) {
            long d = f.daysLeft();
            if (d < 0) groups.get("Overdue reminder dates").add(f);
            else if (d == 0) groups.get("Due today").add(f);
            else if (d <= settings.getRemindBeforeDays()) groups.get("Approaching").add(f);
        }

        for (Map.Entry<String, List<FoodItem>> e : groups.entrySet()) {
            System.out.println("\n" + e.getKey() + " (" + e.getValue().size() + ")");
            if (e.getValue().isEmpty()) System.out.println("  None");
            for (FoodItem f : e.getValue()) {
                f.display(settings.getRemindBeforeDays());
            }
        }
    }

    // ============================================================
    // MODULE 5: RECIPES - recipes using soon-to-expire items first
    // ============================================================
    void viewRecipes() {
        System.out.println("\n========== RECIPE IDEAS ==========");
        System.out.println("Suggestions from your inventory. Recipes using items near their reminder date come first.");

        // 3.9 COLLECTIONS - HashMap name -> item for quick lookup
        Map<String, FoodItem> stock = new HashMap<>();
        for (FoodItem f : inventory) {
            stock.put(f.getName().toLowerCase(), f);
        }

        // Score each recipe: how many "use soon" ingredients it has
        List<Recipe> possible = new ArrayList<>();
        Map<Recipe, Integer> urgency = new HashMap<>();
        for (Recipe r : recipes) {
            int have = 0, soon = 0;
            for (String ing : r.getIngredients()) {
                FoodItem f = stock.get(ing);
                if (f != null) {
                    have++;
                    if (f.daysLeft() <= settings.getRemindBeforeDays()) soon++;
                }
            }
            if (have > 0) {
                possible.add(r);
                urgency.put(r, soon * 10 + have);
            }
        }
        possible.sort((a, b) -> urgency.get(b) - urgency.get(a));

        if (possible.isEmpty()) {
            System.out.println("Add some fruits or vegetables to get recipe ideas.");
            return;
        }

        for (Recipe r : possible) {
            List<String> have = new ArrayList<>();
            List<String> missing = new ArrayList<>();
            boolean useSoon = false;
            for (String ing : r.getIngredients()) {
                FoodItem f = stock.get(ing);
                if (f != null) {
                    have.add(ing);
                    if (f.daysLeft() <= settings.getRemindBeforeDays()) useSoon = true;
                } else {
                    missing.add(ing);
                }
            }
            System.out.println("\n" + r.getName() + (useSoon ? "  [Use soon]" : ""));
            System.out.println("  You have : " + String.join(", ", have));
            System.out.println("  Missing  : " + (missing.isEmpty() ? "Nothing missing!" : String.join(", ", missing)));
            System.out.println("  Steps    : " + r.getSteps());
        }
    }

    // ============================================================
    // MODULE 6: SHOPPING LIST
    // ============================================================
    void addShoppingItem(String name, String qty) throws FoodException {
        name = StringUtil.capitalize(name);
        if (name.isEmpty()) throw new FoodException("Item name cannot be empty!");
        for (ShoppingItem s : shoppingList) {
            if (s.getName().equalsIgnoreCase(name) && !s.isPurchased()) {
                throw new FoodException(name + " is already in the shopping list!");
            }
        }
        shoppingList.add(new ShoppingItem(name, qty.trim().isEmpty() ? "1" : qty.trim()));
        logger.info("Shopping item added: " + name);
        saveShoppingList();
        System.out.println(name + " added to shopping list.");
    }

    void viewShoppingList() {
        System.out.println("\n========== SHOPPING LIST ==========");
        if (shoppingList.isEmpty()) {
            System.out.println("Shopping list is empty.");
            return;
        }
        for (int i = 0; i < shoppingList.size(); i++) {
            ShoppingItem s = shoppingList.get(i);
            System.out.println((i + 1) + ". [" + (s.isPurchased() ? "X" : " ") + "] "
                    + s.getName() + " - " + s.getQuantity()
                    + (s.isPurchased() ? "  (purchased)" : ""));
        }
    }

    void togglePurchased(int index) throws FoodException {
        if (index < 1 || index > shoppingList.size()) {
            throw new FoodException("Invalid item number!");
        }
        ShoppingItem s = shoppingList.get(index - 1);
        s.setPurchased(!s.isPurchased());
        saveShoppingList();
        System.out.println(s.getName() + (s.isPurchased() ? " marked purchased." : " marked not purchased."));
    }

    void removeShoppingItem(int index) throws FoodException {
        if (index < 1 || index > shoppingList.size()) {
            throw new FoodException("Invalid item number!");
        }
        ShoppingItem s = shoppingList.remove(index - 1);
        saveShoppingList();
        System.out.println(s.getName() + " removed.");
    }

    void removePurchased() {
        // 3.9 COLLECTIONS - Iterator for safe removal
        Iterator<ShoppingItem> it = shoppingList.iterator();
        int count = 0;
        while (it.hasNext()) {
            if (it.next().isPurchased()) {
                it.remove();
                count++;
            }
        }
        stats.merge("bought", count, Integer::sum);
        saveShoppingList();
        System.out.println(count + " purchased item(s) removed.");
    }

    // ============================================================
    // MODULE 7: REPORTS & ANALYTICS
    // ============================================================
    TreeMap<String, Integer> getCategoryCount() {
        // 3.9 COLLECTIONS - TreeMap keeps keys sorted
        TreeMap<String, Integer> map = new TreeMap<>();
        for (FoodItem f : inventory) {
            map.put(f.getCategory(), map.getOrDefault(f.getCategory(), 0) + 1);
        }
        return map;
    }

    void showReports() {
        System.out.println("\n========== REPORTS & ANALYTICS ==========");
        int bought = (int) shoppingList.stream().filter(ShoppingItem::isPurchased).count();

        System.out.println("Items in fridge       : " + inventory.size());
        System.out.println("Marked as used        : " + stats.get("used"));
        System.out.println("Reminders completed   : " + stats.get("remindersCompleted"));
        System.out.println("Shopping items bought : " + bought + "/" + shoppingList.size());

        System.out.println("\n-- Inventory by category --");
        for (Map.Entry<String, Integer> e : getCategoryCount().entrySet()) {
            System.out.printf("  %-10s %s %d%n", e.getKey(), StringUtil.bar(e.getValue()), e.getValue());
        }

        int overdue = 0, today = 0, approaching = 0, onTrack = 0;
        for (FoodItem f : inventory) {
            long d = f.daysLeft();
            if (d < 0) overdue++;
            else if (d == 0) today++;
            else if (d <= settings.getRemindBeforeDays()) approaching++;
            else onTrack++;
        }
        System.out.println("\n-- Reminder status --");
        System.out.printf("  %-11s %s %d%n", "Overdue", StringUtil.bar(overdue), overdue);
        System.out.printf("  %-11s %s %d%n", "Due today", StringUtil.bar(today), today);
        System.out.printf("  %-11s %s %d%n", "Approaching", StringUtil.bar(approaching), approaching);
        System.out.printf("  %-11s %s %d%n", "On track", StringUtil.bar(onTrack), onTrack);

        // Simple analysis / waste-risk percentage
        if (!inventory.isEmpty()) {
            double risk = (overdue * 100.0) / inventory.size();
            System.out.printf("%nWaste risk: %.1f%% of items have passed their reminder date.%n", risk);
            if (risk > 50) System.out.println("Advice: Use the 'Use First' and 'Recipes' screens today!");
            else if (risk > 0) System.out.println("Advice: A few items need attention soon.");
            else System.out.println("Advice: Great! Nothing overdue.");
        }
    }

    // 3.7 FILE I/O - export a text report
    void exportReport() {
        String fileName = "food_report_" + LocalDate.now() + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            pw.println("SMART FOOD REMINDER - REPORT (" + LocalDate.now() + ")");
            pw.println("User: " + settings.getUserName());
            pw.println("----------------------------------------");
            for (FoodItem f : getUseFirstList()) {
                pw.printf("%-10s %-9s %-8s %s%n", f.getName(), f.getCategory(),
                        f.getQuantityText(), f.getStatus(settings.getRemindBeforeDays()));
            }
            pw.println("----------------------------------------");
            pw.println("Marked as used: " + stats.get("used"));
            System.out.println("Report exported to " + fileName);
            logger.info("Report exported");
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    // ============================================================
    // MODULE 8: SETTINGS actions
    // ============================================================
    void deleteAllData() {
        inventory.clear();
        shoppingList.clear();
        stats.put("used", 0);
        stats.put("remindersCompleted", 0);
        saveToFile();
        logger.warning("All data deleted by user");
        System.out.println("All data deleted.");
    }

    void resetSampleData() {
        loadSampleData();
        saveToFile();
        System.out.println("Sample data restored.");
    }

    // ============================================================
    // 3.7 FILE I/O - Save & Load data using text files
    // ============================================================
    void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FOOD_FILE))) {
            bw.write("#STATS|" + stats.get("used") + "|" + stats.get("remindersCompleted"));
            bw.newLine();
            for (FoodItem f : inventory) {
                bw.write(f.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
            logger.severe("Save failed: " + e.getMessage());
        }
        saveShoppingList();
    }

    void saveShoppingList() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SHOP_FILE))) {
            for (ShoppingItem s : shoppingList) {
                bw.write(s.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    // Returns true if saved data was found and loaded
    boolean loadFromFile() {
        File file = new File(FOOD_FILE);
        if (!file.exists()) return false;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // 3.8 STRING HANDLING - split each line into fields
                String[] p = line.split("\\|", -1);
                if (p[0].equals("#STATS")) {
                    stats.put("used", Integer.parseInt(p[1]));
                    stats.put("remindersCompleted", Integer.parseInt(p[2]));
                    continue;
                }
                double qty = Double.parseDouble(p[2]);
                LocalDate added = LocalDate.parse(p[4]);
                LocalDate reminder = LocalDate.parse(p[5]);
                FoodItem f = p[0].equals("Fruit")
                        ? new Fruit(p[1], qty, p[3], added, reminder, p[6])
                        : new Vegetable(p[1], qty, p[3], added, reminder, p[6]);
                f.setUsed(Boolean.parseBoolean(p[7]));
                f.setReminderCompleted(Boolean.parseBoolean(p[8]));
                inventory.add(f);
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not read saved data, loading sample data.");
            logger.warning("Load failed: " + e.getMessage());
            inventory.clear();
            return false;
        }

        File shop = new File(SHOP_FILE);
        if (shop.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(shop))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] p = line.split("\\|");
                    if (p.length < 3) continue;
                    ShoppingItem s = new ShoppingItem(p[0], p[1]);
                    s.setPurchased(Boolean.parseBoolean(p[2]));
                    shoppingList.add(s);
                }
            } catch (IOException e) {
                System.out.println("Unable to read shopping list.");
            }
        }
        logger.info("Data loaded from file");
        return true;
    }
}

// ============================================================
// 3.8 STRING HANDLING - utility methods
// ============================================================
class StringUtil {

    // "  tOMATO  " -> "Tomato"
    static String capitalize(String s) {
        if (s == null) return "";
        s = s.trim().replaceAll("\\s+", " ");
        if (s.isEmpty()) return s;
        StringBuilder sb = new StringBuilder();
        for (String word : s.split(" ")) {
            sb.append(Character.toUpperCase(word.charAt(0)))
              .append(word.substring(1).toLowerCase())
              .append(" ");
        }
        return sb.toString().trim();
    }

    // Text bar chart: 3 -> "###"
    static String bar(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append('#');
        return String.format("%-10s", sb.toString());
    }
}

// ============================================================
// MAIN CLASS
// ============================================================
public class SmartFoodReminder {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        FoodService service = new FoodService();

        // 3.3 POLYMORPHISM (Interface reference)
        FoodManageable manager = service;

        System.out.println("=========================================");
        System.out.println("   SMART FOOD REMINDER FOR REFRIGERATOR  ");
        System.out.println("   (Fruits & Vegetables)                 ");
        System.out.println("=========================================");

        // 3.11 THREADING - background reminder check on startup
        ReminderThread rt = new ReminderThread(service);
        rt.start();
        try {
            rt.join(); // wait so the output does not mix with the menu
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        int choice = 0;

        do {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Dashboard");
            System.out.println("2. Food Inventory");
            System.out.println("3. Reminders (" + service.getPendingReminders().size() + ")");
            System.out.println("4. Use First");
            System.out.println("5. Recipes");
            System.out.println("6. Shopping List");
            System.out.println("7. Reports & Analytics");
            System.out.println("8. Settings");
            System.out.println("9. Exit");

            try {
                choice = readInt("Enter choice: ");

                switch (choice) {
                    case 1:
                        service.showDashboard();
                        break;
                    case 2:
                        inventoryMenu(service, manager);
                        break;
                    case 3:
                        remindersMenu(service);
                        break;
                    case 4:
                        service.viewUseFirst();
                        int id = readInt("Enter ID to mark as used (0 to go back): ");
                        if (id != 0) manager.markUsed(id);
                        break;
                    case 5:
                        service.viewRecipes();
                        break;
                    case 6:
                        shoppingMenu(service);
                        break;
                    case 7:
                        service.showReports();
                        if (readLine("Export report to file? (y/n): ").equalsIgnoreCase("y")) {
                            service.exportReport();
                        }
                        break;
                    case 8:
                        settingsMenu(service);
                        break;
                    case 9:
                        service.saveToFile();
                        System.out.println("Data saved. Thank you! Don't forget your veggies :)");
                        break;
                    default:
                        System.out.println("Invalid choice!");
                }

            } catch (FoodException e) {
                System.out.println("Error: " + e.getMessage());
            }

        } while (choice != 9);

        sc.close();
    }

    // ---------------- FOOD INVENTORY MENU ----------------
    static void inventoryMenu(FoodService service, FoodManageable manager) throws FoodException {
        System.out.println("\n--- FOOD INVENTORY ---");
        System.out.println("1. View all   2. Filter by category   3. Search");
        System.out.println("4. Add food   5. Increase/decrease quantity");
        System.out.println("6. Edit food  7. Mark as used   8. Delete   0. Back");
        int c = readInt("Choice: ");

        switch (c) {
            case 1:
                service.viewInventory("all");
                break;
            case 2:
                service.viewInventory(readLine("Category (Fruit/Vegetable): "));
                break;
            case 3:
                service.searchFood(readLine("Search food: "));
                break;
            case 4:
                String cat = readLine("Category (Fruit/Vegetable): ");
                String name = readLine("Food name: ");
                double qty = readDouble("Quantity: ");
                String unit = readLine("Unit (pcs/kg/g/pack): ");
                LocalDate date = readDate("Reminder date (yyyy-mm-dd): ");
                String note = readLine("Note (optional): ");
                if (unit.isEmpty()) {
                    service.addFood(cat, name, qty, date); // overloaded method (class reference)
                } else {
                    manager.addFood(cat, name, qty, unit, date, note);
                }
                break;
            case 5:
                service.viewInventory("all");
                int id = readInt("Food ID: ");
                double change = readDouble("Change amount (e.g. 1 or -1): ");
                service.changeQuantity(id, change);
                break;
            case 6:
                service.viewInventory("all");
                int eid = readInt("Food ID: ");
                String d = readLine("New reminder date yyyy-mm-dd (blank = keep): ");
                String n = readLine("New note (blank = keep): ");
                LocalDate nd = null;
                if (!d.isEmpty()) {
                    try {
                        nd = LocalDate.parse(d);
                    } catch (DateTimeParseException e) {
                        throw new FoodException("Invalid date format!");
                    }
                }
                service.editFood(eid, nd, n.isEmpty() ? null : n);
                System.out.println("Food updated.");
                break;
            case 7:
                service.viewInventory("all");
                manager.markUsed(readInt("Food ID: "));
                break;
            case 8:
                service.viewInventory("all");
                manager.deleteFood(readInt("Food ID: "));
                break;
            case 0:
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    // ---------------- REMINDERS MENU ----------------
    static void remindersMenu(FoodService service) throws FoodException {
        service.viewReminders();
        int id = readInt("Enter ID to mark reminder completed (0 to go back): ");
        if (id != 0) service.completeReminder(id);
    }

    // ---------------- SHOPPING LIST MENU ----------------
    static void shoppingMenu(FoodService service) throws FoodException {
        service.viewShoppingList();
        System.out.println("\n1. Add item  2. Mark purchased/unpurchased  3. Remove item");
        System.out.println("4. Remove purchased items  0. Back");
        int c = readInt("Choice: ");
        switch (c) {
            case 1:
                service.addShoppingItem(readLine("Item (e.g. Potato): "), readLine("Quantity (e.g. 2 kg): "));
                break;
            case 2:
                service.togglePurchased(readInt("Item number: "));
                break;
            case 3:
                service.removeShoppingItem(readInt("Item number: "));
                break;
            case 4:
                service.removePurchased();
                break;
            case 0:
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    // ---------------- SETTINGS MENU ----------------
    static void settingsMenu(FoodService service) throws FoodException {
        Settings s = service.getSettings();
        System.out.println("\n========== SETTINGS ==========");
        System.out.println("Profile name     : " + s.getUserName());
        System.out.println("Email            : " + s.getEmail());
        System.out.println("Remind me before : " + s.getRemindBeforeDays() + " day(s)");
        System.out.println("Notifications    : " + (s.isNotificationsOn() ? "ON" : "OFF"));
        System.out.println("\n1. Change name  2. Change reminder days  3. Toggle notifications");
        System.out.println("4. Reset sample data  5. Delete all data  0. Back");
        int c = readInt("Choice: ");
        switch (c) {
            case 1:
                String name = StringUtil.capitalize(readLine("New name: "));
                if (name.isEmpty()) throw new FoodException("Name cannot be empty!");
                s.setUserName(name);
                System.out.println("Profile saved.");
                break;
            case 2:
                s.setRemindBeforeDays(readInt("Remind how many days before? "));
                System.out.println("Preference saved.");
                break;
            case 3:
                s.setNotificationsOn(!s.isNotificationsOn());
                System.out.println("Notifications " + (s.isNotificationsOn() ? "ON" : "OFF"));
                break;
            case 4:
                service.resetSampleData();
                break;
            case 5:
                if (readLine("Are you sure? (yes/no): ").equalsIgnoreCase("yes")) {
                    service.deleteAllData();
                }
                break;
            case 0:
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    // ============================================================
    // 3.5 EXCEPTION HANDLING - safe input helpers
    // ============================================================
    static String readLine(String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) {          // input closed (Ctrl+D)
            System.out.println("\nInput closed. Exiting.");
            System.exit(0);
        }
        return sc.nextLine().trim();
    }

    static int readInt(String prompt) {
        while (true) {
            String in = readLine(prompt);
            try {
                return Integer.parseInt(in);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
            }
        }
    }

    static double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
            }
        }
    }

    static LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readLine(prompt));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date! Use format yyyy-mm-dd (e.g. 2026-12-05)");
            }
        }
    }
}
