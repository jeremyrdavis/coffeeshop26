package io.arrogantprogrammer.order.infrastructure;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Tests for OrderResource endpoints.
 * Verifies order creation and retrieval operations.
 */
@QuarkusTest
class OrderResourceTest {

    // ========== POST /api/orders Tests ==========

    @Test
    void testCreateOrderReturns201WithOrderDTO() {
        // First create a drink to use in the order
        String drinkJson = """
                {
                    "name": "Test Latte",
                    "description": "A test latte",
                    "prices": {
                        "SMALL": 3.50,
                        "MEDIUM": 4.50,
                        "LARGE": 5.50
                    }
                }
                """;

        Integer drinkId = given()
                .contentType(ContentType.JSON)
                .body(drinkJson)
                .when()
                .post("/api/admin/menu/drinks")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Create order with the drink
        String orderJson = """
                {
                    "customerName": "Alice",
                    "lineItems": [
                        { "itemType": "DRINK", "itemId": %d, "quantity": 2, "size": "MEDIUM" }
                    ]
                }
                """.formatted(drinkId);

        given()
                .contentType(ContentType.JSON)
                .body(orderJson)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(201)
                .header("Location", containsString("/api/orders/"))
                .body("id", notNullValue())
                .body("customerName", equalTo("Alice"))
                .body("orderStatus", equalTo("PENDING"))
                .body("total", equalTo(9.00f))
                .body("lineItems", hasSize(1))
                .body("lineItems[0].itemType", equalTo("DRINK"))
                .body("lineItems[0].itemName", equalTo("Test Latte"))
                .body("lineItems[0].quantity", equalTo(2))
                .body("lineItems[0].size", equalTo("MEDIUM"))
                .body("lineItems[0].unitPrice", equalTo(4.50f));
    }

    @Test
    void testCreateOrderIncludesLocationHeader() {
        // First create a pastry to use in the order
        String pastryJson = """
                {
                    "name": "Test Croissant",
                    "description": "A test croissant",
                    "price": 3.25,
                    "isVegan": false,
                    "isGlutenFree": false
                }
                """;

        Integer pastryId = given()
                .contentType(ContentType.JSON)
                .body(pastryJson)
                .when()
                .post("/api/admin/menu/pastries")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Create order with the pastry
        String orderJson = """
                {
                    "customerName": "Bob",
                    "lineItems": [
                        { "itemType": "PASTRY", "itemId": %d, "quantity": 1 }
                    ]
                }
                """.formatted(pastryId);

        String orderId = given()
                .contentType(ContentType.JSON)
                .body(orderJson)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(201)
                .header("Location", containsString("/api/orders/"))
                .extract()
                .path("id");

        // Verify the Location header contains the order ID
        given()
                .contentType(ContentType.JSON)
                .body(orderJson)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(201)
                .header("Location", matchesRegex(".*\\/api\\/orders\\/[a-f0-9\\-]+"));
    }

    @Test
    void testCreateOrderReturns500ForEmptyCustomerName() {
        // Note: OrderService throws IllegalArgumentException for empty customer name,
        // which maps to 500 by default in Quarkus (no custom exception mappers per spec)
        String orderJson = """
                {
                    "customerName": "",
                    "lineItems": [
                        { "itemType": "DRINK", "itemId": 1, "quantity": 1, "size": "SMALL" }
                    ]
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(orderJson)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(500);
    }

    @Test
    void testCreateOrderReturns500ForMissingLineItems() {
        // Note: OrderService throws IllegalArgumentException for missing line items,
        // which maps to 500 by default in Quarkus (no custom exception mappers per spec)
        String orderJson = """
                {
                    "customerName": "Alice",
                    "lineItems": []
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(orderJson)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(500);
    }

    @Test
    void testCreateOrderReturns500ForNonExistentMenuItem() {
        // Note: OrderService throws IllegalStateException for non-existent menu items,
        // which maps to 500 by default in Quarkus
        String orderJson = """
                {
                    "customerName": "Alice",
                    "lineItems": [
                        { "itemType": "DRINK", "itemId": 999999, "quantity": 1, "size": "SMALL" }
                    ]
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(orderJson)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(500);
    }

    // ========== GET /api/orders/{id} Tests ==========

    @Test
    void testGetOrderByIdReturns200WithOrderDTO() {
        // First create a pastry
        String pastryJson = """
                {
                    "name": "Test Muffin",
                    "description": "A test muffin",
                    "price": 2.75,
                    "isVegan": true,
                    "isGlutenFree": false
                }
                """;

        Integer pastryId = given()
                .contentType(ContentType.JSON)
                .body(pastryJson)
                .when()
                .post("/api/admin/menu/pastries")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Create an order
        String orderJson = """
                {
                    "customerName": "Charlie",
                    "lineItems": [
                        { "itemType": "PASTRY", "itemId": %d, "quantity": 3 }
                    ]
                }
                """.formatted(pastryId);

        String orderId = given()
                .contentType(ContentType.JSON)
                .body(orderJson)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Get the order by ID
        given()
                .when()
                .get("/api/orders/" + orderId)
                .then()
                .statusCode(200)
                .body("id", equalTo(orderId))
                .body("customerName", equalTo("Charlie"))
                .body("orderStatus", equalTo("PENDING"))
                .body("total", equalTo(8.25f))
                .body("lineItems", hasSize(1))
                .body("lineItems[0].itemName", equalTo("Test Muffin"));
    }

    @Test
    void testGetOrderByIdReturns404ForNonExistentOrder() {
        String nonExistentId = UUID.randomUUID().toString();

        given()
                .when()
                .get("/api/orders/" + nonExistentId)
                .then()
                .statusCode(404);
    }

    // ========== GET /api/orders Tests ==========

    @Test
    void testGetAllOrdersReturns200WithListOfOrderDTOs() {
        // First create a pastry
        String pastryJson = """
                {
                    "name": "Test Danish",
                    "description": "A test danish",
                    "price": 3.00,
                    "isVegan": false,
                    "isGlutenFree": false
                }
                """;

        Integer pastryId = given()
                .contentType(ContentType.JSON)
                .body(pastryJson)
                .when()
                .post("/api/admin/menu/pastries")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Create an order to ensure at least one exists
        String orderJson = """
                {
                    "customerName": "Dave",
                    "lineItems": [
                        { "itemType": "PASTRY", "itemId": %d, "quantity": 1 }
                    ]
                }
                """.formatted(pastryId);

        given()
                .contentType(ContentType.JSON)
                .body(orderJson)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(201);

        // Get all orders
        given()
                .when()
                .get("/api/orders")
                .then()
                .statusCode(200)
                .body("$", hasSize(greaterThan(0)));
    }
}
