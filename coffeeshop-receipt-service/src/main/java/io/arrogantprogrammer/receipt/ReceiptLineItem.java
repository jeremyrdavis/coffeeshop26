package io.arrogantprogrammer.receipt;

import java.math.BigDecimal;

/**
 * DTO representing a single line item in a receipt request.
 *
 * @param name      the name of the item
 * @param quantity  the quantity ordered
 * @param size      the size of the item (nullable for pastries)
 * @param unitPrice the price per unit
 */
public record ReceiptLineItem(
        String name,
        int quantity,
        String size,
        BigDecimal unitPrice
) {
}
