-- Menu Data Seeding for CoffeeShop26
-- This file seeds the database with sample drinks and pastries on startup (dev/test mode)

-- =====================================================
-- DRINKS
-- =====================================================
-- Insert 10 sample drinks into the Drink table
-- Table: Drink (id, name, description) - PanacheEntity uses lowercase table name

INSERT INTO Drink (id, name, description) VALUES (1, 'Espresso', 'Rich and bold single or double shot of pure espresso');
INSERT INTO Drink (id, name, description) VALUES (2, 'Americano', 'Espresso diluted with hot water for a smooth, bold flavor');
INSERT INTO Drink (id, name, description) VALUES (3, 'Latte', 'Espresso with steamed milk and a light layer of foam');
INSERT INTO Drink (id, name, description) VALUES (4, 'Cappuccino', 'Equal parts espresso, steamed milk, and velvety foam');
INSERT INTO Drink (id, name, description) VALUES (5, 'Mocha', 'Espresso with chocolate, steamed milk, and whipped cream');
INSERT INTO Drink (id, name, description) VALUES (6, 'Cold Brew', 'Slow-steeped for 20 hours, smooth and naturally sweet');
INSERT INTO Drink (id, name, description) VALUES (7, 'Iced Latte', 'Espresso and cold milk poured over ice');
INSERT INTO Drink (id, name, description) VALUES (8, 'Chai Latte', 'Spiced black tea concentrate with steamed milk');
INSERT INTO Drink (id, name, description) VALUES (9, 'Matcha Latte', 'Premium Japanese matcha whisked with steamed milk');
INSERT INTO Drink (id, name, description) VALUES (10, 'Hot Chocolate', 'Rich chocolate blended with steamed milk and topped with whipped cream');

-- =====================================================
-- DRINK PRICES (ElementCollection)
-- =====================================================
-- Table: drink_prices (drink_id, size, price)
-- Each drink has SMALL, MEDIUM, LARGE prices with $0.50-$1.00 increments

-- Espresso prices (base: $2.50)
INSERT INTO drink_prices (drink_id, size, price) VALUES (1, 'SMALL', 2.50);
INSERT INTO drink_prices (drink_id, size, price) VALUES (1, 'MEDIUM', 3.00);
INSERT INTO drink_prices (drink_id, size, price) VALUES (1, 'LARGE', 3.50);

-- Americano prices (base: $2.75)
INSERT INTO drink_prices (drink_id, size, price) VALUES (2, 'SMALL', 2.75);
INSERT INTO drink_prices (drink_id, size, price) VALUES (2, 'MEDIUM', 3.25);
INSERT INTO drink_prices (drink_id, size, price) VALUES (2, 'LARGE', 3.75);

-- Latte prices (base: $3.50)
INSERT INTO drink_prices (drink_id, size, price) VALUES (3, 'SMALL', 3.50);
INSERT INTO drink_prices (drink_id, size, price) VALUES (3, 'MEDIUM', 4.25);
INSERT INTO drink_prices (drink_id, size, price) VALUES (3, 'LARGE', 5.00);

-- Cappuccino prices (base: $3.50)
INSERT INTO drink_prices (drink_id, size, price) VALUES (4, 'SMALL', 3.50);
INSERT INTO drink_prices (drink_id, size, price) VALUES (4, 'MEDIUM', 4.25);
INSERT INTO drink_prices (drink_id, size, price) VALUES (4, 'LARGE', 5.00);

-- Mocha prices (base: $4.00)
INSERT INTO drink_prices (drink_id, size, price) VALUES (5, 'SMALL', 4.00);
INSERT INTO drink_prices (drink_id, size, price) VALUES (5, 'MEDIUM', 4.75);
INSERT INTO drink_prices (drink_id, size, price) VALUES (5, 'LARGE', 5.50);

-- Cold Brew prices (base: $3.25)
INSERT INTO drink_prices (drink_id, size, price) VALUES (6, 'SMALL', 3.25);
INSERT INTO drink_prices (drink_id, size, price) VALUES (6, 'MEDIUM', 3.75);
INSERT INTO drink_prices (drink_id, size, price) VALUES (6, 'LARGE', 4.25);

-- Iced Latte prices (base: $3.75)
INSERT INTO drink_prices (drink_id, size, price) VALUES (7, 'SMALL', 3.75);
INSERT INTO drink_prices (drink_id, size, price) VALUES (7, 'MEDIUM', 4.50);
INSERT INTO drink_prices (drink_id, size, price) VALUES (7, 'LARGE', 5.25);

-- Chai Latte prices (base: $3.75)
INSERT INTO drink_prices (drink_id, size, price) VALUES (8, 'SMALL', 3.75);
INSERT INTO drink_prices (drink_id, size, price) VALUES (8, 'MEDIUM', 4.50);
INSERT INTO drink_prices (drink_id, size, price) VALUES (8, 'LARGE', 5.25);

-- Matcha Latte prices (base: $4.25)
INSERT INTO drink_prices (drink_id, size, price) VALUES (9, 'SMALL', 4.25);
INSERT INTO drink_prices (drink_id, size, price) VALUES (9, 'MEDIUM', 5.00);
INSERT INTO drink_prices (drink_id, size, price) VALUES (9, 'LARGE', 5.75);

-- Hot Chocolate prices (base: $3.00)
INSERT INTO drink_prices (drink_id, size, price) VALUES (10, 'SMALL', 3.00);
INSERT INTO drink_prices (drink_id, size, price) VALUES (10, 'MEDIUM', 3.75);
INSERT INTO drink_prices (drink_id, size, price) VALUES (10, 'LARGE', 4.50);

-- =====================================================
-- PASTRIES
-- =====================================================
-- Insert 6 sample pastries into the Pastry table
-- Table: Pastry (id, name, description, price, isVegan, isGlutenFree)
-- Mix of dietary options: at least 1 vegan (Vegan Brownie), at least 1 gluten-free

INSERT INTO Pastry (id, name, description, price, isVegan, isGlutenFree) VALUES (1, 'Croissant', 'Flaky, buttery French pastry baked fresh daily', 3.50, false, false);
INSERT INTO Pastry (id, name, description, price, isVegan, isGlutenFree) VALUES (2, 'Blueberry Muffin', 'Moist muffin bursting with fresh blueberries', 3.25, false, false);
INSERT INTO Pastry (id, name, description, price, isVegan, isGlutenFree) VALUES (3, 'Chocolate Chip Cookie', 'Classic cookie loaded with premium chocolate chips', 2.50, false, false);
INSERT INTO Pastry (id, name, description, price, isVegan, isGlutenFree) VALUES (4, 'Cinnamon Roll', 'Warm, gooey roll swirled with cinnamon and cream cheese frosting', 4.25, false, false);
INSERT INTO Pastry (id, name, description, price, isVegan, isGlutenFree) VALUES (5, 'Banana Bread', 'Homestyle banana bread made with almond flour', 3.75, false, true);
INSERT INTO Pastry (id, name, description, price, isVegan, isGlutenFree) VALUES (6, 'Vegan Brownie', 'Rich, fudgy brownie made with plant-based ingredients', 4.00, true, false);

-- =====================================================
-- SEQUENCE RESET
-- =====================================================
-- Reset sequences to ensure new entities get IDs after seeded data
-- Using syntax compatible with both H2 (test) and PostgreSQL (prod)

-- For H2 database (used in tests with MODE=PostgreSQL)
ALTER SEQUENCE IF EXISTS Drink_SEQ RESTART WITH 100;
ALTER SEQUENCE IF EXISTS Pastry_SEQ RESTART WITH 100;

-- Alternative PostgreSQL-style sequence names (if Hibernate uses different naming)
ALTER SEQUENCE IF EXISTS drink_seq RESTART WITH 100;
ALTER SEQUENCE IF EXISTS pastry_seq RESTART WITH 100;
