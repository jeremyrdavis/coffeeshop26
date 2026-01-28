package io.arrogantprogrammer.menu.infrastructure.dto;

import io.arrogantprogrammer.menu.domain.Drink;
import io.arrogantprogrammer.menu.domain.Pastry;
import io.arrogantprogrammer.menu.domain.Size;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for DTOs and DtoMapper.
 */
class DtoTest {

    @Test
    void testDrinkDTORecordCreationAndFieldAccess() {
        // Create DrinkDTO with all fields
        Map<String, BigDecimal> prices = new HashMap<>();
        prices.put("SMALL", new BigDecimal("3.50"));
        prices.put("MEDIUM", new BigDecimal("4.00"));
        prices.put("LARGE", new BigDecimal("4.50"));

        DrinkDTO drinkDTO = new DrinkDTO(
                1L,
                "Latte",
                "Espresso with steamed milk",
                prices
        );

        // Verify field access
        assertEquals(1L, drinkDTO.id());
        assertEquals("Latte", drinkDTO.name());
        assertEquals("Espresso with steamed milk", drinkDTO.description());
        assertEquals(3, drinkDTO.prices().size());
        assertEquals(new BigDecimal("3.50"), drinkDTO.prices().get("SMALL"));
        assertEquals(new BigDecimal("4.00"), drinkDTO.prices().get("MEDIUM"));
        assertEquals(new BigDecimal("4.50"), drinkDTO.prices().get("LARGE"));
    }

    @Test
    void testPastryDTORecordCreationAndFieldAccess() {
        // Create PastryDTO with all fields
        PastryDTO pastryDTO = new PastryDTO(
                2L,
                "Vegan Brownie",
                "Rich chocolate brownie",
                new BigDecimal("4.50"),
                true,
                false
        );

        // Verify field access
        assertEquals(2L, pastryDTO.id());
        assertEquals("Vegan Brownie", pastryDTO.name());
        assertEquals("Rich chocolate brownie", pastryDTO.description());
        assertEquals(new BigDecimal("4.50"), pastryDTO.price());
        assertTrue(pastryDTO.isVegan());
        assertFalse(pastryDTO.isGlutenFree());
    }

    @Test
    void testMenuDTOContainsBothDrinkAndPastryLists() {
        // Create drink list
        Map<String, BigDecimal> drinkPrices = new HashMap<>();
        drinkPrices.put("SMALL", new BigDecimal("3.00"));
        List<DrinkDTO> drinks = List.of(
                new DrinkDTO(1L, "Espresso", "Single shot", drinkPrices),
                new DrinkDTO(2L, "Americano", "Espresso with water", drinkPrices)
        );

        // Create pastry list
        List<PastryDTO> pastries = List.of(
                new PastryDTO(1L, "Croissant", "Buttery pastry", new BigDecimal("3.50"), false, false),
                new PastryDTO(2L, "Muffin", "Blueberry muffin", new BigDecimal("4.00"), false, false)
        );

        // Create MenuDTO
        MenuDTO menuDTO = new MenuDTO(drinks, pastries);

        // Verify MenuDTO contains both lists
        assertNotNull(menuDTO.drinks());
        assertNotNull(menuDTO.pastries());
        assertEquals(2, menuDTO.drinks().size());
        assertEquals(2, menuDTO.pastries().size());
        assertEquals("Espresso", menuDTO.drinks().get(0).name());
        assertEquals("Croissant", menuDTO.pastries().get(0).name());
    }

    @Test
    void testDtoMapperEntityToDtoConversion() {
        // Create Drink entity
        Map<Size, BigDecimal> drinkPrices = new HashMap<>();
        drinkPrices.put(Size.SMALL, new BigDecimal("2.75"));
        drinkPrices.put(Size.MEDIUM, new BigDecimal("3.25"));
        drinkPrices.put(Size.LARGE, new BigDecimal("3.75"));

        Drink drink = new Drink("Cappuccino", "Espresso with foamed milk", drinkPrices);
        // Simulate ID (normally set by JPA)
        drink.id = 10L;

        // Convert to DTO
        DrinkDTO drinkDTO = DtoMapper.toDto(drink);

        // Verify conversion
        assertEquals(10L, drinkDTO.id());
        assertEquals("Cappuccino", drinkDTO.name());
        assertEquals("Espresso with foamed milk", drinkDTO.description());
        // Verify Size enum was converted to String keys
        assertEquals(new BigDecimal("2.75"), drinkDTO.prices().get("SMALL"));
        assertEquals(new BigDecimal("3.25"), drinkDTO.prices().get("MEDIUM"));
        assertEquals(new BigDecimal("3.75"), drinkDTO.prices().get("LARGE"));

        // Create Pastry entity
        Pastry pastry = new Pastry(
                "Almond Cookie",
                "Gluten-free almond cookie",
                new BigDecimal("3.00"),
                false,
                true
        );
        pastry.id = 20L;

        // Convert to DTO
        PastryDTO pastryDTO = DtoMapper.toDto(pastry);

        // Verify conversion
        assertEquals(20L, pastryDTO.id());
        assertEquals("Almond Cookie", pastryDTO.name());
        assertEquals("Gluten-free almond cookie", pastryDTO.description());
        assertEquals(new BigDecimal("3.00"), pastryDTO.price());
        assertFalse(pastryDTO.isVegan());
        assertTrue(pastryDTO.isGlutenFree());
    }
}
