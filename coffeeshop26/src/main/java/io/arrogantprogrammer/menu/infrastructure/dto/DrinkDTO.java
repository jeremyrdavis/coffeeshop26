package io.arrogantprogrammer.menu.infrastructure.dto;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Data Transfer Object for Drink entity.
 * Uses String keys in the prices map for JSON serialization compatibility.
 *
 * @param id          the drink ID
 * @param name        the drink name
 * @param description the drink description
 * @param prices      map of size (as String) to price for JSON serialization
 */
public record DrinkDTO(
        Long id,
        String name,
        String description,
        Map<String, BigDecimal> prices
) {
}
