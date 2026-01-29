# Specification: coffeeshop26 Weather Service

## Goal
Implement a mock weather REST service that returns randomized weather data, which will later be consumed by the Personalized Receipt Messages feature (roadmap item 11) to provide weather context to the LLM.

## User Stories
- As the receipt personalization service, I want to fetch current weather conditions from a dedicated endpoint so that the LLM can incorporate weather into personalized receipt messages
- As a demo presenter, I want the weather service to return varied responses so that each demo run produces different personalized messages

## Specific Requirements

**WeatherConditionsDTO Java Record**
- Create a Java Record named `WeatherConditionsDTO` with three fields: `temperature` (int), `condition` (String), `description` (String)
- Temperature values should be in Fahrenheit
- Condition values should be short labels such as "sunny", "rainy", "snowy", "cloudy", "windy"
- Description values should be human-readable sentences such as "Warm and sunny with clear skies"
- Place in package `io.arrogantprogrammer.weather`

**Five Hardcoded Weather Scenarios**
- Define exactly five distinct weather scenarios covering a range of conditions (e.g., sunny/warm, rainy/cool, snowy/cold, cloudy/mild, windy/brisk)
- Store the five scenarios in a `List<WeatherConditionsDTO>` initialized as an ArrayList in the endpoint class
- Each scenario should have a realistic temperature, a short condition label, and a descriptive sentence
- The scenarios should produce meaningfully different LLM-generated receipt messages when consumed downstream

**WeatherConditionsEndpoint REST Resource**
- Create a JAX-RS resource class named `WeatherConditionsEndpoint` at path `/api/weather`
- Single `GET` method that produces `MediaType.APPLICATION_JSON`
- On each request, randomly select one of the five scenarios from the list and return it
- Use `java.util.Random` (or `ThreadLocalRandom`) for random selection
- Place in package `io.arrogantprogrammer.weather`
- Add debug logging consistent with the project's `Log.debugf` pattern

**Application Configuration**
- Set `quarkus.http.port=8085` in `application.properties`
- Update `maven.compiler.release` from `21` to `25` in `pom.xml`

**Remove Greeting Stub**
- Delete `GreetingResource.java` from `src/main/java/io/arrogantprogrammer/`
- Delete `GreetingResourceTest.java` from `src/test/java/io/arrogantprogrammer/`
- Delete `GreetingResourceIT.java` from `src/test/java/io/arrogantprogrammer/`
- These are Quarkus-generated placeholder files that must be fully replaced by the new weather classes

**Unit Test (WeatherConditionsEndpointTest)**
- Create a `@QuarkusTest` class named `WeatherConditionsEndpointTest` in package `io.arrogantprogrammer.weather`
- Use REST Assured to call `GET /api/weather` and verify HTTP 200 status
- Verify the response body contains `temperature`, `condition`, and `description` fields
- Verify the response content type is JSON
- Verify returned values are within expected ranges (e.g., temperature is a number, condition is a non-empty string)

**Integration Test (WeatherConditionsEndpointIT)**
- Create a `@QuarkusIntegrationTest` class named `WeatherConditionsEndpointIT` that extends `WeatherConditionsEndpointTest`
- This follows the Quarkus convention of running the same tests in packaged (JAR) mode
- No additional test methods needed beyond what is inherited

## Existing Code to Leverage

**GreetingResource.java (JAX-RS Stub Pattern)**
- Located at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/main/java/io/arrogantprogrammer/GreetingResource.java`
- Demonstrates the `@Path`, `@GET`, `@Produces` annotation pattern to follow for the new endpoint
- Will be deleted and replaced, but its structure serves as a starting template

**GreetingResourceTest.java and GreetingResourceIT.java (Test Pattern)**
- Located in `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/test/java/io/arrogantprogrammer/`
- Show the `@QuarkusTest` with REST Assured given/when/then pattern for unit tests
- Show the `@QuarkusIntegrationTest extends UnitTest` convention for integration tests
- Replicate this structure for the new weather endpoint tests

**TrendingResource.java (Main App JAX-RS Pattern)**
- Located at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/trending/infrastructure/TrendingResource.java`
- Demonstrates the `/api/` path prefix convention used across the project
- Shows the `Log.debugf` logging pattern to follow in the weather endpoint

**pom.xml (Existing Dependencies)**
- Already includes `quarkus-rest-jackson` for JSON serialization of the DTO
- Already includes `quarkus-rest`, `quarkus-arc`, `quarkus-junit5`, and `rest-assured`
- No new dependencies needed; only the `maven.compiler.release` property needs updating from 21 to 25

## Out of Scope
- DDD package structure (domain/application/infrastructure layers) -- use flat package structure only
- Database or any form of persistence
- Authentication or authorization
- Caching of weather responses
- Integration with the main coffeeshop26 application (deferred to roadmap item 11)
- Docker Compose configuration changes (deferred to roadmap item 12)
- Dockerfile modifications
- Calls to any real external weather API
- Camel routes or integration patterns
- Application service layer or CDI service beans (logic lives directly in the endpoint)
