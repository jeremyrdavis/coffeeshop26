package io.arrogantprogrammer.order.domain;

import io.arrogantprogrammer.menu.domain.Size;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Unit tests for the OrderLineItem domain entity.
 */
class OrderLineItemTest {

    @Test
    void testOrderLineItemCreationWithRequiredFields() {
        // Create a drink line item with all required fields
        OrderLineItem lineItem = new OrderLineItem(
                ItemType.DRINK,
                1L,
                "Latte",
                2,
                Size.MEDIUM,
                new BigDecimal("4.50")
        );

        // Verify all fields are set correctly
        assertEquals(ItemType.DRINK, lineItem.itemType, "Item type should be DRINK");
        assertEquals(1L, lineItem.itemId, "Item ID should be 1");
        assertEquals("Latte", lineItem.itemName, "Item name should be Latte");
        assertEquals(2, lineItem.quantity, "Quantity should be 2");
        assertEquals(Size.MEDIUM, lineItem.size, "Size should be MEDIUM");
        assertEquals(new BigDecimal("4.50"), lineItem.unitPrice, "Unit price should be 4.50");
    }

    @Test
    void testOrderLineItemCreationForPastryWithNullSize() {
        // Create a pastry line item (size should be null)
        OrderLineItem lineItem = new OrderLineItem(
                ItemType.PASTRY,
                2L,
                "Croissant",
                1,
                null,
                new BigDecimal("3.50")
        );

        // Verify fields including null size
        assertEquals(ItemType.PASTRY, lineItem.itemType, "Item type should be PASTRY");
        assertNull(lineItem.size, "Size should be null for pastry items");
        assertEquals(new BigDecimal("3.50"), lineItem.unitPrice, "Unit price should be 3.50");
    }

    @Test
    void testOrderLineItemGetSubtotalCalculatesCorrectly() {
        // Create a line item with quantity > 1
        OrderLineItem lineItem = new OrderLineItem(
                ItemType.DRINK,
                1L,
                "Espresso",
                3,
                Size.SMALL,
                new BigDecimal("2.50")
        );

        // Calculate subtotal: 3 * 2.50 = 7.50
        BigDecimal subtotal = lineItem.getSubtotal();

        assertEquals(new BigDecimal("7.50"), subtotal, "Subtotal should be 7.50");
    }

    @Test
    void testOrderLineItemDefaultConstructor() {
        // Default constructor should create an object without NPE
        OrderLineItem lineItem = new OrderLineItem();

        assertNotNull(lineItem, "Line item should be created");
    }
}
