# SmartBite - Java OOP + Swing + JDBC Mini Project
(PBCST304 Object Oriented Programming — S3)

## What's new in v2
- **Login/Register page** (colorful landing screen) — data personalized per user
- **Colorful themed UI** — green/orange SmartBite theme, styled headers & buttons across all pages
- **No typing ingredients** — a dropdown (JComboBox) suggests only ingredients you haven't added yet; just pick & click Add
- **Meal Planner page** — assign a recipe to a Day + Meal type (Breakfast/Lunch/Dinner), view/remove your weekly plan
- **"View Recipe" button** — shows full ingredient list + step-by-step cooking instructions in a popup

## Concepts covered (syllabus mapping)
- **Abstraction**: `Recipe` abstract class, `Displayable` interface
- **Encapsulation**: `Ingredient`, `Recipe`, `User`, `MealPlan` (private fields + getters)
- **Inheritance**: `VegRecipe`, `NonVegRecipe` extend `Recipe`
- **Polymorphism**: `getCategory()` overridden per subclass; `display()` called polymorphically
- **Exception Handling**: DB errors wrapped/handled; login failure handling
- **Design Pattern**: Singleton (`DBConnection`)
- **Swing GUI**: JFrame, CardLayout (5 pages), JComboBox, JList, styled JButtons, colours/fonts
- **Event Handling**: Delegation Event Model (`ActionListener`)
- **JDBC + SQL**: DAO classes do CRUD (`INSERT`, `DELETE`, `SELECT` with `JOIN`), users table for login

## Setup
1. Install MySQL, run `sql/schema.sql` (creates DB `smartbite`, all tables, seeds 20 recipes
   with instructions + a demo login: **username `demo` / password `demo123`**).
2. Edit `DBConnection.java` — set your MySQL username/password.
3. Add the **MySQL Connector/J** jar to your classpath.
4. Compile & run:
   ```
   javac -d out src/main/java/smartbite/*.java
   java -cp "out:path/to/mysql-connector-j.jar" smartbite.SmartBiteApp
   ```
   (Windows: use `;` instead of `:`)

## App flow
1. **Login page** — log in with demo account or register a new user.
2. **My Ingredients page** — pick from the suggested-ingredients dropdown to add; select & remove from your list.
3. **Recipes page** — "Find Recipes I Can Make" (fully makeable only) or "Browse by Diet"
   with filter buttons: ALL / VEG / NON VEG / HIGH PROTEIN / HIGH FAT.
   Select a recipe → "View Recipe" shows ingredients + cooking steps, or "Missing Ingredients" shows your shopping list.
4. **Meal Planner page** — assign recipes to Day + Meal (Breakfast/Lunch/Dinner), builds your weekly plan.

## Files
- `sql/schema.sql` — database schema + seed data (20 recipes with instructions, demo user)
- `src/main/java/smartbite/*.java` — full source code (14 files)
