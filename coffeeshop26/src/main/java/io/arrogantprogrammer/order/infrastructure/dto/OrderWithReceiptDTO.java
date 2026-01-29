package io.arrogantprogrammer.order.infrastructure.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO that wraps existing OrderDTO fields plus a personalized receipt message.
 * Returned by POST /api/orders after the receipt service enriches the response.
 *
 * @param id                   the order UUID
 * @param customerName         the name of the customer
 * @param orderStatus          the current status of the order as String
 * @param total                the total price of the order
 * @param createdAt            the timestamp when the order was created
 * @param lineItems            the list of line items in the order
 * @param personalizedMessage  the LLM-generated personalized receipt message
 */
public record OrderWithReceiptDTO(
        UUID id,
        String customerName,
        String orderStatus,
        BigDecimal total,
        LocalDateTime createdAt,
        List<OrderLineItemDTO> lineItems,
        String personalizedMessage
) {
}
