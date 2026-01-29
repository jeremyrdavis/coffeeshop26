package io.arrogantprogrammer.trending.infrastructure;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;

/**
 * Tests for TrendingResource REST endpoint.
 * Verifies the GET /api/trending endpoint returns the expected status, content type, and body.
 */
@QuarkusTest
class TrendingResourceTest {

    @Test
    void testGetTrendingReturns200WithTextPlainContentType() {
        given()
                .when()
                .get("/api/trending")
                .then()
                .statusCode(200)
                .contentType("text/plain");
    }

    @Test
    void testGetTrendingReturnsNonEmptyStringBody() {
        given()
                .when()
                .get("/api/trending")
                .then()
                .statusCode(200)
                .body(notNullValue())
                .body(not(emptyString()));
    }

    @Test
    void testGetTrendingIsAccessibleWithoutAuthentication() {
        given()
                .when()
                .get("/api/trending")
                .then()
                .statusCode(200);
    }

    @Test
    void testGetTrendingReturnsCachedSummaryFromService() {
        // The endpoint should return the summary that was cached during startup.
        // After startup, the summary is either LLM-generated or the default/fallback.
        String body = given()
                .when()
                .get("/api/trending")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        // The cached summary should be a non-empty, meaningful string
        assert body != null && !body.isBlank() : "Response body should contain the cached summary";
    }
}
