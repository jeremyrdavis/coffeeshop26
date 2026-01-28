package io.arrogantprogrammer.menu.infrastructure;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Tests for AdminMenuResource endpoints.
 * Verifies CRUD operations for drinks and pastries via the admin API.
 */
@QuarkusTest
class AdminMenuResourceTest {

    // ========== Drink CRUD Tests ==========

    @Test
    void testCreateDrinkReturns201() {
        String drinkJson = """
                {
                    "name": "Admin Test Espresso",
                    "description": "Rich and bold test espresso",
                    "prices": {
                        "SMALL": 2.50,
                        "MEDIUM": 3.00,
                        "LARGE": 3.50
                    }
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(drinkJson)
                .when()
                .post("/api/admin/menu/drinks")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Admin Test Espresso"))
                .body("description", equalTo("Rich and bold test espresso"))
                .body("prices.SMALL", equalTo(2.50f))
                .body("prices.MEDIUM", equalTo(3.00f))
                .body("prices.LARGE", equalTo(3.50f));
    }

    @Test
    void testUpdateDrinkReturns200() {
        // First create a drink
        String createJson = """
                {
                    "name": "Original Drink",
                    "description": "Original description",
                    "prices": {
                        "SMALL": 2.00
                    }
                }
                """;

        Integer drinkId = given()
                .contentType(ContentType.JSON)
                .body(createJson)
                .when()
                .post("/api/admin/menu/drinks")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Then update it
        String updateJson = """
                {
                    "name": "Updated Drink",
                    "description": "Updated description",
                    "prices": {
                        "SMALL": 2.50,
                        "MEDIUM": 3.00
                    }
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(updateJson)
                .when()
                .put("/api/admin/menu/drinks/" + drinkId)
                .then()
                .statusCode(200)
                .body("id", equalTo(drinkId))
                .body("name", equalTo("Updated Drink"))
                .body("description", equalTo("Updated description"))
                .body("prices.SMALL", equalTo(2.50f))
                .body("prices.MEDIUM", equalTo(3.00f));
    }

    @Test
    void testUpdateDrinkReturns404WhenNotFound() {
        String updateJson = """
                {
                    "name": "Non-existent Drink",
                    "description": "Will not be found",
                    "prices": {
                        "SMALL": 2.00
                    }
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(updateJson)
                .when()
                .put("/api/admin/menu/drinks/999999")
                .then()
                .statusCode(404);
    }

    @Test
    void testDeleteDrinkReturns204OnSuccess() {
        // First create a drink
        String createJson = """
                {
                    "name": "Drink To Delete",
                    "description": "Will be deleted",
                    "prices": {
                        "SMALL": 2.00
                    }
                }
                """;

        Integer drinkId = given()
                .contentType(ContentType.JSON)
                .body(createJson)
                .when()
                .post("/api/admin/menu/drinks")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Then delete it
        given()
                .when()
                .delete("/api/admin/menu/drinks/" + drinkId)
                .then()
                .statusCode(204);
    }

    // ========== Pastry CRUD Tests ==========

    @Test
    void testCreatePastryReturns201() {
        String pastryJson = """
                {
                    "name": "Admin Test Croissant",
                    "description": "Flaky and buttery test croissant",
                    "price": 3.50,
                    "isVegan": false,
                    "isGlutenFree": false
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(pastryJson)
                .when()
                .post("/api/admin/menu/pastries")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Admin Test Croissant"))
                .body("description", equalTo("Flaky and buttery test croissant"))
                .body("price", equalTo(3.50f))
                .body("isVegan", equalTo(false))
                .body("isGlutenFree", equalTo(false));
    }

    @Test
    void testUpdatePastryReturns200() {
        // First create a pastry
        String createJson = """
                {
                    "name": "Original Pastry",
                    "description": "Original description",
                    "price": 3.00,
                    "isVegan": false,
                    "isGlutenFree": false
                }
                """;

        Integer pastryId = given()
                .contentType(ContentType.JSON)
                .body(createJson)
                .when()
                .post("/api/admin/menu/pastries")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Then update it
        String updateJson = """
                {
                    "name": "Updated Pastry",
                    "description": "Updated description",
                    "price": 4.00,
                    "isVegan": true,
                    "isGlutenFree": true
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(updateJson)
                .when()
                .put("/api/admin/menu/pastries/" + pastryId)
                .then()
                .statusCode(200)
                .body("id", equalTo(pastryId))
                .body("name", equalTo("Updated Pastry"))
                .body("description", equalTo("Updated description"))
                .body("price", equalTo(4.00f))
                .body("isVegan", equalTo(true))
                .body("isGlutenFree", equalTo(true));
    }

    @Test
    void testDeletePastryReturns204OnSuccess() {
        // First create a pastry
        String createJson = """
                {
                    "name": "Pastry To Delete",
                    "description": "Will be deleted",
                    "price": 3.00,
                    "isVegan": false,
                    "isGlutenFree": false
                }
                """;

        Integer pastryId = given()
                .contentType(ContentType.JSON)
                .body(createJson)
                .when()
                .post("/api/admin/menu/pastries")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Then delete it
        given()
                .when()
                .delete("/api/admin/menu/pastries/" + pastryId)
                .then()
                .statusCode(204);
    }

    @Test
    void testDeletePastryReturns404WhenNotFound() {
        given()
                .when()
                .delete("/api/admin/menu/pastries/999999")
                .then()
                .statusCode(404);
    }
}
