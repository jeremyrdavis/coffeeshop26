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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Integration tests for end-to-end order workflows.
 * Tests complete business scenarios involving OrderService and domain entities.
 */
@QuarkusTest
class OrderIntegrationTest {

    @Inject
    OrderService orderService;

    @Test
    @Transactional
    void testEndToEndOrderCreationWithBothDrinkAndPastryItems() {
        // Create drink with multiple sizes
        Map<Size, BigDecimal> drinkPrices = new HashMap<>();
        drinkPrices.put(Size.SMALL, new BigDecimal("3.00"));
        drinkPrices.put(Size.MEDIUM, new BigDecimal("4.00"));
        drinkPrices.put(Size.LARGE, new BigDecimal("5.00"));
        Drink latte = new Drink("Integration Latte", "Rich espresso with milk", drinkPrices);
        latte.persist();

        // Create pastry
        Pastry croissant = new Pastry("Integration Croissant", "Buttery pastry", new BigDecimal("3.50"), false, false);
        croissant.persist();

        // Create order with both drink and pastry
        List<CreateOrderLineItemCommand> commands = List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, latte.id, 2, Size.MEDIUM),
                new CreateOrderLineItemCommand(ItemType.PASTRY, croissant.id, 1, null)
        );

        Order order = orderService.createOrder("Integration Test Customer", commands);

        // Verify complete order structure
        assertEquals(2, order.lineItems.size(), "Order should have 2 line items");
        assertEquals(OrderStatus.PENDING, order.orderStatus);

        // Verify line items contain correct denormalized data
        var drinkItem = order.lineItems.stream()
                .filter(li -> li.itemType == ItemType.DRINK)
                .findFirst()
                .orElseThrow();
        assertEquals("Integration Latte", drinkItem.itemName);
        assertEquals(Size.MEDIUM, drinkItem.size);
        assertEquals(new BigDecimal("4.00"), drinkItem.unitPrice);

        var pastryItem = order.lineItems.stream()
                .filter(li -> li.itemType == ItemType.PASTRY)
                .findFirst()
                .orElseThrow();
        assertEquals("Integration Croissant", pastryItem.itemName);
        assertEquals(new BigDecimal("3.50"), pastryItem.unitPrice);

        // Verify total: (2 * 4.00) + (1 * 3.50) = 11.50
        assertEquals(new BigDecimal("11.50"), order.total);
    }

    @Test
    @Transactional
    void testOrderCreationWithMultipleLineItemsCalculatesCorrectTotal() {
        // Create multiple drinks
        Map<Size, BigDecimal> espressoPrices = new HashMap<>();
        espressoPrices.put(Size.SMALL, new BigDecimal("2.50"));
        Drink espresso = new Drink("Espresso", "Strong coffee", espressoPrices);
        espresso.persist();

        Map<Size, BigDecimal> mochaPrice = new HashMap<>();
        mochaPrice.put(Size.LARGE, new BigDecimal("5.50"));
        Drink mocha = new Drink("Mocha", "Chocolate coffee", mochaPrice);
        mocha.persist();

        // Create multiple pastries
        Pastry muffin = new Pastry("Muffin", "Blueberry", new BigDecimal("4.25"), false, false);
        muffin.persist();

        Pastry scone = new Pastry("Scone", "Cranberry", new BigDecimal("3.75"), false, false);
        scone.persist();

        // Create order with 4 line items
        List<CreateOrderLineItemCommand> commands = List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, espresso.id, 3, Size.SMALL),   // 3 * 2.50 = 7.50
                new CreateOrderLineItemCommand(ItemType.DRINK, mocha.id, 1, Size.LARGE),      // 1 * 5.50 = 5.50
                new CreateOrderLineItemCommand(ItemType.PASTRY, muffin.id, 2, null),          // 2 * 4.25 = 8.50
                new CreateOrderLineItemCommand(ItemType.PASTRY, scone.id, 4, null)            // 4 * 3.75 = 15.00
        );

        Order order = orderService.createOrder("Multiple Items Customer", commands);

        // Total: 7.50 + 5.50 + 8.50 + 15.00 = 36.50
        assertEquals(new BigDecimal("36.50"), order.total);
        assertEquals(4, order.lineItems.size());
    }

    @Test
    @Transactional
    void testFullStatusProgressionFromPendingToCompleted() {
        // Create drink and order
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.MEDIUM, new BigDecimal("4.00"));
        Drink drink = new Drink("Status Progression Drink", "Description", prices);
        drink.persist();

        List<CreateOrderLineItemCommand> commands = List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, drink.id, 1, Size.MEDIUM)
        );

        Order order = orderService.createOrder("Status Progression Customer", commands);
        assertEquals(OrderStatus.PENDING, order.orderStatus);

        // Progress through all states
        order = orderService.updateOrderStatus(order.id, OrderStatus.CONFIRMED);
        assertEquals(OrderStatus.CONFIRMED, order.orderStatus);

        order = orderService.updateOrderStatus(order.id, OrderStatus.READY);
        assertEquals(OrderStatus.READY, order.orderStatus);

        order = orderService.updateOrderStatus(order.id, OrderStatus.COMPLETED);
        assertEquals(OrderStatus.COMPLETED, order.orderStatus);
    }

    @Test
    @Transactional
    void testCancellationFromPendingState() {
        // Create drink and order
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.SMALL, new BigDecimal("3.00"));
        Drink drink = new Drink("Cancel Pending Drink", "Description", prices);
        drink.persist();

        List<CreateOrderLineItemCommand> commands = List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, drink.id, 1, Size.SMALL)
        );

        Order order = orderService.createOrder("Cancel Pending Customer", commands);
        assertEquals(OrderStatus.PENDING, order.orderStatus);

        // Cancel from PENDING state
        order = orderService.updateOrderStatus(order.id, OrderStatus.CANCELLED);
        assertEquals(OrderStatus.CANCELLED, order.orderStatus);
    }

    @Test
    @Transactional
    void testCancellationFromConfirmedState() {
        // Create drink and order
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.SMALL, new BigDecimal("3.00"));
        Drink drink = new Drink("Cancel Confirmed Drink", "Description", prices);
        drink.persist();

        List<CreateOrderLineItemCommand> commands = List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, drink.id, 1, Size.SMALL)
        );

        Order order = orderService.createOrder("Cancel Confirmed Customer", commands);

        // Progress to CONFIRMED then cancel
        order = orderService.updateOrderStatus(order.id, OrderStatus.CONFIRMED);
        assertEquals(OrderStatus.CONFIRMED, order.orderStatus);

        order = orderService.updateOrderStatus(order.id, OrderStatus.CANCELLED);
        assertEquals(OrderStatus.CANCELLED, order.orderStatus);
    }

    @Test
    @Transactional
    void testCompletedOrdersCannotBeCancelled() {
        // Create drink and order
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.MEDIUM, new BigDecimal("4.00"));
        Drink drink = new Drink("Cannot Cancel Completed Drink", "Description", prices);
        drink.persist();

        List<CreateOrderLineItemCommand> commands = List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, drink.id, 1, Size.MEDIUM)
        );

        Order order = orderService.createOrder("Cannot Cancel Customer", commands);

        // Progress to COMPLETED
        orderService.updateOrderStatus(order.id, OrderStatus.CONFIRMED);
        orderService.updateOrderStatus(order.id, OrderStatus.READY);
        Order completedOrder = orderService.updateOrderStatus(order.id, OrderStatus.COMPLETED);
        assertEquals(OrderStatus.COMPLETED, completedOrder.orderStatus);

        // Try to cancel - should fail
        assertThrows(IllegalStateException.class,
                () -> orderService.updateOrderStatus(order.id, OrderStatus.CANCELLED),
                "Should not be able to cancel a completed order");
    }
}
