# Specification: coffeeshop26 History Service

## Goal
Implement a mock "this day in history" REST service that returns a random historical event, which will later be consumed by the Personalized Receipt Messages feature (roadmap item 11) to add fun historical facts to LLM-generated receipt messages.

## User Stories
- As the receipt personalization service, I want to fetch a historical event from a dedicated endpoint so that the LLM can incorporate a fun "on this day" fact into personalized receipt messages
- As a demo presenter, I want the history service to return varied historical events so that each demo run produces different personalized messages

## Specific Requirements

**HistoricalEventDTO Java Record**
- Create a Java Record named `HistoricalEventDTO` with four fields: `year` (int), `month` (int), `day` (int), `event` (String)
- The `event` field should contain a concise human-readable description of a real historical event (e.g., "Apollo 11 lands on the Moon")
- Place in package `io.arrogantprogrammer.history`
- Follow the same single-line record pattern as `WeatherConditionsDTO`

**Nine Hardcoded Historical Events**
- Define exactly 9 distinct `HistoricalEventDTO` entries covering a variety of well-known world history events
- Events should span different centuries and topics (science, exploration, politics, culture) to produce meaningfully varied LLM-generated receipt messages
- Events must be general world history -- not related to coffee or the coffee shop domain
- Store the 9 entries in a `List<HistoricalEventDTO>` initialized as an `ArrayList` in the endpoint class constructor, matching the weather service pattern

**HistoricalEventEndpoint REST Resource**
- Create a JAX-RS resource class named `HistoricalEventEndpoint` at path `/api/history/today`
- Single `GET` method that produces `MediaType.APPLICATION_JSON`
- On each request, randomly select one of the 9 entries from the list and return it
- Use `java.util.Random` for random selection, stored as a `private final` field
- Place in package `io.arrogantprogrammer.history`
- Add two `Log.debugf` calls matching the weather service pattern: one at method entry, one after selection

**Application Configuration**
- Set `quarkus.http.port=8086` in `application.properties`
- Update `maven.compiler.release` from `21` to `25` in `pom.xml`
- No other pom.xml changes needed -- dependencies are already correct in the stub

**Remove Greeting Stub**
- Delete `GreetingResource.java` from `src/main/java/io/arrogantprogrammer/`
- Delete `GreetingResourceTest.java` from `src/test/java/io/arrogantprogrammer/`
- Delete `GreetingResourceIT.java` from `src/test/java/io/arrogantprogrammer/`
- These are Quarkus-generated placeholder files that must be fully replaced by the new history classes

**Unit Test (HistoricalEventEndpointTest)**
- Create a `@QuarkusTest` class named `HistoricalEventEndpointTest` in package `io.arrogantprogrammer.history`
- Use REST Assured given/when/then pattern to call `GET /api/history/today`
- Test for HTTP 200 status code
- Test that response content type is `application/json`
- Test that response body contains all four fields: `year`, `month`, `day`, `event`
- Test that `year` is a non-null integer
- Test that `month` is within range 1-12
- Test that `day` is within range 1-31
- Test that `event` is a non-empty string with meaningful length (greater than 10 characters)
- Test that multiple consecutive calls (5 iterations) all return valid responses

**Integration Test (HistoricalEventEndpointIT)**
- Create a `@QuarkusIntegrationTest` class named `HistoricalEventEndpointIT` that extends `HistoricalEventEndpointTest`
- No additional test methods -- follows the Quarkus convention of running inherited tests in packaged (JAR) mode

## Existing Code to Leverage

**WeatherConditionsDTO.java (Record Pattern)**
- Located at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/main/java/io/arrogantprogrammer/weather/WeatherConditionsDTO.java`
- Single-line Java Record with three fields in flat package `io.arrogantprogrammer.weather`
- Replicate this exact pattern for `HistoricalEventDTO` with four fields (`year`, `month`, `day`, `event`) in package `io.arrogantprogrammer.history`

**WeatherConditionsEndpoint.java (Endpoint Pattern)**
- Located at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/main/java/io/arrogantprogrammer/weather/WeatherConditionsEndpoint.java`
- Demonstrates the exact architecture to replicate: `@Path` annotation, `ArrayList` initialized in constructor, `private final Random` field, `Log.debugf` at entry and after selection, single `@GET` method returning the DTO
- The only structural differences are the path (`/api/history/today` instead of `/api/weather`), the DTO type, and 9 entries instead of 5

**WeatherConditionsEndpointTest.java (Test Pattern)**
- Located at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/test/java/io/arrogantprogrammer/weather/WeatherConditionsEndpointTest.java`
- Demonstrates the full test suite structure: `@QuarkusTest`, REST Assured imports, individual tests for status code, content type, field presence, value validation (type checks, range checks, string length), and multi-call stability loop
- Adapt the same test categories for the history DTO fields -- substitute year/month/day/event validation for temperature/condition/description

**WeatherConditionsEndpointIT.java (Integration Test Pattern)**
- Located at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/test/java/io/arrogantprogrammer/weather/WeatherConditionsEndpointIT.java`
- Single class with `@QuarkusIntegrationTest` extending the unit test; no additional methods
- Copy this pattern exactly for `HistoricalEventEndpointIT`

**Stubbed History Service pom.xml (Existing Dependencies)**
- Located at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-history-service/pom.xml`
- Already includes all required dependencies (`quarkus-rest-jackson`, `quarkus-jacoco`, `quarkus-arc`, `quarkus-rest`, `quarkus-junit5`, `rest-assured`) identical to the weather service
- Only the `maven.compiler.release` property needs changing from `21` to `25`; no dependency additions or removals needed

## Out of Scope
- DDD package structure (domain/application/infrastructure layers) -- use flat package structure only
- Database or any form of persistence
- Authentication or authorization
- Caching of responses
- CORS configuration
- Docker Compose configuration changes (deferred to roadmap item 12)
- Dockerfile modifications
- Health check endpoints
- Integration with the main coffeeshop26 application (deferred to roadmap item 11)
- Camel routes or integration patterns
- Application service layer or CDI service beans (logic lives directly in the endpoint)
- Any coffee-shop-related data -- this service returns general world history events only
