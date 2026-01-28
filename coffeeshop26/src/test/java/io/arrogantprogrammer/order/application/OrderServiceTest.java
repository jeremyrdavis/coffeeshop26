package io.arrogantprogrammer.order.application;

import io.arrogantprogrammer.menu.domain.Drink;
import io.arrogantprogrammer.menu.domain.Pastry;
import io.arrogantprogrammer.menu.domain.Size;
import io.arrogantprogrammer.order.domain.ItemType;
import io.arrogantprogrammer.order.domain.Order;
import io.arrogantprogrammer.order.domain.OrderStatus;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the OrderService application service.
 */
@QuarkusTest
class OrderServiceTest {

    @Inject
    OrderService orderService;

    @Test
    @Transactional
    void testCreateOrderSuccessfullyCreatesOrderWithLineItems() {
        // Create test drink
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.SMALL, new BigDecimal("3.00"));
        prices.put(Size.MEDIUM, new BigDecimal("3.50"));
        Drink drink = new Drink("Test Latte", "Test description", prices);
        drink.persist();

        // Create order with line item
        List<CreateOrderLineItemCommand> commands = List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, drink.id, 2, Size.MEDIUM)
        );

        Order order = orderService.createOrder("Test Customer", commands);

        // Verify order is created
        assertNotNull(order, "Order should be created");
        assertNotNull(order.id, "Order should have a UUID");
        assertEquals("Test Customer", order.customerName);
        assertEquals(OrderStatus.PENDING, order.orderStatus);
        assertEquals(1, order.lineItems.size());
        assertEquals(new BigDecimal("7.00"), order.total); // 2 * 3.50 = 7.00
    }

    @Test
    @Transactional
    void testCreateOrderThrowsExceptionWhenNoLineItemsProvided() {
        // Try to create order with no line items
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder("Test Customer", List.of())
        );

        assertTrue(exception.getMessage().contains("at least one line item"),
                "Exception should mention line items requirement");
    }

    @Test
    @Transactional
    void testCreateOrderThrowsExceptionForInvalidCustomerName() {
        // Create test drink
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.SMALL, new BigDecimal("3.00"));
        Drink drink = new Drink("Test Drink", "Description", prices);
        drink.persist();

        List<CreateOrderLineItemCommand> commands = List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, drink.id, 1, Size.SMALL)
        );

        // Test null customer name
        assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder(null, commands),
                "Should throw for null customer name");

        // Test empty customer name
        assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder("", commands),
                "Should throw for empty customer name");

        // Test whitespace-only customer name
        assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder("   ", commands),
                "Should throw for whitespace-only customer name");
    }

    @Test
    @Transactional
    void testCreateOrderCapturesPricesFromMenuServiceAndCalculatesTotal() {
        // Create drink with specific price
        Map<Size, BigDecimal> drinkPrices = new HashMap<>();
        drinkPrices.put(Size.LARGE, new BigDecimal("5.25"));
        Drink drink = new Drink("Mocha", "Chocolate coffee", drinkPrices);
        drink.persist();

        // Create pastry with specific price
        Pastry pastry = new Pastry("Muffin", "Blueberry muffin", new BigDecimal("4.00"), false, false);
        pastry.persist();

        // Create order with both items
        List<CreateOrderLineItemCommand> commands = List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, drink.id, 2, Size.LARGE),
                new CreateOrderLineItemCommand(ItemType.PASTRY, pastry.id, 3, null)
        );

        Order order = orderService.createOrder("Price Test Customer", commands);

        // Verify prices were captured and total calculated correctly
        // Drink: 2 * 5.25 = 10.50
        // Pastry: 3 * 4.00 = 12.00
        // Total: 22.50
        assertEquals(new BigDecimal("22.50"), order.total);
        assertEquals(2, order.lineItems.size());
    }

    @Test
    @Transactional
    void testUpdateOrderStatusSuccessfullyTransitionsValidStates() {
        // Create test drink and order
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.SMALL, new BigDecimal("2.50"));
        Drink drink = new Drink("Status Test Drink", "Description", prices);
        drink.persist();

        List<CreateOrderLineItemCommand> commands = List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, drink.id, 1, Size.SMALL)
        );

        Order order = orderService.createOrder("Status Test Customer", commands);
        UUID orderId = order.id;

        // Transition PENDING -> CONFIRMED
        Order updatedOrder = orderService.updateOrderStatus(orderId, OrderStatus.CONFIRMED);
        assertEquals(OrderStatus.CONFIRMED, updatedOrder.orderStatus);

        // Transition CONFIRMED -> READY
        updatedOrder = orderService.updateOrderStatus(orderId, OrderStatus.READY);
        assertEquals(OrderStatus.READY, updatedOrder.orderStatus);
    }

    @Test
    @Transactional
    void testUpdateOrderStatusThrowsIllegalStateExceptionForInvalidTransition() {
        // Create test drink and order
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.SMALL, new BigDecimal("2.50"));
        Drink drink = new Drink("Invalid Transition Drink", "Description", prices);
        drink.persist();

        List<CreateOrderLineItemCommand> commands = List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, drink.id, 1, Size.SMALL)
        );

        Order order = orderService.createOrder("Invalid Transition Customer", commands);
        UUID orderId = order.id;

        // Try invalid transition PENDING -> READY (skipping CONFIRMED)
        assertThrows(IllegalStateException.class,
                () -> orderService.updateOrderStatus(orderId, OrderStatus.READY),
                "Should throw for invalid transition");
    }

    @Test
    @Transactional
    void testGetOrderByIdReturnsOptionalWithOrderWhenFound() {
        // Create test drink and order
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.MEDIUM, new BigDecimal("4.00"));
        Drink drink = new Drink("GetById Test Drink", "Description", prices);
        drink.persist();

        List<CreateOrderLineItemCommand> commands = List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, drink.id, 1, Size.MEDIUM)
        );

        Order createdOrder = orderService.createOrder("GetById Customer", commands);

        // Retrieve order by ID
        Optional<Order> found = orderService.getOrderById(createdOrder.id);

        assertTrue(found.isPresent(), "Should find the order");
        assertEquals(createdOrder.id, found.get().id);
        assertEquals("GetById Customer", found.get().customerName);
    }

    @Test
    @Transactional
    void testGetOrderByIdReturnsEmptyOptionalWhenNotFound() {
        // Try to get order with non-existent UUID
        Optional<Order> found = orderService.getOrderById(UUID.randomUUID());

        assertFalse(found.isPresent(), "Should return empty Optional for non-existent order");
    }
}
