package io.arrogantprogrammer.order.infrastructure.dto;

import java.util.List;

/**
 * Request DTO for creating an order.
 * Represents the JSON request body for POST /api/orders.
 *
 * @param customerName the name of the customer placing the order
 * @param lineItems    the list of line items to include in the order
 */
public record CreateOrderRequest(
        String customerName,
        List<CreateOrderLineItemRequest> lineItems
) {
}
