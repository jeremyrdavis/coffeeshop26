package io.arrogantprogrammer.weather;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.both;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.oneOf;

@QuarkusTest
class WeatherConditionsEndpointTest {

    @Test
    void testGetWeatherReturns200() {
        given()
          .when().get("/api/weather")
          .then()
             .statusCode(200);
    }

    @Test
    void testGetWeatherReturnsJson() {
        given()
          .when().get("/api/weather")
          .then()
             .statusCode(200)
             .contentType("application/json");
    }

    @Test
    void testGetWeatherContainsAllFields() {
        given()
          .when().get("/api/weather")
          .then()
             .statusCode(200)
             .body("temperature", notNullValue())
             .body("condition", notNullValue())
             .body("description", notNullValue());
    }

    @Test
    void testTemperatureIsInteger() {
        given()
          .when().get("/api/weather")
          .then()
             .statusCode(200)
             .body("temperature", is(notNullValue(Integer.class)));
    }

    @Test
    void testConditionIsNonEmptyString() {
        given()
          .when().get("/api/weather")
          .then()
             .statusCode(200)
             .body("condition.length()", greaterThan(0));
    }

    @Test
    void testDescriptionIsNonEmptyString() {
        given()
          .when().get("/api/weather")
          .then()
             .statusCode(200)
             .body("description.length()", greaterThan(0));
    }

    @Test
    void testConditionIsOneOfExpectedLabels() {
        given()
          .when().get("/api/weather")
          .then()
             .statusCode(200)
             .body("condition", is(oneOf("sunny", "rainy", "snowy", "cloudy", "windy")));
    }

    @Test
    void testTemperatureIsWithinReasonableRange() {
        given()
          .when().get("/api/weather")
          .then()
             .statusCode(200)
             .body("temperature", both(greaterThanOrEqualTo(0)).and(lessThanOrEqualTo(120)));
    }

    @Test
    void testMultipleCallsReturnValidResponses() {
        for (int i = 0; i < 5; i++) {
            given()
              .when().get("/api/weather")
              .then()
                 .statusCode(200)
                 .body("temperature", notNullValue())
                 .body("condition", notNullValue())
                 .body("description", notNullValue());
        }
    }

    @Test
    void testDescriptionIsAMeaningfulSentence() {
        given()
          .when().get("/api/weather")
          .then()
             .statusCode(200)
             .body("description.length()", greaterThan(10));
    }
}
