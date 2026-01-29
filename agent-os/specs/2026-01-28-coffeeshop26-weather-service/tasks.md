# Task Breakdown: coffeeshop26 Weather Service

## Overview
Total Tasks: 3 Task Groups with 17 Sub-tasks

This feature implements a standalone mock weather REST service as a separate Quarkus project. It provides a single `GET /api/weather` endpoint that returns one of five randomized weather scenarios as JSON. The service has no database, no DDD layers, and no external API calls -- it is a simple endpoint with hardcoded data that will later be consumed by the Personalized Receipt Messages feature (roadmap item 11).

## Task List

### Project Configuration

#### Task Group 1: Project Setup and Stub Cleanup
**Dependencies:** None

- [x] 1.0 Complete project configuration and stub removal
  - [x] 1.1 Update `maven.compiler.release` from `21` to `25` in pom.xml
    - File: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/pom.xml`
    - Change `<maven.compiler.release>21</maven.compiler.release>` to `<maven.compiler.release>25</maven.compiler.release>`
    - No new dependencies needed; `quarkus-rest-jackson`, `quarkus-junit5`, and `rest-assured` are already present
  - [x] 1.2 Set `quarkus.http.port=8085` in application.properties
    - File: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/main/resources/application.properties`
    - Currently empty; add `quarkus.http.port=8085`
  - [x] 1.3 Delete GreetingResource stub files
    - Delete: `src/main/java/io/arrogantprogrammer/GreetingResource.java`
    - Delete: `src/test/java/io/arrogantprogrammer/GreetingResourceTest.java`
    - Delete: `src/test/java/io/arrogantprogrammer/GreetingResourceIT.java`
    - These are Quarkus-generated placeholders being fully replaced by the weather classes
  - [x] 1.4 Verify project compiles after changes
    - Run Maven compile to confirm pom.xml changes are valid
    - Confirm no compilation errors from removed files

**Acceptance Criteria:**
- pom.xml uses `maven.compiler.release` of `25`
- application.properties contains `quarkus.http.port=8085`
- All three GreetingResource files are deleted
- Project compiles cleanly with no source files in the default `io.arrogantprogrammer` package

---

### Backend Layer

#### Task Group 2: Weather DTO, Endpoint, and Tests
**Dependencies:** Task Group 1

- [x] 2.0 Complete weather endpoint implementation
  - [x] 2.1 Write 4-6 focused tests for WeatherConditionsEndpoint
    - Test `GET /api/weather` returns HTTP 200 status
    - Test response content type is `application/json`
    - Test response body contains `temperature`, `condition`, and `description` fields
    - Test `temperature` is a number (integer value)
    - Test `condition` is a non-empty string
    - Test `description` is a non-empty string
    - Place in: `io.arrogantprogrammer.weather.WeatherConditionsEndpointTest`
    - Use `@QuarkusTest` with REST Assured `given/when/then` pattern
    - Reference: existing `GreetingResourceTest.java` for test structure (before deletion)
  - [x] 2.2 Create WeatherConditionsDTO Java Record
    - Location: `io.arrogantprogrammer.weather.WeatherConditionsDTO`
    - File: `src/main/java/io/arrogantprogrammer/weather/WeatherConditionsDTO.java`
    - Fields: `temperature` (int), `condition` (String), `description` (String)
    - Simple Java Record -- no annotations needed; `quarkus-rest-jackson` handles JSON serialization automatically
  - [x] 2.3 Create WeatherConditionsEndpoint JAX-RS resource
    - Location: `io.arrogantprogrammer.weather.WeatherConditionsEndpoint`
    - File: `src/main/java/io/arrogantprogrammer/weather/WeatherConditionsEndpoint.java`
    - Annotate class with `@Path("/api/weather")`
    - Single `@GET` method annotated with `@Produces(MediaType.APPLICATION_JSON)`
    - Initialize a `List<WeatherConditionsDTO>` as an `ArrayList` with exactly five hardcoded scenarios
    - Five scenarios covering a range of conditions, for example:
      - Sunny/warm (e.g., temperature 78, "sunny", "Warm and sunny with clear skies")
      - Rainy/cool (e.g., temperature 55, "rainy", "Cool and rainy with overcast skies")
      - Snowy/cold (e.g., temperature 28, "snowy", "Cold and snowy with heavy flurries")
      - Cloudy/mild (e.g., temperature 65, "cloudy", "Mild and cloudy with a light breeze")
      - Windy/brisk (e.g., temperature 42, "windy", "Brisk and windy with gusty conditions")
    - Use `java.util.Random` or `ThreadLocalRandom` to randomly select one scenario per request
    - Add `Log.debugf` logging consistent with project conventions
    - Reference: `TrendingResource.java` for `/api/` path prefix and `Log.debugf` pattern
  - [x] 2.4 Create WeatherConditionsEndpointIT integration test
    - Location: `io.arrogantprogrammer.weather.WeatherConditionsEndpointIT`
    - File: `src/test/java/io/arrogantprogrammer/weather/WeatherConditionsEndpointIT.java`
    - Annotate with `@QuarkusIntegrationTest`
    - Extend `WeatherConditionsEndpointTest` -- no additional test methods needed
    - Follows Quarkus convention: same tests run in packaged (JAR) mode
    - Reference: existing `GreetingResourceIT.java` for exact pattern (before deletion)
  - [x] 2.5 Ensure all endpoint tests pass
    - Run ONLY the 4-6 tests written in 2.1
    - Verify `GET /api/weather` returns valid JSON with all three fields
    - Verify HTTP 200 and correct content type
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- WeatherConditionsDTO is a Java Record with `temperature` (int), `condition` (String), `description` (String)
- WeatherConditionsEndpoint responds at `GET /api/weather` with JSON
- Exactly five hardcoded weather scenarios are defined in an ArrayList
- Each request randomly returns one of the five scenarios
- Debug logging is present using `Log.debugf`
- The 4-6 tests written in 2.1 all pass

---

### Testing

#### Task Group 3: Test Review and Final Verification
**Dependencies:** Task Group 2

- [x] 3.0 Review and verify complete implementation
  - [x] 3.1 Review tests from Task Group 2
    - Review the 4-6 tests written in 2.1
    - Confirm they cover the critical endpoint behaviors specified in the spec
  - [x] 3.2 Analyze test coverage gaps for weather service only
    - Identify any critical requirements from the spec not covered by existing tests
    - Focus ONLY on this spec's requirements -- single endpoint, five scenarios, random selection
    - Do NOT assess coverage for unrelated code
  - [x] 3.3 Write up to 4 additional tests if needed to fill gaps
    - Potential gap tests:
      - Test that multiple calls to `GET /api/weather` return valid responses each time (basic repeatability)
      - Test that `condition` value is one of the expected labels ("sunny", "rainy", "snowy", "cloudy", "windy")
      - Test that `temperature` falls within a reasonable Fahrenheit range (e.g., 0-120)
      - Test that `description` contains more than a few characters (is a real sentence)
    - Maximum of 4 additional tests -- skip if existing tests already cover these
  - [x] 3.4 Run all weather service tests
    - Run all tests from Task Groups 2 and 3
    - Expected total: approximately 4-10 tests maximum
    - Verify the full feature works end-to-end
    - Confirm the service starts on port 8085 during test execution

**Acceptance Criteria:**
- All weather service tests pass (approximately 4-10 tests total)
- No more than 4 additional tests added beyond Task Group 2
- Single `GET /api/weather` endpoint returns valid random weather JSON
- Service configuration (port 8085, Java 25) is verified
- Greeting stub files are fully removed with no remnants

---

## Execution Order

Recommended implementation sequence:

```
1. Task Group 1: Project Setup and Stub Cleanup
   |
   +---> 2. Task Group 2: Weather DTO, Endpoint, and Tests
         |
         +---> 3. Task Group 3: Test Review and Final Verification
```

**Notes:**
- This is a strictly sequential workflow -- each group depends on the previous one
- Task Group 1 must complete first so the project compiles cleanly before new code is added
- Task Group 2 is the core implementation work (DTO, endpoint, unit tests, integration test)
- Task Group 3 is a lightweight final review given the small scope

## File Structure

After implementation, the following files will exist in the weather service project:

```
coffeeshop26-weather-service/
  pom.xml                          (updated: maven.compiler.release=25)
  src/main/java/io/arrogantprogrammer/weather/
    WeatherConditionsDTO.java      (Java Record)
    WeatherConditionsEndpoint.java (JAX-RS resource)
  src/main/resources/
    application.properties         (updated: quarkus.http.port=8085)
  src/test/java/io/arrogantprogrammer/weather/
    WeatherConditionsEndpointTest.java   (@QuarkusTest)
    WeatherConditionsEndpointIT.java     (@QuarkusIntegrationTest)
```

**Deleted files:**
- `src/main/java/io/arrogantprogrammer/GreetingResource.java`
- `src/test/java/io/arrogantprogrammer/GreetingResourceTest.java`
- `src/test/java/io/arrogantprogrammer/GreetingResourceIT.java`

## Existing Code References

- JAX-RS stub pattern: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/main/java/io/arrogantprogrammer/GreetingResource.java`
- Test pattern: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/test/java/io/arrogantprogrammer/GreetingResourceTest.java`
- Integration test pattern: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/test/java/io/arrogantprogrammer/GreetingResourceIT.java`
- Logging and `/api/` path pattern: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/trending/infrastructure/TrendingResource.java`
