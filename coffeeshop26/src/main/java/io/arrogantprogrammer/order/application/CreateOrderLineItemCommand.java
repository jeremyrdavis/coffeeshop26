package io.arrogantprogrammer.order.application;

import io.arrogantprogrammer.menu.domain.Size;
import io.arrogantprogrammer.order.domain.ItemType;

/**
 * Command record for creating an order line item.
 * Used as input parameter for OrderService.createOrder to encapsulate line item data.
 *
 * @param itemType the type of item (DRINK or PASTRY)
 * @param itemId   the ID of the Drink or Pastry entity
 * @param quantity the quantity to order (must be positive)
 * @param size     the size for drinks (required for DRINK, must be null for PASTRY)
 */
public record CreateOrderLineItemCommand(
        ItemType itemType,
        Long itemId,
        int quantity,
        Size size
) {
}
