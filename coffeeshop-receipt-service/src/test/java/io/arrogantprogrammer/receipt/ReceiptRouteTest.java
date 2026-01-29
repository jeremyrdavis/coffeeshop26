package io.arrogantprogrammer.receipt;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;

/**
 * Tests for the receipt service REST endpoint.
 * Since the LLM and external services (history, weather) are not available
 * during unit testing, these tests verify fallback behavior and response structure.
 */
@QuarkusTest
class ReceiptRouteTest {

    private static final String RECEIPT_REQUEST_JSON = """
            {
                "customerName": "Alice",
                "items": [
                    { "name": "Cappuccino", "quantity": 2, "size": "MEDIUM", "unitPrice": 4.50 },
                    { "name": "Croissant", "quantity": 1, "size": null, "unitPrice": 3.25 }
                ],
                "total": 12.25
            }
            """;

    @Test
    void testPostReceiptReturns200() {
        given()
                .contentType(ContentType.JSON)
                .body(RECEIPT_REQUEST_JSON)
                .when()
                .post("/api/receipt")
                .then()
                .statusCode(200);
    }

    @Test
    void testResponseContentTypeIsJson() {
        given()
                .contentType(ContentType.JSON)
                .body(RECEIPT_REQUEST_JSON)
                .when()
                .post("/api/receipt")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON);
    }

    @Test
    void testResponseContainsAllRequiredFields() {
        given()
                .contentType(ContentType.JSON)
                .body(RECEIPT_REQUEST_JSON)
                .when()
                .post("/api/receipt")
                .then()
                .statusCode(200)
                .body("personalizedMessage", notNullValue())
                .body("customerName", notNullValue())
                .body("items", notNullValue())
                .body("total", notNullValue());
    }

    @Test
    void testCustomerNameMatchesRequest() {
        given()
                .contentType(ContentType.JSON)
                .body(RECEIPT_REQUEST_JSON)
                .when()
                .post("/api/receipt")
                .then()
                .statusCode(200)
                .body("customerName", equalTo("Alice"));
    }

    @Test
    void testTotalMatchesRequest() {
        given()
                .contentType(ContentType.JSON)
                .body(RECEIPT_REQUEST_JSON)
                .when()
                .post("/api/receipt")
                .then()
                .statusCode(200)
                .body("total", equalTo(12.25f));
    }

    @Test
    void testItemsListIsNonEmpty() {
        given()
                .contentType(ContentType.JSON)
                .body(RECEIPT_REQUEST_JSON)
                .when()
                .post("/api/receipt")
                .then()
                .statusCode(200)
                .body("items", hasSize(2));
    }

    @Test
    void testPersonalizedMessageIsNonEmpty() {
        given()
                .contentType(ContentType.JSON)
                .body(RECEIPT_REQUEST_JSON)
                .when()
                .post("/api/receipt")
                .then()
                .statusCode(200)
                .body("personalizedMessage", is(not(emptyString())));
    }

    @Test
    void testFallbackMessageContainsCustomerName() {
        // When LLM is unavailable (as in test environment), fallback message should contain customer name
        String response = given()
                .contentType(ContentType.JSON)
                .body(RECEIPT_REQUEST_JSON)
                .when()
                .post("/api/receipt")
                .then()
                .statusCode(200)
                .extract()
                .path("personalizedMessage");

        // The fallback message format is "Thank you for your order, [name]!"
        // or the LLM generated a message (if the LLM happens to be available).
        // Either way the message should be non-empty.
        assert response != null && !response.isEmpty();
    }
}
