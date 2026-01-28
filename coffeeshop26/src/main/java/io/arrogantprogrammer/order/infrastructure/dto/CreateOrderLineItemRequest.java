package io.arrogantprogrammer.order.infrastructure.dto;

/**
 * Request DTO for creating an order line item.
 * Uses String for enum fields for JSON compatibility.
 *
 * @param itemType the type of item (DRINK or PASTRY) as String
 * @param itemId   the ID of the Drink or Pastry entity
 * @param quantity the quantity to order (must be positive)
 * @param size     the size for drinks (required for DRINK, null for PASTRY)
 */
public record CreateOrderLineItemRequest(
        String itemType,
        Long itemId,
        int quantity,
        String size
) {
}
