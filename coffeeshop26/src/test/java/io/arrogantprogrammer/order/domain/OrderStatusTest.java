package io.arrogantprogrammer.order.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for the OrderStatus enum.
 */
class OrderStatusTest {

    @Test
    void testOrderStatusEnumValuesExist() {
        // Verify all five status values exist
        OrderStatus[] statuses = OrderStatus.values();
        assertEquals(5, statuses.length, "OrderStatus enum should have exactly 5 values");

        // Verify each specific value exists and can be retrieved
        assertNotNull(OrderStatus.valueOf("PENDING"), "PENDING status should exist");
        assertNotNull(OrderStatus.valueOf("CONFIRMED"), "CONFIRMED status should exist");
        assertNotNull(OrderStatus.valueOf("READY"), "READY status should exist");
        assertNotNull(OrderStatus.valueOf("COMPLETED"), "COMPLETED status should exist");
        assertNotNull(OrderStatus.valueOf("CANCELLED"), "CANCELLED status should exist");
    }

    @Test
    void testOrderStatusEnumOrder() {
        // Verify the ordinal order of enum values matches expected lifecycle
        assertEquals(0, OrderStatus.PENDING.ordinal(), "PENDING should be first");
        assertEquals(1, OrderStatus.CONFIRMED.ordinal(), "CONFIRMED should be second");
        assertEquals(2, OrderStatus.READY.ordinal(), "READY should be third");
        assertEquals(3, OrderStatus.COMPLETED.ordinal(), "COMPLETED should be fourth");
        assertEquals(4, OrderStatus.CANCELLED.ordinal(), "CANCELLED should be fifth");
    }
}
