package io.arrogantprogrammer.order.domain;

import io.arrogantprogrammer.menu.domain.Size;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the Order domain entity.
 */
class OrderTest {

    @Test
    void testOrderCreationWithUuidAndCustomerName() {
        // Create an order with customer name
        Order order = new Order("John Doe");

        // Verify UUID is generated and customer name is set
        assertNotNull(order.id, "Order should have a UUID assigned");
        assertEquals(UUID.class, order.id.getClass(), "ID should be a UUID");
        assertEquals("John Doe", order.customerName, "Customer name should be set");
        assertNotNull(order.createdAt, "Created timestamp should be set");
    }

    @Test
    void testOrderInitializesWithPendingStatus() {
        // Create an order
        Order order = new Order("Jane Smith");

        // Verify initial status is PENDING
        assertEquals(OrderStatus.PENDING, order.orderStatus, "New order should have PENDING status");
    }

    @Test
    void testOrderAddLineItemAddsToCollection() {
        // Create an order and a line item
        Order order = new Order("Test Customer");
        OrderLineItem lineItem = new OrderLineItem(
                ItemType.DRINK,
                1L,
                "Latte",
                2,
                Size.MEDIUM,
                new BigDecimal("4.50")
        );

        // Add line item to order
        order.addLineItem(lineItem);

        // Verify line item is added and back-reference is set
        assertEquals(1, order.lineItems.size(), "Order should have one line item");
        assertEquals(order, lineItem.order, "Line item should reference the order");
    }

    @Test
    void testOrderCalculateTotalComputesSumOfLineItems() {
        // Create an order with multiple line items
        Order order = new Order("Test Customer");

        OrderLineItem drink1 = new OrderLineItem(ItemType.DRINK, 1L, "Latte", 2, Size.MEDIUM, new BigDecimal("4.50"));
        OrderLineItem drink2 = new OrderLineItem(ItemType.DRINK, 2L, "Americano", 1, Size.LARGE, new BigDecimal("3.75"));
        OrderLineItem pastry = new OrderLineItem(ItemType.PASTRY, 1L, "Croissant", 3, null, new BigDecimal("3.00"));

        order.addLineItem(drink1);  // 2 * 4.50 = 9.00
        order.addLineItem(drink2);  // 1 * 3.75 = 3.75
        order.addLineItem(pastry);  // 3 * 3.00 = 9.00

        // Calculate total
        BigDecimal total = order.calculateTotal();

        // Verify total is sum of all line items: 9.00 + 3.75 + 9.00 = 21.75
        assertEquals(new BigDecimal("21.75"), total, "Total should be 21.75");
    }

    @Test
    void testIsValidTransitionForValidProgressions() {
        // Test valid normal flow transitions
        Order order = new Order("Test Customer");

        // PENDING -> CONFIRMED
        assertTrue(order.isValidTransition(OrderStatus.CONFIRMED), "PENDING -> CONFIRMED should be valid");

        // CONFIRMED -> READY
        order.orderStatus = OrderStatus.CONFIRMED;
        assertTrue(order.isValidTransition(OrderStatus.READY), "CONFIRMED -> READY should be valid");

        // READY -> COMPLETED
        order.orderStatus = OrderStatus.READY;
        assertTrue(order.isValidTransition(OrderStatus.COMPLETED), "READY -> COMPLETED should be valid");
    }

    @Test
    void testIsValidTransitionRejectsInvalidProgressions() {
        Order order = new Order("Test Customer");

        // PENDING -> READY (skip CONFIRMED)
        assertFalse(order.isValidTransition(OrderStatus.READY), "PENDING -> READY should be invalid");

        // PENDING -> COMPLETED (skip multiple steps)
        assertFalse(order.isValidTransition(OrderStatus.COMPLETED), "PENDING -> COMPLETED should be invalid");

        // COMPLETED -> CANCELLED
        order.orderStatus = OrderStatus.COMPLETED;
        assertFalse(order.isValidTransition(OrderStatus.CANCELLED), "COMPLETED -> CANCELLED should be invalid");
    }

    @Test
    void testIsValidTransitionAllowsCancellationFromNonCompletedStates() {
        Order order = new Order("Test Customer");

        // PENDING -> CANCELLED
        assertTrue(order.isValidTransition(OrderStatus.CANCELLED), "PENDING -> CANCELLED should be valid");

        // CONFIRMED -> CANCELLED
        order.orderStatus = OrderStatus.CONFIRMED;
        assertTrue(order.isValidTransition(OrderStatus.CANCELLED), "CONFIRMED -> CANCELLED should be valid");

        // READY -> CANCELLED
        order.orderStatus = OrderStatus.READY;
        assertTrue(order.isValidTransition(OrderStatus.CANCELLED), "READY -> CANCELLED should be valid");
    }

    @Test
    void testUpdateStatusThrowsForInvalidTransition() {
        Order order = new Order("Test Customer");

        // Try invalid transition PENDING -> READY
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.updateStatus(OrderStatus.READY),
                "Should throw IllegalStateException for invalid transition"
        );

        assertTrue(exception.getMessage().contains("PENDING"),
                "Exception message should mention current status");
        assertTrue(exception.getMessage().contains("READY"),
                "Exception message should mention target status");
    }
}
