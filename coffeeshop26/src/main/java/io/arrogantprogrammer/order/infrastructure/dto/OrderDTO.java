package io.arrogantprogrammer.order.infrastructure.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for an order.
 * Represents the JSON response body for order endpoints.
 * Uses String for enum fields for consistent JSON serialization.
 *
 * @param id           the order UUID
 * @param customerName the name of the customer
 * @param orderStatus  the current status of the order as String
 * @param total        the total price of the order
 * @param createdAt    the timestamp when the order was created
 * @param lineItems    the list of line items in the order
 */
public record OrderDTO(
        UUID id,
        String customerName,
        String orderStatus,
        BigDecimal total,
        LocalDateTime createdAt,
        List<OrderLineItemDTO> lineItems
) {
}
