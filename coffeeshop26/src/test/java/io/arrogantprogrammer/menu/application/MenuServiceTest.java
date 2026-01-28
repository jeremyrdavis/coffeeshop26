package io.arrogantprogrammer.menu.application;

import io.arrogantprogrammer.menu.domain.Drink;
import io.arrogantprogrammer.menu.domain.Pastry;
import io.arrogantprogrammer.menu.domain.Size;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the MenuService application service.
 */
@QuarkusTest
class MenuServiceTest {

    @Inject
    MenuService menuService;

    @Test
    @Transactional
    void testGetAllDrinksReturnsList() {
        // Create and persist a test drink
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.SMALL, new BigDecimal("3.00"));
        prices.put(Size.MEDIUM, new BigDecimal("3.50"));
        prices.put(Size.LARGE, new BigDecimal("4.00"));

        Drink drink = new Drink("Test Latte", "Test description", prices);
        drink.persist();

        // Get all drinks
        List<Drink> drinks = menuService.getAllDrinks();

        // Verify list is returned and contains our drink
        assertNotNull(drinks, "Should return a list of drinks");
        assertTrue(drinks.stream().anyMatch(d -> d.name.equals("Test Latte")),
                "List should contain the persisted drink");
    }

    @Test
    @Transactional
    void testGetAllPastriesReturnsList() {
        // Create and persist a test pastry
        Pastry pastry = new Pastry(
                "Test Croissant",
                "Test description",
                new BigDecimal("3.50"),
                false,
                false
        );
        pastry.persist();

        // Get all pastries
        List<Pastry> pastries = menuService.getAllPastries();

        // Verify list is returned and contains our pastry
        assertNotNull(pastries, "Should return a list of pastries");
        assertTrue(pastries.stream().anyMatch(p -> p.name.equals("Test Croissant")),
                "List should contain the persisted pastry");
    }

    @Test
    @Transactional
    void testGetDrinkByIdReturnsWhenFound() {
        // Create and persist a test drink
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.SMALL, new BigDecimal("2.50"));
        prices.put(Size.MEDIUM, new BigDecimal("3.00"));

        Drink drink = new Drink("Test Americano", "Test espresso with hot water", prices);
        drink.persist();

        // Get drink by ID
        Optional<Drink> found = menuService.getDrinkById(drink.id);

        // Verify drink is found
        assertTrue(found.isPresent(), "Should return the drink when found");
        assertEquals("Test Americano", found.get().name);
    }

    @Test
    @Transactional
    void testGetDrinkByIdReturnsEmptyWhenNotFound() {
        // Get drink by non-existent ID
        Optional<Drink> found = menuService.getDrinkById(999999L);

        // Verify empty Optional is returned
        assertFalse(found.isPresent(), "Should return empty Optional when drink not found");
    }

    @Test
    @Transactional
    void testGetPastryByIdReturnsWhenFound() {
        // Create and persist a test pastry
        Pastry pastry = new Pastry(
                "Test Muffin",
                "Test blueberry muffin",
                new BigDecimal("4.00"),
                false,
                false
        );
        pastry.persist();

        // Get pastry by ID
        Optional<Pastry> found = menuService.getPastryById(pastry.id);

        // Verify pastry is found
        assertTrue(found.isPresent(), "Should return the pastry when found");
        assertEquals("Test Muffin", found.get().name);
    }

    @Test
    @Transactional
    void testGetPastryByIdReturnsEmptyWhenNotFound() {
        // Get pastry by non-existent ID
        Optional<Pastry> found = menuService.getPastryById(999999L);

        // Verify empty Optional is returned
        assertFalse(found.isPresent(), "Should return empty Optional when pastry not found");
    }
}
