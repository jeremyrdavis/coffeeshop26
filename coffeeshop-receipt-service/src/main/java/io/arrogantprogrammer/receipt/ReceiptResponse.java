package io.arrogantprogrammer.receipt;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO representing the outbound response from the receipt service.
 * Contains the personalized message and the original receipt data.
 *
 * @param personalizedMessage the LLM-generated personalized message for the receipt
 * @param customerName        the name of the customer
 * @param items               the list of line items in the order
 * @param total               the total price of the order
 */
public record ReceiptResponse(
        String personalizedMessage,
        String customerName,
        List<ReceiptLineItem> items,
        BigDecimal total
) {
}
