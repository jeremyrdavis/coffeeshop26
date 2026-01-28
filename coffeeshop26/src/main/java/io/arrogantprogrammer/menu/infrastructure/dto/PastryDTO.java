package io.arrogantprogrammer.menu.infrastructure.dto;

import java.math.BigDecimal;

/**
 * Data Transfer Object for Pastry entity.
 *
 * @param id           the pastry ID
 * @param name         the pastry name
 * @param description  the pastry description
 * @param price        the pastry price
 * @param isVegan      true if the pastry is vegan
 * @param isGlutenFree true if the pastry is gluten-free
 */
public record PastryDTO(
        Long id,
        String name,
        String description,
        BigDecimal price,
        boolean isVegan,
        boolean isGlutenFree
) {
}
