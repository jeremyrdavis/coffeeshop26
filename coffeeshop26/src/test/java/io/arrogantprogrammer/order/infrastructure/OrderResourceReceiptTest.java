package io.arrogantprogrammer.order.infrastructure;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Tests for the modified OrderResource that enriches order responses
 * with a personalized receipt message from the receipt service.
 * Since the receipt service is not running during unit tests,
 * these tests verify the fallback behavior.
 */
@QuarkusTest
class OrderResourceReceiptTest {

    /**
     * Helper method to create a drink and return its ID.
     */
    private Integer createDrink() {
        String drinkJson = """
                {
                    "name": "Receipt Test Latte",
                    "description": "A test latte for receipt tests",
                    "prices": {
                        "SMALL": 3.50,
                        "MEDIUM": 4.50,
                        "LARGE": 5.50
                    }
                }
                """;

        return given()
                .contentType(ContentType.JSON)
                .body(drinkJson)
                .when()
                .post("/api/admin/menu/drinks")
                .then()
                .statusCode(201)
                .extract()
                .path("id");
    }

    @Test
    void testCreateOrderReturns201WithPersonalizedMessage() {
        Integer drinkId = createDrink();

        String orderJson = """
                {
                    "customerName": "ReceiptAlice",
                    "lineItems": [
                        { "itemType": "DRINK", "itemId": %d, "quantity": 1, "size": "MEDIUM" }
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
                .body("personalizedMessage", notNullValue());
    }

    @Test
    void testCreateOrderResponseIncludesPersonalizedMessageField() {
        Integer drinkId = createDrink();

        String orderJson = """
                {
                    "customerName": "ReceiptBob",
                    "lineItems": [
                        { "itemType": "DRINK", "itemId": %d, "quantity": 2, "size": "LARGE" }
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
                .body("personalizedMessage", is(not(emptyString())));
    }

    @Test
    void testFallbackMessageWhenReceiptServiceUnavailable() {
        // Receipt service is not running during tests, so fallback is expected
        Integer drinkId = createDrink();

        String orderJson = """
                {
                    "customerName": "ReceiptCharlie",
                    "lineItems": [
                        { "itemType": "DRINK", "itemId": %d, "quantity": 1, "size": "SMALL" }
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
                .body("personalizedMessage", equalTo("Thank you for your order!"));
    }

    @Test
    void testExistingOrderFieldsStillPresent() {
        Integer drinkId = createDrink();

        String orderJson = """
                {
                    "customerName": "ReceiptDave",
                    "lineItems": [
                        { "itemType": "DRINK", "itemId": %d, "quantity": 1, "size": "MEDIUM" }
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
                .body("id", notNullValue())
                .body("customerName", equalTo("ReceiptDave"))
                .body("orderStatus", equalTo("PENDING"))
                .body("total", notNullValue())
                .body("createdAt", notNullValue())
                .body("lineItems", hasSize(1));
    }

    @Test
    void testLocationHeaderStillPresent() {
        Integer drinkId = createDrink();

        String orderJson = """
                {
                    "customerName": "ReceiptEve",
                    "lineItems": [
                        { "itemType": "DRINK", "itemId": %d, "quantity": 1, "size": "SMALL" }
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
                .header("Location", containsString("/api/orders/"));
    }
}
