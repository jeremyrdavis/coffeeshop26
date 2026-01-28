package io.arrogantprogrammer.menu.infrastructure;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

/**
 * Integration tests for MenuResource public API endpoints.
 * Tests the public menu retrieval functionality.
 */
@QuarkusTest
class MenuResourceTest {

    @Test
    void testGetMenuReturns200WithMenuDTO() {
        given()
            .when().get("/api/menu")
            .then()
                .statusCode(200)
                .contentType("application/json")
                .body("drinks", notNullValue())
                .body("pastries", notNullValue());
    }

    @Test
    void testGetDrinksReturns200WithListOfDrinkDTO() {
        given()
            .when().get("/api/menu/drinks")
            .then()
                .statusCode(200)
                .contentType("application/json")
                .body("size()", greaterThanOrEqualTo(0));
    }

    @Test
    void testGetPastriesReturns200WithListOfPastryDTO() {
        given()
            .when().get("/api/menu/pastries")
            .then()
                .statusCode(200)
                .contentType("application/json")
                .body("size()", greaterThanOrEqualTo(0));
    }

    @Test
    void testGetDrinkByIdReturns200WhenFound() {
        // First, get the list of drinks to find a valid ID
        Integer drinkCount = given()
            .when().get("/api/menu/drinks")
            .then()
                .statusCode(200)
                .extract().path("size()");

        // Only test if there are drinks in the database
        if (drinkCount > 0) {
            // Extract as Integer since JSON numbers are returned as Integer by RestAssured
            Integer drinkId = given()
                .when().get("/api/menu/drinks")
                .then()
                    .statusCode(200)
                    .extract().path("[0].id");

            given()
                .when().get("/api/menu/drinks/" + drinkId)
                .then()
                    .statusCode(200)
                    .contentType("application/json")
                    .body("id", is(drinkId))
                    .body("name", notNullValue())
                    .body("prices", notNullValue());
        }
    }

    @Test
    void testGetDrinkByIdReturns404WhenNotFound() {
        given()
            .when().get("/api/menu/drinks/999999")
            .then()
                .statusCode(404);
    }

    @Test
    void testGetPastryByIdReturns404WhenNotFound() {
        given()
            .when().get("/api/menu/pastries/999999")
            .then()
                .statusCode(404);
    }
}
