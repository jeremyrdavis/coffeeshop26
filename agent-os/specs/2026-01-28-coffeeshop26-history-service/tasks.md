# Task Breakdown: coffeeshop26 History Service

## Overview
Total Tasks: 3 Task Groups with 17 Sub-tasks

This feature implements a standalone mock "this day in history" REST service as a separate Quarkus project. It provides a single `GET /api/history/today` endpoint that returns one of nine randomized historical events as JSON. The service has no database, no DDD layers, and no external API calls -- it is a simple endpoint with hardcoded data that will later be consumed by the Personalized Receipt Messages feature (roadmap item 11) to add fun historical facts to LLM-generated receipt messages.

## Task List

### Project Configuration

#### Task Group 1: Project Setup and Stub Cleanup
**Dependencies:** None

- [x] 1.0 Complete project configuration and stub removal
  - [x] 1.1 Update `maven.compiler.release` from `21` to `25` in pom.xml
    - File: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-history-service/pom.xml`
    - Change `<maven.compiler.release>21</maven.compiler.release>` to `<maven.compiler.release>25</maven.compiler.release>`
    - No new dependencies needed; `quarkus-rest-jackson`, `quarkus-junit5`, and `rest-assured` are already present
  - [x] 1.2 Set `quarkus.http.port=8086` in application.properties
    - File: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-history-service/src/main/resources/application.properties`
    - Currently empty; add `quarkus.http.port=8086`
  - [x] 1.3 Delete GreetingResource stub files
    - Delete: `src/main/java/io/arrogantprogrammer/GreetingResource.java`
    - Delete: `src/test/java/io/arrogantprogrammer/GreetingResourceTest.java`
    - Delete: `src/test/java/io/arrogantprogrammer/GreetingResourceIT.java`
    - These are Quarkus-generated placeholders being fully replaced by the history classes
  - [x] 1.4 Verify project compiles after changes
    - Run Maven compile to confirm pom.xml changes are valid
    - Confirm no compilation errors from removed files

**Acceptance Criteria:**
- pom.xml uses `maven.compiler.release` of `25`
- application.properties contains `quarkus.http.port=8086`
- All three GreetingResource files are deleted
- Project compiles cleanly with no source files in the default `io.arrogantprogrammer` package

---

### Backend Layer

#### Task Group 2: History DTO, Endpoint, and Tests
**Dependencies:** Task Group 1

- [x] 2.0 Complete history endpoint implementation
  - [x] 2.1 Write 6-8 focused tests for HistoricalEventEndpoint
    - Test `GET /api/history/today` returns HTTP 200 status
    - Test response content type is `application/json`
    - Test response body contains all four fields: `year`, `month`, `day`, `event`
    - Test `year` is a non-null integer
    - Test `month` is within range 1-12
    - Test `day` is within range 1-31
    - Test `event` is a non-empty string with meaningful length (greater than 10 characters)
    - Test that multiple consecutive calls (5 iterations) all return valid responses
    - Place in: `io.arrogantprogrammer.history.HistoricalEventEndpointTest`
    - Use `@QuarkusTest` with REST Assured `given/when/then` pattern
    - Reference: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/test/java/io/arrogantprogrammer/weather/WeatherConditionsEndpointTest.java`
  - [x] 2.2 Create HistoricalEventDTO Java Record
    - Location: `io.arrogantprogrammer.history.HistoricalEventDTO`
    - File: `src/main/java/io/arrogantprogrammer/history/HistoricalEventDTO.java`
    - Fields: `year` (int), `month` (int), `day` (int), `event` (String)
    - Simple single-line Java Record -- no annotations needed; `quarkus-rest-jackson` handles JSON serialization automatically
    - Reference: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/main/java/io/arrogantprogrammer/weather/WeatherConditionsDTO.java`
  - [x] 2.3 Create HistoricalEventEndpoint JAX-RS resource
    - Location: `io.arrogantprogrammer.history.HistoricalEventEndpoint`
    - File: `src/main/java/io/arrogantprogrammer/history/HistoricalEventEndpoint.java`
    - Annotate class with `@Path("/api/history/today")`
    - Single `@GET` method annotated with `@Produces(MediaType.APPLICATION_JSON)`
    - Initialize a `List<HistoricalEventDTO>` as an `ArrayList` with exactly nine hardcoded historical events in the constructor
    - Nine events should span different centuries and topics (science, exploration, politics, culture), for example:
      - 1969/7/20 "Apollo 11 lands on the Moon"
      - 1776/7/4 "The United States Declaration of Independence is adopted"
      - 1492/10/12 "Christopher Columbus arrives in the Americas"
      - 1989/11/9 "The Berlin Wall falls"
      - 1865/4/15 "President Abraham Lincoln is assassinated"
      - 1912/4/15 "The RMS Titanic sinks on its maiden voyage"
      - 1945/5/8 "Victory in Europe Day marks the end of World War II in Europe"
      - 1903/12/17 "The Wright brothers achieve the first powered airplane flight"
      - 1859/11/24 "Charles Darwin publishes On the Origin of Species"
    - Use `java.util.Random` stored as a `private final` field for random selection
    - Add two `Log.debugf` calls: one at method entry, one after selection
    - Reference: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/main/java/io/arrogantprogrammer/weather/WeatherConditionsEndpoint.java`
  - [x] 2.4 Create HistoricalEventEndpointIT integration test
    - Location: `io.arrogantprogrammer.history.HistoricalEventEndpointIT`
    - File: `src/test/java/io/arrogantprogrammer/history/HistoricalEventEndpointIT.java`
    - Annotate with `@QuarkusIntegrationTest`
    - Extend `HistoricalEventEndpointTest` -- no additional test methods needed
    - Follows Quarkus convention: same tests run in packaged (JAR) mode
    - Reference: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/test/java/io/arrogantprogrammer/weather/WeatherConditionsEndpointIT.java`
  - [x] 2.5 Ensure all endpoint tests pass
    - Run ONLY the 6-8 tests written in 2.1
    - Verify `GET /api/history/today` returns valid JSON with all four fields
    - Verify HTTP 200 and correct content type
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- HistoricalEventDTO is a Java Record with `year` (int), `month` (int), `day` (int), `event` (String)
- HistoricalEventEndpoint responds at `GET /api/history/today` with JSON
- Exactly nine hardcoded historical events are defined in an ArrayList
- Events span different centuries and topics (science, exploration, politics, culture)
- Events are general world history -- not related to coffee or the coffee shop domain
- Each request randomly returns one of the nine events
- Debug logging is present using `Log.debugf` (two calls: entry and after selection)
- The 6-8 tests written in 2.1 all pass

---

### Testing

#### Task Group 3: Test Review and Final Verification
**Dependencies:** Task Group 2

- [x] 3.0 Review and verify complete implementation
  - [x] 3.1 Review tests from Task Group 2
    - Review the 6-8 tests written in 2.1
    - Confirm they cover the critical endpoint behaviors specified in the spec
  - [x] 3.2 Analyze test coverage gaps for history service only
    - Identify any critical requirements from the spec not covered by existing tests
    - Focus ONLY on this spec's requirements -- single endpoint, nine events, random selection, four DTO fields
    - Do NOT assess coverage for unrelated code
  - [x] 3.3 Write up to 4 additional tests if needed to fill gaps
    - Potential gap tests:
      - Test that `year` is a positive integer (valid year range)
      - Test that `event` does not contain coffee-related terms (verify general history content)
      - Test that the endpoint path `/api/history/today` is correct (not another path)
      - Test that each response has all four fields with non-default values
    - Maximum of 4 additional tests -- skip if existing tests already cover these
  - [x] 3.4 Run all history service tests
    - Run all tests from Task Groups 2 and 3
    - Expected total: approximately 6-12 tests maximum
    - Verify the full feature works end-to-end
    - Confirm the service starts on port 8086 during test execution

**Acceptance Criteria:**
- All history service tests pass (approximately 6-12 tests total)
- No more than 4 additional tests added beyond Task Group 2
- Single `GET /api/history/today` endpoint returns valid random historical event JSON
- Service configuration (port 8086, Java 25) is verified
- Greeting stub files are fully removed with no remnants

---

## Execution Order

Recommended implementation sequence:

```
1. Task Group 1: Project Setup and Stub Cleanup
   |
   +---> 2. Task Group 2: History DTO, Endpoint, and Tests
         |
         +---> 3. Task Group 3: Test Review and Final Verification
```

**Notes:**
- This is a strictly sequential workflow -- each group depends on the previous one
- Task Group 1 must complete first so the project compiles cleanly before new code is added
- Task Group 2 is the core implementation work (DTO, endpoint, unit tests, integration test)
- Task Group 3 is a lightweight final review given the small scope

## File Structure

After implementation, the following files will exist in the history service project:

```
coffeeshop26-history-service/
  pom.xml                          (updated: maven.compiler.release=25)
  src/main/java/io/arrogantprogrammer/history/
    HistoricalEventDTO.java        (Java Record)
    HistoricalEventEndpoint.java   (JAX-RS resource)
  src/main/resources/
    application.properties         (updated: quarkus.http.port=8086)
  src/test/java/io/arrogantprogrammer/history/
    HistoricalEventEndpointTest.java   (@QuarkusTest)
    HistoricalEventEndpointIT.java     (@QuarkusIntegrationTest)
```

**Deleted files:**
- `src/main/java/io/arrogantprogrammer/GreetingResource.java`
- `src/test/java/io/arrogantprogrammer/GreetingResourceTest.java`
- `src/test/java/io/arrogantprogrammer/GreetingResourceIT.java`

## Existing Code References

- Weather DTO pattern: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/main/java/io/arrogantprogrammer/weather/WeatherConditionsDTO.java`
- Weather endpoint pattern: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/main/java/io/arrogantprogrammer/weather/WeatherConditionsEndpoint.java`
- Weather test pattern: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/test/java/io/arrogantprogrammer/weather/WeatherConditionsEndpointTest.java`
- Weather integration test pattern: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/test/java/io/arrogantprogrammer/weather/WeatherConditionsEndpointIT.java`
