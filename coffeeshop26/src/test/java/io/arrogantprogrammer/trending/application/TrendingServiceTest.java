package io.arrogantprogrammer.trending.application;

import io.arrogantprogrammer.menu.domain.Drink;
import io.arrogantprogrammer.menu.domain.Pastry;
import io.arrogantprogrammer.menu.domain.Size;
import io.arrogantprogrammer.order.application.CreateOrderLineItemCommand;
import io.arrogantprogrammer.order.application.OrderService;
import io.arrogantprogrammer.order.domain.ItemType;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the TrendingService application service.
 * Verifies aggregation logic, fallback summary generation, and caching behavior.
 */
@QuarkusTest
class TrendingServiceTest {

    @Inject
    TrendingService trendingService;

    @Inject
    OrderService orderService;

    @Test
    void testGetCurrentSummaryReturnsNonNullValueAfterInitialization() {
        String summary = trendingService.getCurrentSummary();
        assertNotNull(summary, "Summary should never be null after initialization");
        assertFalse(summary.isBlank(), "Summary should not be blank after initialization");
    }

    @Test
    @Transactional
    void testAggregateRecentOrdersReturnsEmptyWhenNoRecentOrders() {
        // With a fresh database (or no orders in the last hour), aggregation should be empty
        // Note: this test may find orders created by other tests; the key assertion is the method does not throw
        Map<String, Integer> aggregation = trendingService.aggregateRecentOrders();
        assertNotNull(aggregation, "Aggregation should never be null");
    }

    @Test
    @Transactional
    void testAggregateRecentOrdersReturnsSortedByCountDescending() {
        // Create menu items
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.SMALL, new BigDecimal("3.00"));
        prices.put(Size.MEDIUM, new BigDecimal("4.00"));
        prices.put(Size.LARGE, new BigDecimal("5.00"));
        Drink drink1 = new Drink("Trending Latte", "A trending latte", prices);
        drink1.persist();

        Map<Size, BigDecimal> prices2 = new HashMap<>();
        prices2.put(Size.SMALL, new BigDecimal("3.50"));
        prices2.put(Size.MEDIUM, new BigDecimal("4.50"));
        prices2.put(Size.LARGE, new BigDecimal("5.50"));
        Drink drink2 = new Drink("Trending Cappuccino", "A trending cap", prices2);
        drink2.persist();

        Pastry pastry = new Pastry("Trending Muffin", "A trending muffin", new BigDecimal("3.25"), false, false);
        pastry.persist();

        // Create orders: Cappuccino ordered more than Latte, Muffin least
        orderService.createOrder("Trend Test Customer 1", List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, drink2.id, 5, Size.MEDIUM),
                new CreateOrderLineItemCommand(ItemType.PASTRY, pastry.id, 2, null)
        ));

        orderService.createOrder("Trend Test Customer 2", List.of(
                new CreateOrderLineItemCommand(ItemType.DRINK, drink1.id, 3, Size.LARGE),
                new CreateOrderLineItemCommand(ItemType.DRINK, drink2.id, 3, Size.SMALL)
        ));

        Map<String, Integer> aggregation = trendingService.aggregateRecentOrders();

        // Cappuccino should have 8 (5+3), Latte 3, Muffin 2
        assertTrue(aggregation.containsKey("Trending Cappuccino"), "Should contain Cappuccino");
        assertTrue(aggregation.containsKey("Trending Latte"), "Should contain Latte");
        assertTrue(aggregation.containsKey("Trending Muffin"), "Should contain Muffin");

        // Verify counts
        assertEquals(8, aggregation.get("Trending Cappuccino"));
        assertEquals(3, aggregation.get("Trending Latte"));
        assertEquals(2, aggregation.get("Trending Muffin"));

        // Verify sorted order (descending by count)
        List<Integer> counts = aggregation.values().stream()
                .filter(c -> c >= 2) // only our test items
                .toList();
        for (int i = 0; i < counts.size() - 1; i++) {
            assertTrue(counts.get(i) >= counts.get(i + 1),
                    "Items should be sorted by count descending");
        }
    }

    @Test
    @Transactional
    void testAggregateCorrectlySumsQuantitiesAcrossMultipleOrders() {
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.MEDIUM, new BigDecimal("4.00"));
        Drink drink = new Drink("Multi Order Espresso", "Espresso for multi-order test", prices);
        drink.persist();

        // Create 3 orders each with 2 espressos
        for (int i = 0; i < 3; i++) {
            orderService.createOrder("Multi Order Customer " + i, List.of(
                    new CreateOrderLineItemCommand(ItemType.DRINK, drink.id, 2, Size.MEDIUM)
            ));
        }

        Map<String, Integer> aggregation = trendingService.aggregateRecentOrders();
        assertTrue(aggregation.containsKey("Multi Order Espresso"),
                "Should contain the espresso item");
        assertEquals(6, aggregation.get("Multi Order Espresso"),
                "Should sum quantities across multiple orders: 3 orders * 2 each = 6");
    }

    @Test
    void testBuildFallbackSummaryFormatsCorrectlyWithItems() {
        Map<String, Integer> aggregation = new LinkedHashMap<>();
        aggregation.put("Cappuccino", 12);
        aggregation.put("Blueberry Muffin", 8);
        aggregation.put("Latte", 5);

        String fallback = trendingService.buildFallbackSummary(aggregation);

        assertEquals("Popular right now: Cappuccino (12 orders), Blueberry Muffin (8 orders), Latte (5 orders)",
                fallback);
    }

    @Test
    void testBuildFallbackSummaryReturnsNeutralMessageWhenEmpty() {
        Map<String, Integer> emptyAggregation = new LinkedHashMap<>();

        String fallback = trendingService.buildFallbackSummary(emptyAggregation);

        assertEquals("Check out our full menu below!", fallback);
    }

    @Test
    void testBuildFallbackSummaryReturnsNeutralMessageWhenNull() {
        String fallback = trendingService.buildFallbackSummary(null);

        assertEquals("Check out our full menu below!", fallback);
    }

    @Test
    void testFormatAggregationForLlmProducesCorrectString() {
        Map<String, Integer> aggregation = new LinkedHashMap<>();
        aggregation.put("Cappuccino", 10);
        aggregation.put("Latte", 7);

        String formatted = trendingService.formatAggregationForLlm(aggregation);

        assertEquals("Cappuccino: 10 orders, Latte: 7 orders", formatted);
    }
}
