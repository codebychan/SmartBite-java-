-- SMARTBITE DATABASE SCHEMA (v2 - with login, meal planner, instructions)
CREATE DATABASE IF NOT EXISTS smartbite;
USE smartbite;

DROP TABLE IF EXISTS meal_plan;
DROP TABLE IF EXISTS recipe_ingredients;
DROP TABLE IF EXISTS user_ingredients;
DROP TABLE IF EXISTS recipes;
DROP TABLE IF EXISTS ingredients;
DROP TABLE IF EXISTS users;

-- Login
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL
);

-- Master ingredient list (used to build the suggestion dropdown)
CREATE TABLE ingredients (
    ingredient_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- Recipes with dietary tags + cooking instructions
CREATE TABLE recipes (
    recipe_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    diet_type VARCHAR(10) NOT NULL,        -- VEG / NON_VEG
    is_high_protein BOOLEAN DEFAULT FALSE,
    is_high_fat BOOLEAN DEFAULT FALSE,
    instructions TEXT
);

-- Many-to-many: which ingredients a recipe needs
CREATE TABLE recipe_ingredients (
    recipe_id INT,
    ingredient_id INT,
    PRIMARY KEY (recipe_id, ingredient_id),
    FOREIGN KEY (recipe_id) REFERENCES recipes(recipe_id) ON DELETE CASCADE,
    FOREIGN KEY (ingredient_id) REFERENCES ingredients(ingredient_id) ON DELETE CASCADE
);

-- Ingredients currently available, per logged-in user
CREATE TABLE user_ingredients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    ingredient_id INT,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (ingredient_id) REFERENCES ingredients(ingredient_id) ON DELETE CASCADE
);

-- Meal planner: which recipe is planned for which day/meal, per user
CREATE TABLE meal_plan (
    plan_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    day_of_week VARCHAR(10),          -- Monday..Sunday
    meal_type VARCHAR(15),            -- Breakfast/Lunch/Dinner
    recipe_id INT,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (recipe_id) REFERENCES recipes(recipe_id) ON DELETE CASCADE
);

-- ================= SEED: DEFAULT LOGIN =================
INSERT INTO users (username, password) VALUES ('demo', 'demo123');

-- ================= SEED: INGREDIENTS =================
INSERT INTO ingredients (name) VALUES
('rice'),('egg'),('onion'),('tomato'),('green chilli'),('salt'),('oil'),
('spices'),('lemon'),('mustard'),('curry leaves'),('carrot'),('beans'),
('cabbage'),('soy sauce'),('turmeric'),('chilli powder'),('pepper'),
('potato'),('rava'),('peanuts'),('poha'),('chapati'),('bread'),('butter'),
('cucumber'),('maggi/noodles'),('pasta'),('garlic'),('chilli flakes');

-- ================= SEED: RECIPES (with instructions) =================
INSERT INTO recipes (name, diet_type, is_high_protein, is_high_fat, instructions) VALUES
('Egg Rice','NON_VEG',TRUE,FALSE,'1. Boil rice and keep aside.\n2. Heat oil, saute onion, green chilli and tomato.\n3. Beat and scramble the egg in the pan.\n4. Mix in the rice with salt, toss well and serve.'),
('Tomato Rice','VEG',FALSE,FALSE,'1. Cook rice and cool it.\n2. Heat oil, saute onion and green chilli.\n3. Add tomato and spices, cook till soft.\n4. Mix in rice and combine well.'),
('Lemon Rice','VEG',FALSE,FALSE,'1. Cook rice and cool it.\n2. Heat oil, add mustard seeds and curry leaves.\n3. Saute onion and green chilli.\n4. Add rice, lemon juice, mix and serve.'),
('Vegetable Fried Rice','VEG',FALSE,FALSE,'1. Cook rice and cool it.\n2. Heat oil, saute onion, carrot, beans, cabbage, green chilli.\n3. Add rice and soy sauce, stir-fry on high heat.\n4. Serve hot.'),
('Egg Bhurji','NON_VEG',TRUE,FALSE,'1. Heat oil, saute onion, tomato, green chilli.\n2. Add turmeric and chilli powder.\n3. Crack in eggs and scramble till cooked.\n4. Serve with bread or rice.'),
('Omelette','NON_VEG',TRUE,FALSE,'1. Beat eggs with salt and pepper.\n2. Add chopped onion and green chilli.\n3. Pour into a hot oiled pan.\n4. Cook both sides till golden and serve.'),
('Tomato Egg Curry','NON_VEG',TRUE,FALSE,'1. Heat oil, saute onion and green chilli.\n2. Add tomato, turmeric, chilli powder, cook to a gravy.\n3. Add water and simmer.\n4. Crack in eggs, cover and cook till set.'),
('Potato Fry','VEG',FALSE,TRUE,'1. Boil or slice potato.\n2. Heat oil, saute onion and green chilli.\n3. Add potato, turmeric, chilli powder.\n4. Fry on medium heat till crisp.'),
('Aloo Tomato Curry','VEG',FALSE,FALSE,'1. Heat oil, saute onion and green chilli.\n2. Add tomato, turmeric, chilli powder, cook till soft.\n3. Add potato and water, simmer till cooked.'),
('Vegetable Upma','VEG',FALSE,FALSE,'1. Dry roast rava till aromatic, keep aside.\n2. Heat oil, add mustard seeds, curry leaves.\n3. Saute onion, carrot, green chilli.\n4. Add water, boil, stir in rava till thick.'),
('Poha','VEG',FALSE,FALSE,'1. Rinse poha and drain.\n2. Heat oil, saute onion, potato, green chilli, peanuts.\n3. Add poha, mix gently.\n4. Squeeze lemon juice and serve.'),
('Onion Tomato Curry','VEG',FALSE,FALSE,'1. Heat oil, saute onion and green chilli till golden.\n2. Add tomato, turmeric, chilli powder.\n3. Cook till oil separates and serve.'),
('Chapati Egg Roll','NON_VEG',TRUE,FALSE,'1. Beat egg with chopped onion, tomato, green chilli.\n2. Pour over a hot chapati in the pan like an omelette.\n3. Cook till set, flip and roll up.'),
('Bread Omelette','NON_VEG',TRUE,FALSE,'1. Beat eggs with onion, tomato, green chilli, pepper.\n2. Pour onto a hot pan and place bread slice on top.\n3. Cook both sides till golden and serve.'),
('Vegetable Sandwich','VEG',FALSE,FALSE,'1. Butter the bread slices.\n2. Layer onion, tomato, cucumber, carrot.\n3. Close the sandwich and toast or serve fresh.'),
('Masala Maggi','VEG',FALSE,TRUE,'1. Boil water, add maggi/noodles and tastemaker.\n2. Add onion, tomato, green chilli, carrot.\n3. Cook till noodles are soft and serve hot.'),
('Tomato Pasta','VEG',FALSE,FALSE,'1. Boil pasta till al dente.\n2. Heat oil, saute garlic and onion.\n3. Add tomato and chilli flakes, cook to a sauce.\n4. Toss in pasta and serve.'),
('Potato Egg Masala','NON_VEG',TRUE,FALSE,'1. Heat oil, saute onion and tomato.\n2. Add turmeric and chilli powder.\n3. Add boiled potato and egg, mix well and simmer briefly.'),
('Mixed Vegetable Curry','VEG',FALSE,FALSE,'1. Heat oil, saute onion.\n2. Add potato, carrot, beans, tomato and spices.\n3. Add water and simmer till vegetables are cooked.'),
('Masala Rice','VEG',FALSE,FALSE,'1. Cook rice and cool it.\n2. Heat oil, saute onion, tomato, potato, green chilli, spices.\n3. Mix in rice thoroughly and serve.');

-- ================= SEED: RECIPE-INGREDIENT MAP =================
INSERT INTO recipe_ingredients SELECT 1, ingredient_id FROM ingredients WHERE name IN ('rice','egg','onion','tomato','green chilli','salt','oil');
INSERT INTO recipe_ingredients SELECT 2, ingredient_id FROM ingredients WHERE name IN ('rice','tomato','onion','green chilli','spices','oil');
INSERT INTO recipe_ingredients SELECT 3, ingredient_id FROM ingredients WHERE name IN ('rice','lemon','onion','green chilli','mustard','curry leaves');
INSERT INTO recipe_ingredients SELECT 4, ingredient_id FROM ingredients WHERE name IN ('rice','carrot','beans','cabbage','onion','green chilli','soy sauce');
INSERT INTO recipe_ingredients SELECT 5, ingredient_id FROM ingredients WHERE name IN ('egg','onion','tomato','green chilli','turmeric','chilli powder','oil');
INSERT INTO recipe_ingredients SELECT 6, ingredient_id FROM ingredients WHERE name IN ('egg','onion','green chilli','salt','pepper','oil');
INSERT INTO recipe_ingredients SELECT 7, ingredient_id FROM ingredients WHERE name IN ('egg','tomato','onion','green chilli','turmeric','chilli powder');
INSERT INTO recipe_ingredients SELECT 8, ingredient_id FROM ingredients WHERE name IN ('potato','onion','green chilli','turmeric','chilli powder','oil');
INSERT INTO recipe_ingredients SELECT 9, ingredient_id FROM ingredients WHERE name IN ('potato','tomato','onion','green chilli','turmeric','chilli powder');
INSERT INTO recipe_ingredients SELECT 10, ingredient_id FROM ingredients WHERE name IN ('rava','onion','carrot','green chilli','curry leaves','mustard');
INSERT INTO recipe_ingredients SELECT 11, ingredient_id FROM ingredients WHERE name IN ('poha','onion','potato','green chilli','peanuts','lemon');
INSERT INTO recipe_ingredients SELECT 12, ingredient_id FROM ingredients WHERE name IN ('onion','tomato','green chilli','turmeric','chilli powder','oil');
INSERT INTO recipe_ingredients SELECT 13, ingredient_id FROM ingredients WHERE name IN ('chapati','egg','onion','tomato','green chilli');
INSERT INTO recipe_ingredients SELECT 14, ingredient_id FROM ingredients WHERE name IN ('bread','egg','onion','tomato','green chilli','pepper');
INSERT INTO recipe_ingredients SELECT 15, ingredient_id FROM ingredients WHERE name IN ('bread','onion','tomato','cucumber','carrot','butter');
INSERT INTO recipe_ingredients SELECT 16, ingredient_id FROM ingredients WHERE name IN ('maggi/noodles','onion','tomato','green chilli','carrot');
INSERT INTO recipe_ingredients SELECT 17, ingredient_id FROM ingredients WHERE name IN ('pasta','tomato','onion','garlic','chilli flakes','oil');
INSERT INTO recipe_ingredients SELECT 18, ingredient_id FROM ingredients WHERE name IN ('potato','egg','onion','tomato','turmeric','chilli powder');
INSERT INTO recipe_ingredients SELECT 19, ingredient_id FROM ingredients WHERE name IN ('potato','carrot','beans','tomato','onion','spices');
INSERT INTO recipe_ingredients SELECT 20, ingredient_id FROM ingredients WHERE name IN ('rice','onion','tomato','potato','green chilli','spices');
