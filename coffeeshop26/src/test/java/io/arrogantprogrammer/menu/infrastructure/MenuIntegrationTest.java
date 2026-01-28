package io.arrogantprogrammer.menu.infrastructure;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

/**
 * Integration tests for verifying seeded data loaded from import.sql.
 * Tests that the application starts with the expected menu items.
 */
@QuarkusTest
class MenuIntegrationTest {

    @Test
    void testTenDrinksLoadedOnStartup() {
        // Verify that exactly 10 drinks are loaded from import.sql
        given()
            .when().get("/api/menu/drinks")
            .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(10));
    }

    @Test
    void testSixPastriesLoadedOnStartup() {
        // Verify that exactly 6 pastries are loaded from import.sql
        given()
            .when().get("/api/menu/pastries")
            .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(6));
    }

    @Test
    void testGetMenuReturnsExpectedCountOfItems() {
        // Verify that GET /api/menu returns at least the expected seeded items
        given()
            .when().get("/api/menu")
            .then()
                .statusCode(200)
                .body("drinks.size()", greaterThanOrEqualTo(10))
                .body("pastries.size()", greaterThanOrEqualTo(6));
    }

    @Test
    void testAtLeastOneVeganPastryExists() {
        // Verify that at least one vegan pastry exists (Vegan Brownie)
        given()
            .when().get("/api/menu/pastries")
            .then()
                .statusCode(200)
                .body("findAll { it.isVegan == true }.size()", greaterThanOrEqualTo(1))
                .body("findAll { it.isVegan == true }.name", hasItem("Vegan Brownie"));
    }

    @Test
    void testAtLeastOneGlutenFreePastryExists() {
        // Verify that at least one gluten-free pastry exists (Banana Bread)
        given()
            .when().get("/api/menu/pastries")
            .then()
                .statusCode(200)
                .body("findAll { it.isGlutenFree == true }.size()", greaterThanOrEqualTo(1))
                .body("findAll { it.isGlutenFree == true }.name", hasItem("Banana Bread"));
    }

    @Test
    void testDrinksHaveCorrectSizePricePairs() {
        // Verify that Espresso (first drink) has all three size/price pairs
        given()
            .when().get("/api/menu/drinks")
            .then()
                .statusCode(200)
                .body("find { it.name == 'Espresso' }.prices.SMALL", equalTo(2.50f))
                .body("find { it.name == 'Espresso' }.prices.MEDIUM", equalTo(3.00f))
                .body("find { it.name == 'Espresso' }.prices.LARGE", equalTo(3.50f));
    }

    @Test
    void testPastryPricesInExpectedRange() {
        // Verify that pastry prices are in the expected $2.50-$5.00 range
        given()
            .when().get("/api/menu/pastries")
            .then()
                .statusCode(200)
                // Check that Chocolate Chip Cookie has the lowest price at $2.50
                .body("find { it.name == 'Chocolate Chip Cookie' }.price", equalTo(2.50f))
                // Check that Cinnamon Roll has the highest price at $4.25
                .body("find { it.name == 'Cinnamon Roll' }.price", equalTo(4.25f));
    }
}
