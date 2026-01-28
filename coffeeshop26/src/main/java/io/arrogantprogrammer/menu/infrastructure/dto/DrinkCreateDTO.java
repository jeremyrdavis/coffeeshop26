package io.arrogantprogrammer.menu.infrastructure.dto;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Data Transfer Object for creating a new Drink.
 * Used for input validation on admin create endpoints.
 *
 * @param name        the drink name
 * @param description the drink description
 * @param prices      map of size (as String) to price
 */
public record DrinkCreateDTO(
        String name,
        String description,
        Map<String, BigDecimal> prices
) {
}
