package io.arrogantprogrammer.history;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.both;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsStringIgnoringCase;

@QuarkusTest
class HistoricalEventEndpointTest {

    @Test
    void testGetHistoricalEventReturns200() {
        given()
          .when().get("/api/history/today")
          .then()
             .statusCode(200);
    }

    @Test
    void testGetHistoricalEventReturnsJson() {
        given()
          .when().get("/api/history/today")
          .then()
             .statusCode(200)
             .contentType("application/json");
    }

    @Test
    void testGetHistoricalEventContainsAllFields() {
        given()
          .when().get("/api/history/today")
          .then()
             .statusCode(200)
             .body("year", notNullValue())
             .body("month", notNullValue())
             .body("day", notNullValue())
             .body("event", notNullValue());
    }

    @Test
    void testYearIsInteger() {
        given()
          .when().get("/api/history/today")
          .then()
             .statusCode(200)
             .body("year", is(notNullValue(Integer.class)));
    }

    @Test
    void testMonthIsWithinRange() {
        given()
          .when().get("/api/history/today")
          .then()
             .statusCode(200)
             .body("month", both(greaterThanOrEqualTo(1)).and(lessThanOrEqualTo(12)));
    }

    @Test
    void testDayIsWithinRange() {
        given()
          .when().get("/api/history/today")
          .then()
             .statusCode(200)
             .body("day", both(greaterThanOrEqualTo(1)).and(lessThanOrEqualTo(31)));
    }

    @Test
    void testEventIsNonEmptyStringWithMeaningfulLength() {
        given()
          .when().get("/api/history/today")
          .then()
             .statusCode(200)
             .body("event.length()", greaterThan(10));
    }

    @Test
    void testMultipleCallsReturnValidResponses() {
        for (int i = 0; i < 5; i++) {
            given()
              .when().get("/api/history/today")
              .then()
                 .statusCode(200)
                 .body("year", notNullValue())
                 .body("month", notNullValue())
                 .body("day", notNullValue())
                 .body("event", notNullValue());
        }
    }

    @Test
    void testYearIsPositiveInteger() {
        given()
          .when().get("/api/history/today")
          .then()
             .statusCode(200)
             .body("year", greaterThan(0));
    }

    @Test
    void testEventDoesNotContainCoffeeRelatedTerms() {
        for (int i = 0; i < 5; i++) {
            given()
              .when().get("/api/history/today")
              .then()
                 .statusCode(200)
                 .body("event", not(containsStringIgnoringCase("coffee")));
        }
    }
}
