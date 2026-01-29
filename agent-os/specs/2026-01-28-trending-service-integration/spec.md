# Specification: Trending Service Integration

## Goal
Add an LLM-powered "What's Trending" feature that aggregates recent order data, generates a natural language summary via a Docker-hosted local LLM using the Quarkus Langchain4j extension, and displays it prominently on the landing page.

## User Stories
- As a customer, I want to see what items are trending right now so that I can discover popular drinks and pastries before I order
- As a shop owner, I want an engaging, AI-generated trending summary displayed to customers so that it encourages exploration of popular items

## Specific Requirements

**New `trending` Bounded Context Package Structure**
- Create packages: `io.arrogantprogrammer.trending.domain`, `io.arrogantprogrammer.trending.application`, `io.arrogantprogrammer.trending.infrastructure`
- Follow the same DDD layering conventions used by the `menu` and `order` bounded contexts
- The trending context reads from the `order` bounded context but does not modify it

**Order Data Aggregation Query**
- Query `Order` entities where `createdAt` is within the last hour using Panache active record pattern
- Join through `Order.lineItems` to aggregate `OrderLineItem` data grouped by `itemName`, summing `quantity`
- Return a sorted list of item names with their total order counts (descending by count)
- If no orders exist in the past hour, the aggregation should return an empty result
- Place the query logic in the application layer (TrendingService), not in a repository class

**Quarkus Langchain4j AI Service Interface**
- Add `quarkus-langchain4j-openai` Maven dependency to pom.xml (managed by Quarkus BOM if available, otherwise use explicit version)
- Define a `TrendingAiService` interface in the infrastructure layer annotated with `@RegisterAiService`
- Use `@SystemMessage` to set the LLM's role as a friendly coffeeshop assistant that writes short, engaging trending summaries
- Use `@UserMessage` with a template that accepts the aggregated item data as a formatted string parameter
- The LLM should return a single natural language sentence or two (not structured data)

**Application Properties Configuration**
- Configure `quarkus.langchain4j.openai.base-url` for the Docker-hosted LLM endpoint (default to `http://localhost:12434/engines/llama.cpp/v1/`)
- Configure `quarkus.langchain4j.openai.chat-model.model-name` for the model served by Docker
- Set `quarkus.langchain4j.openai.api-key` to a placeholder value (Docker Model Runner does not require a real key but the property must be present)
- Set reasonable timeout values for the LLM call to avoid blocking the scheduler
- Add `quarkus.langchain4j.openai.chat-model.temperature` for controlling response creativity

**Cached Summary with 5-Minute Scheduled Refresh**
- Create `TrendingService` as an `@ApplicationScoped` bean in the application layer
- Store the current trending summary as an in-memory `String` field on the service bean
- Use the Quarkus `@Scheduled` annotation to refresh the summary every 5 minutes
- On startup, perform an initial summary generation so the endpoint is immediately available
- The cached summary should be readable without synchronization concerns (volatile or AtomicReference)

**Plain-Text Fallback When LLM Unavailable**
- Wrap the LLM call in a try-catch block within the scheduled refresh method
- On any LLM failure (timeout, connection refused, error response), generate a fallback summary from the raw aggregation
- Fallback format example: "Popular right now: Cappuccino (12 orders), Blueberry Muffin (8 orders), Latte (5 orders)"
- If the aggregation itself is empty, return a neutral message like "Check out our full menu below!"
- Log a warning when falling back so operators can diagnose LLM connectivity issues

**REST Endpoint: GET /api/trending**
- Create `TrendingResource` in the infrastructure layer with `@Path("/api/trending")`
- Single `@GET` method that returns the cached summary string
- Return `@Produces(MediaType.TEXT_PLAIN)` since the response is natural language text, not JSON
- Return 200 OK with the summary text body
- Include debug logging following the existing `OrderResource` pattern

**Frontend "What's Trending" Section**
- Add a new section at the top of `<main>` in `index.html`, above the existing menu sections
- Add `trending` and `trendingLoading` properties to the Alpine.js `x-data` object
- Create a `fetchTrending()` function that calls `GET /api/trending` and stores the text response
- Call `fetchTrending()` in `x-init` alongside `fetchMenu()`
- Style as a distinct card/banner using Tailwind CSS with amber color scheme consistent with the existing design
- Display the trending text using `x-text` binding
- Show a subtle loading state while the trending data is being fetched
- If the fetch fails, hide the trending section gracefully (do not show an error to the user)

## Visual Design
No visual assets provided. The trending section should follow the existing amber color scheme and card-based layout in `index.html`. It should appear as a visually distinct banner or card at the top of the main content area, before the "Our Drinks" section.

## Existing Code to Leverage

**Order Entity and OrderLineItem (order data source)**
- `Order.java` has `createdAt` (LocalDateTime) field for time-based filtering via Panache queries
- `OrderLineItem.java` has `itemName` (String) and `quantity` (int) fields needed for aggregation
- Use Panache query like `Order.find("createdAt >= ?1", oneHourAgo).list()` to fetch recent orders, then aggregate in Java

**OrderService and MenuService (application service pattern)**
- Both use `@ApplicationScoped` annotation and `@Inject` for CDI dependency injection
- TrendingService should follow this same pattern for its dependencies (injecting the AI service)
- OrderService demonstrates the query-then-process pattern that TrendingService will replicate

**OrderResource and MenuResource (REST resource pattern)**
- JAX-RS annotations: `@Path`, `@GET`, `@Produces` at class and method level
- Logger pattern: `private static final Logger LOG = Logger.getLogger(...)` with `LOG.debugf()`
- TrendingResource should follow this structure but return `MediaType.TEXT_PLAIN` instead of JSON

**index.html (frontend pattern)**
- Alpine.js `x-data` component with `fetch()` API calls and `x-init` for initialization
- Tailwind CSS grid and card styling with amber-800 color scheme
- The `fetchMenu()` function provides the exact pattern for `fetchTrending()` -- fetch, parse, store, handle errors
- Trending section should be inserted between the "Order Now" button and the loading/menu content area

**Existing test structure (testing patterns)**
- Unit tests in `src/test/java/io/arrogantprogrammer/<context>/` mirror the source package structure
- Application service tests (e.g., `OrderServiceTest.java`) and resource tests (e.g., `OrderResourceTest.java`) provide patterns for TrendingService and TrendingResource tests

## Out of Scope
- Docker Compose configuration for the LLM service (deferred to a later spec)
- Apache Camel routes or integration (replaced by Quarkus Langchain4j)
- Separate trending analytics microservice (consolidated into the existing Quarkus app)
- Persistence of historical trending summaries to the database
- Analytics dashboards or admin views of trending data
- Structured/ranked data response from the API (only natural language text)
- Real-time WebSocket or SSE push updates for trending changes
- User-configurable trending time window (hardcoded to 1 hour)
- Polling or auto-refresh of the trending section on the frontend (single fetch on page load)
- Custom styling or animations beyond the existing Tailwind/Alpine.js patterns
