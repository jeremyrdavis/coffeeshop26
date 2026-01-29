# Spec Requirements: coffeeshop26-weather-service

## Initial Description
This is a mock weather service that will be used by roadmap item 11 (Personalized Receipt Messages). The user has stubbed out this service in the repository. It is a standalone service that will provide weather data for use in personalizing receipt messages via LLM.

Key context from the initial idea:
- The user has already stubbed out the project at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/`
- This is a MOCK service (not calling a real weather API) -- it returns simulated/fake weather data
- It will be used alongside a coffeeshop26-history-service (also a mock) by roadmap item 11 (Personalized Receipt Messages)
- The personalized receipt messages feature uses an LLM to generate personalized messages, incorporating weather and order history data
- The main coffeeshop26 app uses Quarkus with Java 25 and follows DDD patterns
- This is part of a demo showcasing Quarkus, Docker, and LLM integration

## Requirements Discussion

### First Round Questions

**Q1:** I assume the weather service should expose a single GET endpoint that returns a JSON object with mock weather data. Since the consumer is the LLM personalization feature (roadmap item 11), should the response be a structured JSON object (e.g., `{ "temperature": 72, "condition": "sunny", "description": "Warm and sunny" }`) or a plain-text weather summary string that the LLM can use directly?
**Answer:** JSON. Fields: temperature, condition, description are fine.

**Q2:** For the mock weather data, I'm thinking the response should include fields useful for personalizing a coffeeshop receipt -- things like temperature, condition, and possibly a human-readable description. Should it also include fields like humidity, wind, or season? Or should we keep it minimal?
**Answer:** Minimal -- just the fields from question 1 (temperature, condition, description).

**Q3:** Since this is a mock service, should the mock data be static (always returns the same weather) for demo predictability, or should it rotate/randomize between a few scenarios so the LLM generates varied receipt messages during demos?
**Answer:** Return one of five different responses. Use a Java Record for the WeatherConditionsDTO, initialize an ArrayList with five different entries, and return a random one of the five from the REST endpoint.

**Q4:** The main coffeeshop26 app runs on the default Quarkus port 8080. The weather service needs a different port. Do you have a preferred port assignment?
**Answer:** Port 8085.

**Q5:** The pom.xml currently specifies maven.compiler.release=21, but the product tech stack document says Java 25. Should we update the weather service stub to use Java 25 to match the main project?
**Answer:** Yes, update to Java 25 to match the main project.

**Q6:** The main coffeeshop26 app follows DDD patterns with domain, application, and infrastructure packages. Given this is a very simple mock service with no database, should we still follow this package convention for consistency?
**Answer:** No DDD. Just a WeatherConditionsDTO (Java Record) and a REST endpoint (WeatherConditionsEndpoint). Keep it flat/simple.

**Q7:** The stub already includes Dockerfiles. Should this spec include updating the Dockerfile, or just focus on the application code and tests?
**Answer:** Focus on application code and tests only. Docker Compose deferred.

**Q8:** Is there anything specific you want to ensure is NOT part of this service?
**Answer:** Nothing extra in scope. No database, no auth, no caching, no integration with main app.

### Existing Code to Reference

No similar existing features were explicitly identified for reference by the user. However, through analysis of the codebase:

- The stubbed project at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/` contains:
  - A default Quarkus-generated `GreetingResource.java` (placeholder to be replaced)
  - `GreetingResourceTest.java` and `GreetingResourceIT.java` (placeholder tests to be replaced)
  - `pom.xml` with Quarkus 3.31.1, `quarkus-rest-jackson`, `quarkus-jacoco`, `quarkus-arc`, `quarkus-rest`, `quarkus-junit5`, and `rest-assured` dependencies
  - `application.properties` (empty)
  - Standard Dockerfiles (JVM, native, native-micro, legacy-jar)
  - Maven wrapper files
- The main coffeeshop26 app at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/` uses the `io.arrogantprogrammer` base package. The weather service stub uses the same base package.
- The main app's `TrendingResource.java` at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/trending/infrastructure/TrendingResource.java` shows the JAX-RS pattern used in the project.

### Follow-up Questions

No follow-up questions were needed. All answers were clear and specific.

## Visual Assets

### Files Provided:
No visual assets provided.

### Visual Insights:
Not applicable -- no visual assets were submitted, and bash check confirmed no files in the visuals directory.

## Requirements Summary

### Functional Requirements
- Single REST endpoint (`GET /api/weather`) returning JSON weather data
- Response is a `WeatherConditionsDTO` Java Record with three fields:
  - `temperature` (numeric, Fahrenheit)
  - `condition` (string, e.g., "sunny", "rainy", "snowy", "cloudy")
  - `description` (string, human-readable, e.g., "Warm and sunny")
- Five pre-defined weather scenarios stored in an ArrayList
- Endpoint randomly selects and returns one of the five scenarios per request
- Service runs on port 8085
- Update Java compiler target from 21 to 25 in pom.xml

### Reusability Opportunities
- The `io.arrogantprogrammer` base package convention from the main coffeeshop26 app should be followed
- The existing `pom.xml` dependencies (`quarkus-rest-jackson`, `quarkus-junit5`, `rest-assured`) are already appropriate for the service's needs
- The existing test structure (unit test + integration test extending unit test) can be followed for the new endpoint tests

### Scope Boundaries
**In Scope:**
- `WeatherConditionsDTO` Java Record with temperature, condition, description fields
- `WeatherConditionsEndpoint` JAX-RS resource class with a single GET endpoint
- Five hardcoded mock weather scenarios in an ArrayList
- Random selection logic to return one of the five scenarios
- Configure `application.properties` to set port to 8085
- Update `pom.xml` to set Java 25 compiler target
- Unit tests for the endpoint (REST Assured)
- Integration test class extending the unit test
- Remove/replace the default GreetingResource placeholder and its tests

**Out of Scope:**
- No DDD package structure (flat structure only)
- No database or persistence
- No authentication or authorization
- No caching
- No integration with the main coffeeshop26 app (deferred to roadmap item 11)
- No Docker Compose configuration (deferred to roadmap item 12)
- No Dockerfile modifications
- No external weather API calls
- No Camel routes or integration patterns
- No application/domain/infrastructure layer separation

### Technical Considerations
- The project is a standalone Quarkus service, separate from the main coffeeshop26 app
- Flat package structure: all classes under `io.arrogantprogrammer` (or a simple sub-package like `io.arrogantprogrammer.weather`)
- Uses Java Records for the DTO (requires Java 16+, will use Java 25)
- Quarkus 3.31.1 with REST Jackson for JSON serialization
- Port 8085 configured via `quarkus.http.port` in `application.properties`
- The existing stub's GreetingResource, GreetingResourceTest, and GreetingResourceIT should be replaced with the new weather endpoint and its tests
- This service will eventually be consumed by roadmap item 11 (Personalized Receipt Messages) which will call this endpoint to get weather data for LLM context
