package io.arrogantprogrammer.menu.infrastructure.dto;

import java.math.BigDecimal;

/**
 * Data Transfer Object for updating an existing Pastry.
 * Used for input validation on admin update endpoints.
 *
 * @param name         the pastry name
 * @param description  the pastry description
 * @param price        the pastry price
 * @param isVegan      true if the pastry is vegan
 * @param isGlutenFree true if the pastry is gluten-free
 */
public record PastryUpdateDTO(
        String name,
        String description,
        BigDecimal price,
        boolean isVegan,
        boolean isGlutenFree
) {
}
