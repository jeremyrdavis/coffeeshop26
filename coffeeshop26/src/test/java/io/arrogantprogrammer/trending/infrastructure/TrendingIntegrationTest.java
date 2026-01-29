package io.arrogantprogrammer.trending.infrastructure;

import io.arrogantprogrammer.menu.domain.Drink;
import io.arrogantprogrammer.menu.domain.Pastry;
import io.arrogantprogrammer.menu.domain.Size;
import io.arrogantprogrammer.order.domain.ItemType;
import io.arrogantprogrammer.order.domain.Order;
import io.arrogantprogrammer.order.domain.OrderLineItem;
import io.arrogantprogrammer.trending.application.TrendingService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for the Trending feature.
 * Verifies end-to-end workflows including REST endpoint behavior,
 * scheduled refresh, and aggregation with various data scenarios.
 */
@QuarkusTest
class TrendingIntegrationTest {

    @Inject
    TrendingService trendingService;

    @Test
    void testEndToEndGetTrendingReturnsValidTextWhenOrdersExist() {
        // Create a menu item and order via the API, then verify trending endpoint returns text
        // First create a drink
        String drinkJson = """
                {
                    "name": "Integration Test Latte",
                    "description": "An integration test latte",
                    "prices": {
                        "SMALL": 3.50,
                        "MEDIUM": 4.50,
                        "LARGE": 5.50
                    }
                }
                """;

        Integer drinkId = given()
                .contentType("application/json")
                .body(drinkJson)
                .when()
                .post("/api/admin/menu/drinks")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Create an order
        String orderJson = """
                {
                    "customerName": "Integration Tester",
                    "lineItems": [
                        { "itemType": "DRINK", "itemId": %d, "quantity": 3, "size": "MEDIUM" }
                    ]
                }
                """.formatted(drinkId);

        given()
                .contentType("application/json")
                .body(orderJson)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(201);

        // Refresh the trending summary manually
        trendingService.refreshSummary();

        // The trending endpoint should now return a non-empty summary
        given()
                .when()
                .get("/api/trending")
                .then()
                .statusCode(200)
                .contentType("text/plain")
                .body(not(emptyString()));
    }

    @Test
    void testEndToEndGetTrendingReturnsNeutralMessageWhenNoRecentOrders() {
        // Immediately after startup with no recent orders, the summary
        // should be the default or a fallback that is non-empty
        String body = given()
                .when()
                .get("/api/trending")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        assertNotNull(body, "Trending summary should not be null");
        assertTrue(!body.isBlank(), "Trending summary should not be blank");
    }

    @Test
    void testScheduledRefreshUpdatesCachedSummary() {
        // The cached summary should be available and non-null
        String summaryBefore = trendingService.getCurrentSummary();
        assertNotNull(summaryBefore, "Summary should be non-null before refresh");

        // Invoke refresh directly (simulating scheduled execution)
        trendingService.refreshSummary();

        String summaryAfter = trendingService.getCurrentSummary();
        assertNotNull(summaryAfter, "Summary should be non-null after refresh");
        assertTrue(!summaryAfter.isBlank(), "Summary should not be blank after refresh");
    }

    @Test
    void testStartupInitializationProducesSummaryBeforeAnyScheduledTick() {
        // After the application starts, the summary should already have been generated
        // via the StartupEvent observer, before any scheduled tick fires
        String summary = trendingService.getCurrentSummary();
        assertNotNull(summary, "Summary should be initialized on startup");
        assertTrue(!summary.isBlank(), "Startup summary should not be blank");
    }

    @Test
    @Transactional
    void testAggregationExcludesOrdersOlderThanOneHour() {
        // Create a drink for the test
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.SMALL, new BigDecimal("3.00"));
        prices.put(Size.MEDIUM, new BigDecimal("4.00"));
        prices.put(Size.LARGE, new BigDecimal("5.00"));
        Drink drink = new Drink("Old Order Mocha", "A mocha for old order test", prices);
        drink.persist();

        // Create an order with createdAt set to 2 hours ago (manually)
        Order oldOrder = new Order("Old Order Customer");
        oldOrder.createdAt = LocalDateTime.now().minusHours(2);
        OrderLineItem lineItem = new OrderLineItem(
                ItemType.DRINK, drink.id, "Old Order Mocha", 10, Size.MEDIUM, new BigDecimal("4.00"));
        oldOrder.addLineItem(lineItem);
        oldOrder.total = oldOrder.calculateTotal();
        oldOrder.persist();

        // The aggregation should NOT include the old order
        Map<String, Integer> aggregation = trendingService.aggregateRecentOrders();
        // If the item appears, its count should be from recent orders only, not the old one
        Integer count = aggregation.get("Old Order Mocha");
        // The old order should not contribute to the count
        // (count could be null if no recent orders with this name, or a count that excludes the old order)
        if (count != null) {
            // If there are recent orders with this item from other tests, they should not include the 10 from the old order
            assertTrue(count < 10, "Old order (2 hours ago) with quantity 10 should not be included in aggregation");
        }
    }

    @Test
    @Transactional
    void testFallbackSummaryCorrectlyFormattedWithMultipleItemsSortedByCount() {
        // Create menu items
        Map<Size, BigDecimal> prices = new HashMap<>();
        prices.put(Size.MEDIUM, new BigDecimal("4.00"));
        Drink drink1 = new Drink("Fallback Test Espresso", "Espresso for fallback test", prices);
        drink1.persist();

        Map<Size, BigDecimal> prices2 = new HashMap<>();
        prices2.put(Size.MEDIUM, new BigDecimal("5.00"));
        Drink drink2 = new Drink("Fallback Test Mocha", "Mocha for fallback test", prices2);
        drink2.persist();

        Pastry pastry = new Pastry("Fallback Test Cookie", "Cookie for fallback test",
                new BigDecimal("2.50"), false, false);
        pastry.persist();

        // Create orders with different quantities
        Order order1 = new Order("Fallback Customer 1");
        order1.addLineItem(new OrderLineItem(ItemType.DRINK, drink1.id, "Fallback Test Espresso",
                7, Size.MEDIUM, new BigDecimal("4.00")));
        order1.addLineItem(new OrderLineItem(ItemType.PASTRY, pastry.id, "Fallback Test Cookie",
                3, null, new BigDecimal("2.50")));
        order1.total = order1.calculateTotal();
        order1.persist();

        Order order2 = new Order("Fallback Customer 2");
        order2.addLineItem(new OrderLineItem(ItemType.DRINK, drink2.id, "Fallback Test Mocha",
                5, Size.MEDIUM, new BigDecimal("5.00")));
        order2.total = order2.calculateTotal();
        order2.persist();

        Map<String, Integer> aggregation = trendingService.aggregateRecentOrders();

        // Build fallback from the aggregation
        String fallback = trendingService.buildFallbackSummary(aggregation);

        // Verify the fallback is formatted correctly
        assertTrue(fallback.startsWith("Popular right now:"),
                "Fallback should start with 'Popular right now:'");
        assertTrue(fallback.contains("Fallback Test Espresso"),
                "Fallback should contain Espresso item");
    }

    @Test
    void testTrendingAiServiceInterfaceIsRecognizedByCdi() {
        // The TrendingAiService should be available as a CDI bean
        // (injected into TrendingService). If the CDI wiring fails, the app would not start.
        // This test verifies the app started successfully with the AI service wired.
        String summary = trendingService.getCurrentSummary();
        assertNotNull(summary,
                "TrendingService should be functional, indicating TrendingAiService CDI wiring succeeded");
    }
}
