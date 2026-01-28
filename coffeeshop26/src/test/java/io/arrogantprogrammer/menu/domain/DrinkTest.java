package io.arrogantprogrammer.menu.domain;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the Drink domain entity.
 */
@QuarkusTest
class DrinkTest {

    @Test
    @Transactional
    void testDrinkCreationWithValidSizePriceMap() {
        // Create a drink with size/price pairs
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.SMALL, new BigDecimal("3.50"));
        prices.put(Size.MEDIUM, new BigDecimal("4.00"));
        prices.put(Size.LARGE, new BigDecimal("4.50"));

        Drink drink = new Drink("Latte", "Espresso with steamed milk", prices);

        // Verify all fields are set correctly
        assertEquals("Latte", drink.name);
        assertEquals("Espresso with steamed milk", drink.description);
        assertEquals(3, drink.prices.size());
        assertEquals(new BigDecimal("3.50"), drink.prices.get(Size.SMALL));
        assertEquals(new BigDecimal("4.00"), drink.prices.get(Size.MEDIUM));
        assertEquals(new BigDecimal("4.50"), drink.prices.get(Size.LARGE));
    }

    @Test
    @Transactional
    void testDrinkPersistenceWithSizePrices() {
        // Create and persist a drink
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.SMALL, new BigDecimal("2.75"));
        prices.put(Size.MEDIUM, new BigDecimal("3.25"));
        prices.put(Size.LARGE, new BigDecimal("3.75"));

        Drink drink = new Drink("Americano", "Espresso with hot water", prices);
        drink.persist();

        // Verify the drink was persisted with an ID
        assertNotNull(drink.id, "Drink should have an auto-generated ID after persist");
        assertTrue(drink.id > 0, "ID should be a positive number");

        // Retrieve and verify
        Drink retrieved = Drink.findById(drink.id);
        assertNotNull(retrieved, "Should be able to retrieve persisted drink");
        assertEquals("Americano", retrieved.name);
        assertEquals(3, retrieved.prices.size());
    }

    @Test
    @Transactional
    void testDrinkWithSingleSizePricePair() {
        // A drink with only one size/price pair should be valid
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.MEDIUM, new BigDecimal("5.00"));

        Drink drink = new Drink("Espresso Shot", "Single shot of espresso", prices);
        drink.persist();

        assertNotNull(drink.id);
        assertEquals(1, drink.prices.size());
        assertEquals(new BigDecimal("5.00"), drink.prices.get(Size.MEDIUM));
    }

    @Test
    void testDrinkDefaultConstructor() {
        // Default constructor should create empty prices map
        Drink drink = new Drink();
        assertNotNull(drink.prices, "Prices map should be initialized");
        assertTrue(drink.prices.isEmpty(), "Prices map should be empty by default");
    }
}
