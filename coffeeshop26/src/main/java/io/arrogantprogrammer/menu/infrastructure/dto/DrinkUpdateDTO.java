package io.arrogantprogrammer.menu.infrastructure.dto;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Data Transfer Object for updating an existing Drink.
 * Used for input validation on admin update endpoints.
 *
 * @param name        the drink name
 * @param description the drink description
 * @param prices      map of size (as String) to price
 */
public record DrinkUpdateDTO(
        String name,
        String description,
        Map<String, BigDecimal> prices
) {
}
