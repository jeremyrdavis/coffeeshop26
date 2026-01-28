package io.arrogantprogrammer.order.infrastructure.dto;

import java.math.BigDecimal;

/**
 * Response DTO for an order line item.
 * Uses String for enum fields for consistent JSON serialization.
 *
 * @param id        the line item ID
 * @param itemType  the type of item (DRINK or PASTRY) as String
 * @param itemId    the ID of the Drink or Pastry entity
 * @param itemName  the denormalized name of the item
 * @param quantity  the quantity ordered
 * @param size      the size for drinks (null for pastries)
 * @param unitPrice the price per unit at order time
 */
public record OrderLineItemDTO(
        Long id,
        String itemType,
        Long itemId,
        String itemName,
        int quantity,
        String size,
        BigDecimal unitPrice
) {
}
