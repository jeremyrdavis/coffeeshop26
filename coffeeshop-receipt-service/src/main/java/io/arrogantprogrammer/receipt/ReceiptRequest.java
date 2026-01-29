package io.arrogantprogrammer.receipt;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO representing the inbound request to the receipt service.
 * Contains the order data sent from the main coffeeshop app.
 *
 * @param customerName the name of the customer
 * @param items        the list of line items in the order
 * @param total        the total price of the order
 */
public record ReceiptRequest(
        String customerName,
        List<ReceiptLineItem> items,
        BigDecimal total
) {
}
