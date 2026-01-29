# Task Breakdown: Trending Service Integration

## Overview
Total Tasks: 28 sub-tasks across 5 task groups

This feature adds an LLM-powered "What's Trending" capability to the coffeeshop26 application. It introduces a new `trending` bounded context that aggregates recent order data, generates a natural language summary via the Quarkus Langchain4j extension (calling a Docker-hosted local LLM with an OpenAI-compatible endpoint), caches the summary with a 5-minute scheduled refresh, exposes it through a REST endpoint, and displays it on the landing page using Alpine.js and Tailwind CSS.

## Task List

### Build Configuration and Application Properties

#### Task Group 1: Maven Dependency and Quarkus Configuration
**Dependencies:** None

- [x] 1.0 Complete build configuration and application properties
  - [x] 1.1 Add `quarkus-langchain4j-openai` Maven dependency to `pom.xml`
    - Add to `<dependencies>` section in `coffeeshop26/pom.xml`
    - Use Quarkus BOM-managed version if available, otherwise add explicit version
    - Dependency: `io.quarkiverse.langchain4j:quarkus-langchain4j-openai`
  - [x] 1.2 Configure Langchain4j application properties
    - Location: `coffeeshop26/src/main/resources/application.properties`
    - Add `quarkus.langchain4j.openai.base-url=http://localhost:12434/engines/llama.cpp/v1/`
    - Add `quarkus.langchain4j.openai.chat-model.model-name` for the Docker-served model
    - Add `quarkus.langchain4j.openai.api-key=dummy` (Docker Model Runner does not require a real key but the property must be present)
    - Add `quarkus.langchain4j.openai.chat-model.temperature` for response creativity control
    - Set reasonable timeout values (e.g., `quarkus.langchain4j.openai.timeout=30s`) to avoid blocking the scheduler
  - [x] 1.3 Verify project compiles with new dependency
    - Run `./mvnw compile` to ensure the Langchain4j dependency resolves and the project builds
    - Do NOT run tests at this stage

**Acceptance Criteria:**
- `quarkus-langchain4j-openai` dependency is present in `pom.xml`
- All required Langchain4j properties are configured in `application.properties`
- Project compiles successfully with the new dependency

---

### Backend - Domain and Application Layer

#### Task Group 2: Trending Bounded Context (Application Service and AI Service Interface)
**Dependencies:** Task Group 1

- [x] 2.0 Complete trending bounded context backend
  - [x] 2.1 Write 6-8 focused tests for TrendingService
    - Test that aggregation of recent orders returns items sorted by total quantity descending
    - Test that aggregation returns empty list when no orders exist in the past hour
    - Test that the fallback summary formats correctly with item names and counts (e.g., "Popular right now: Cappuccino (12 orders), Blueberry Muffin (8 orders)")
    - Test that the fallback returns neutral message "Check out our full menu below!" when aggregation is empty
    - Test that the cached summary is readable via `getCurrentSummary()`
    - Test that `getCurrentSummary()` returns a non-null value after initialization
    - Test that the service handles LLM failure gracefully by returning fallback text
    - Test that aggregation correctly sums quantities across multiple orders with the same item
  - [x] 2.2 Create `trending` package structure
    - Create package: `io.arrogantprogrammer.trending.domain` (empty for now; reserved for future domain objects)
    - Create package: `io.arrogantprogrammer.trending.application`
    - Create package: `io.arrogantprogrammer.trending.infrastructure`
    - Follow existing DDD convention: `io.arrogantprogrammer.<context>.<layer>`
  - [x] 2.3 Create `TrendingAiService` interface in infrastructure layer
    - Location: `io.arrogantprogrammer.trending.infrastructure.TrendingAiService`
    - Annotate with `@RegisterAiService`
    - Add `@SystemMessage` setting the LLM role as a friendly coffeeshop assistant that writes short, engaging trending summaries
    - Add a method (e.g., `generateSummary(String orderData)`) with `@UserMessage` template that accepts the aggregated item data as a formatted string parameter
    - The LLM should return a single natural language sentence or two (not structured data)
  - [x] 2.4 Create `TrendingService` application service
    - Location: `io.arrogantprogrammer.trending.application.TrendingService`
    - Use `@ApplicationScoped` annotation following OrderService/MenuService pattern
    - Inject `TrendingAiService` via CDI
    - Store current trending summary as a `volatile String` field (or `AtomicReference<String>`)
    - Initialize with a neutral default message so the endpoint is immediately available
  - [x] 2.5 Implement order data aggregation logic in TrendingService
    - Query `Order` entities where `createdAt >= now - 1 hour` using Panache active record: `Order.find("createdAt >= ?1", oneHourAgo).list()`
    - Iterate through each order's `lineItems` to aggregate `OrderLineItem` data
    - Group by `itemName`, summing `quantity` across all matching line items
    - Return a sorted list of item names with total order counts, descending by count
    - If no orders exist in the past hour, return an empty result
    - Place query logic in TrendingService (application layer), not in a repository class
  - [x] 2.6 Implement scheduled summary refresh method
    - Annotate with `@Scheduled(every = "5m")` for 5-minute refresh interval
    - Call the aggregation logic to get recent order data
    - Format aggregation data as a string to pass to the LLM
    - Call `TrendingAiService.generateSummary()` within a try-catch block
    - On success: update the cached summary field with the LLM-generated text
    - On any LLM failure (timeout, connection refused, error response): generate fallback summary from raw aggregation
    - Fallback format: "Popular right now: Cappuccino (12 orders), Blueberry Muffin (8 orders), Latte (5 orders)"
    - If aggregation is empty, set summary to "Check out our full menu below!"
    - Log a warning when falling back so operators can diagnose LLM connectivity issues
    - Reference: OrderService for Logger pattern (`private static final Logger LOG = Logger.getLogger(...)`)
  - [x] 2.7 Implement `getCurrentSummary()` method
    - Return the current cached summary string
    - This is a simple read of the volatile/AtomicReference field
    - Called by TrendingResource to serve the REST endpoint
  - [x] 2.8 Add `@Startup` or eager initialization for initial summary generation
    - Ensure the summary is generated on application startup so the endpoint is immediately available
    - Use `void onStart(@Observes StartupEvent ev)` CDI pattern or invoke refresh in a `@PostConstruct` method
    - The initial refresh follows the same logic as the scheduled refresh
  - [x] 2.9 Ensure backend tests pass
    - Run ONLY the 6-8 tests written in 2.1
    - Verify aggregation, fallback, and caching logic works correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- TrendingAiService interface is annotated with `@RegisterAiService`, `@SystemMessage`, and `@UserMessage`
- TrendingService aggregates recent order data correctly from Order/OrderLineItem entities
- Cached summary refreshes every 5 minutes via `@Scheduled`
- LLM failures produce a formatted plain-text fallback
- Empty aggregations produce neutral "Check out our full menu below!" message
- Summary is available immediately on startup
- The 6-8 tests written in 2.1 pass

---

### Backend - Infrastructure Layer (REST Endpoint)

#### Task Group 3: TrendingResource REST Endpoint
**Dependencies:** Task Group 2

- [x] 3.0 Complete REST endpoint layer
  - [x] 3.1 Write 3-4 focused tests for TrendingResource
    - Test GET /api/trending returns 200 OK with text/plain content type
    - Test GET /api/trending returns a non-empty string body
    - Test GET /api/trending response body is the cached summary from TrendingService
    - Test the endpoint is accessible without authentication
  - [x] 3.2 Create `TrendingResource` in infrastructure layer
    - Location: `io.arrogantprogrammer.trending.infrastructure.TrendingResource`
    - Class-level annotation: `@Path("/api/trending")`
    - Inject `TrendingService` via CDI `@Inject`
    - Add JBoss Logger: `private static final Logger LOG = Logger.getLogger(TrendingResource.class);`
    - Reference: OrderResource and MenuResource for structural pattern
  - [x] 3.3 Implement GET /api/trending endpoint
    - Method annotation: `@GET`
    - Produces: `@Produces(MediaType.TEXT_PLAIN)` (natural language text, not JSON)
    - Call `trendingService.getCurrentSummary()` and return the string
    - Return 200 OK with the summary text body
    - Add debug logging: `LOG.debugf("Returning trending summary")`
  - [x] 3.4 Ensure REST endpoint tests pass
    - Run ONLY the 3-4 tests written in 3.1
    - Verify endpoint returns correct status, content type, and body
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- GET /api/trending returns 200 OK with `text/plain` content type
- Response body is the current cached trending summary
- Debug logging follows existing OrderResource pattern
- The 3-4 tests written in 3.1 pass

---

### Frontend

#### Task Group 4: "What's Trending" UI Section
**Dependencies:** Task Group 3

- [x] 4.0 Complete frontend trending display
  - [x] 4.1 Add `trending` and `trendingLoading` properties to Alpine.js `x-data` object
    - Location: `coffeeshop26/src/main/resources/META-INF/resources/index.html`
    - Add `trending: ''` to the Alpine.js data object
    - Add `trendingLoading: true` to the Alpine.js data object
    - These will hold the trending summary text and loading state
  - [x] 4.2 Create `fetchTrending()` function in Alpine.js component
    - Follow the existing `fetchMenu()` pattern for structure
    - Call `GET /api/trending` using the Fetch API
    - Parse response as text (not JSON): `response.text()`
    - Store result in `trending` property
    - Set `trendingLoading = false` after fetch completes
    - On fetch failure: set `trending` to empty string and `trendingLoading` to false (hide section gracefully, no error shown to user)
  - [x] 4.3 Call `fetchTrending()` in `x-init` alongside `fetchMenu()`
    - Add `fetchTrending()` call to the existing `x-init` expression
    - Both fetches should fire on page load
  - [x] 4.4 Create "What's Trending" HTML section
    - Insert a new section at the top of `<main>`, above the existing menu sections (between the "Order Now" button area and the loading/menu content area)
    - Create a visually distinct card/banner using Tailwind CSS
    - Use amber color scheme consistent with the existing design (e.g., `bg-amber-50`, `border-amber-200`, `text-amber-800`)
    - Include a heading such as "What's Trending" with an appropriate icon or emoji
    - Display the trending text using `x-text="trending"` binding
    - Show a subtle loading state (e.g., pulsing placeholder) while `trendingLoading` is true using `x-show` or `x-if`
    - Hide the entire trending section if `trending` is empty (fetch failed): use `x-show="trending && !trendingLoading"` or equivalent
  - [x] 4.5 Verify frontend integration manually
    - Confirm the trending section appears above the menu sections
    - Confirm the section hides gracefully when the API is unavailable
    - Confirm styling is consistent with the existing amber color scheme and card-based layout

**Acceptance Criteria:**
- "What's Trending" section appears at the top of the main content area
- Trending text is fetched from GET /api/trending on page load
- Loading state displays while fetch is in progress
- Section hides gracefully if fetch fails (no error shown to user)
- Styling uses amber color scheme consistent with existing design
- Follows existing Alpine.js and Tailwind CSS patterns from `index.html`

---

### Testing

#### Task Group 5: Test Review and Integration Verification
**Dependencies:** Task Groups 1-4

- [x] 5.0 Review and verify complete implementation
  - [x] 5.1 Review tests from Task Groups 2 and 3
    - Review the 6-8 tests from Task Group 2 (TrendingService)
    - Review the 3-4 tests from Task Group 3 (TrendingResource)
    - Total existing tests: approximately 9-12 tests
  - [x] 5.2 Analyze test coverage gaps for Trending feature only
    - Identify critical user workflows that lack test coverage
    - Focus ONLY on gaps related to this spec's feature requirements
    - Do NOT assess entire application test coverage
    - Prioritize end-to-end workflows and integration points
  - [x] 5.3 Write up to 8 additional strategic tests if needed
    - Test end-to-end: GET /api/trending returns valid text when orders exist in the database
    - Test end-to-end: GET /api/trending returns neutral message when no recent orders exist
    - Test that the scheduled refresh updates the cached summary (simulate time passage or invoke refresh directly)
    - Test that fallback summary is correctly formatted with multiple items sorted by count
    - Test aggregation with orders containing multiple line items of the same item across different orders
    - Test that the TrendingAiService interface compiles and is recognized by CDI (smoke test)
    - Test startup initialization produces a summary before any scheduled tick
    - Test that orders older than 1 hour are excluded from aggregation
    - Maximum of 8 additional tests to fill critical gaps
  - [x] 5.4 Run all Trending feature tests
    - Run ONLY tests related to the Trending feature
    - Expected total: approximately 17-20 tests maximum
    - Do NOT run the entire application test suite
    - Verify all trending-related tests pass
  - [x] 5.5 Verify DDD package structure and conventions
    - Confirm package structure:
      - `io.arrogantprogrammer.trending.domain` (reserved for future domain objects)
      - `io.arrogantprogrammer.trending.application` (TrendingService)
      - `io.arrogantprogrammer.trending.infrastructure` (TrendingResource, TrendingAiService)
    - Confirm the trending context reads from the order context but does not modify it
    - Confirm consistent with existing menu and order bounded context structure

**Acceptance Criteria:**
- All Trending feature tests pass (approximately 17-20 tests total)
- Critical user workflows for this feature are covered
- No more than 8 additional tests added when filling in testing gaps
- Testing focused exclusively on this spec's feature requirements
- Package structure follows DDD layered architecture conventions

---

## Execution Order

Recommended implementation sequence based on technical dependencies:

```
1. Task Group 1: Maven Dependency and Quarkus Configuration
   |
   +---> 2. Task Group 2: Trending Bounded Context (Application Service + AI Service Interface)
         |
         +---> 3. Task Group 3: TrendingResource REST Endpoint
               |
               +---> 4. Task Group 4: "What's Trending" UI Section
                     |
                     +---> 5. Task Group 5: Test Review and Integration Verification
```

**Notes:**
- Task Groups must be executed sequentially since each depends on the previous
- Task Group 1 (build config) is foundational and must complete first so the Langchain4j annotations are available
- Task Group 2 (backend service) is the core logic and must be complete before the REST endpoint can serve data
- Task Group 3 (REST endpoint) must exist before the frontend can fetch from it
- Task Group 4 (frontend) depends on a working API to integrate against
- Task Group 5 (test review) runs last as a final verification pass

## File Structure

After implementation, the following files will be created or modified:

```
coffeeshop26/pom.xml (modified - add langchain4j dependency)
coffeeshop26/src/main/resources/application.properties (modified - add langchain4j config)

coffeeshop26/src/main/java/io/arrogantprogrammer/trending/
  domain/
    (empty - reserved for future domain objects)
  application/
    TrendingService.java
  infrastructure/
    TrendingAiService.java
    TrendingResource.java

coffeeshop26/src/main/resources/META-INF/resources/
  index.html (modified - add trending section)

coffeeshop26/src/test/java/io/arrogantprogrammer/trending/
  application/
    TrendingServiceTest.java
  infrastructure/
    TrendingResourceTest.java
    TrendingIntegrationTest.java
```

## Reference Files

- OrderService pattern: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/application/OrderService.java`
- OrderResource pattern: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/OrderResource.java`
- MenuResource pattern: `coffeeshop26/src/main/java/io/arrogantprogrammer/menu/infrastructure/MenuResource.java`
- Order entity (data source): `coffeeshop26/src/main/java/io/arrogantprogrammer/order/domain/Order.java`
- OrderLineItem entity (aggregation fields): `coffeeshop26/src/main/java/io/arrogantprogrammer/order/domain/OrderLineItem.java`
- Frontend: `coffeeshop26/src/main/resources/META-INF/resources/index.html`
- Quarkus Langchain4j docs: https://docs.quarkiverse.io/quarkus-langchain4j/dev/quickstart.html
