# Smart Food Reminder System for Refrigerator

A console-based Java food management app that reminds you about the **fruits and vegetables** you keep in the fridge, so they get used before they go to waste.

> Reminders use only the dates you enter. The app cannot tell whether food is fresh or safe to eat.

## Modules

| # | Module | What it does |
|---|--------|--------------|
| 1 | Dashboard | Totals, approaching reminders, items used, top 5 "use first", food by category, recently added |
| 2 | Food Inventory | View, filter (Fruit/Vegetable), search, add, change quantity (+/-), edit, mark used, delete |
| 3 | Reminders | Items overdue, due today, or within N days; mark a reminder completed |
| 4 | Use First | Items grouped as Overdue / Due today / Approaching, sorted by reminder date |
| 5 | Recipes | Recipe ideas from your inventory; recipes using "use soon" items come first |
| 6 | Shopping List | Add items, mark purchased, remove, clear purchased items |
| 7 | Reports & Analytics | Category chart, reminder status chart, waste-risk %, export report to a text file |
| 8 | Settings | Profile name, "remind me N days before", notifications on/off, reset sample data, delete all data |

## Java concepts used

| Concept | Where |
|---------|-------|
| Encapsulation | Private fields with getters/setters in `FoodItem`, `ShoppingItem`, `Settings` |
| Inheritance | `abstract FoodItem` -> `Fruit`, `Vegetable` |
| Polymorphism | Overriding `getCategory()` / `getStorageTip()`; overloaded `addFood()`; interface reference `FoodManageable manager = service` |
| Interface | `FoodManageable`, `FoodEventListener` |
| Exception handling | Custom `FoodException`, `NumberFormatException`, `DateTimeParseException`, `IOException` |
| Event handling | `FoodEvent` fired to `NotificationListener` and `LogListener` (observer pattern) |
| File I/O | Data saved to `food_data.txt` / `shopping_list.txt`, loaded on start, report export |
| String handling | `StringUtil.capitalize()`, `split`, `join`, `contains`, `StringBuilder`, `String.format` |
| Collections | `ArrayList`, `HashMap`, `TreeMap`, `LinkedHashMap`, `Iterator`, `Comparator` sorting |
| Logging | `java.util.logging.Logger` writing to `food_app.log` |
| Threading | `ReminderThread` checks reminders in the background at startup |

## How to run

Requires Java 8 or newer.

```bash
javac -d out src/smartfood/SmartFoodReminder.java
java -cp out smartfood.SmartFoodReminder
```

Or open the folder in IntelliJ / Eclipse / VS Code, mark `src` as the source folder and run `SmartFoodReminder`.

The first run loads sample data. After that, your data is saved automatically.

## Push to GitHub

```bash
git init
git add .
git commit -m "Smart Food Reminder System - initial commit"
git branch -M main
git remote add origin https://github.com/<your-username>/SmartFoodReminder.git
git push -u origin main
```
