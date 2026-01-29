# Spec Requirements: Personalized Receipt Messages

## Initial Description

This is an agentic application built with Camel Quarkus that takes in an order from the coffeeshop, calls the history service, creates a positive personalized message that incorporates a historical event, and returns a formatted receipt. It should be a standalone app built in the coffeeshop-receipt-service directory. It illustrates an Agentic application pattern using Apache Camel Quarkus.

This is roadmap item 11 for the coffeeshop26 demo application. Two prerequisite mock services are already implemented: the weather service (port 8085, `GET /api/weather` returning `WeatherConditionsDTO` with temperature, condition, description) and the history service (port 8086, `GET /api/history/today` returning `HistoricalEventDTO` with year, month, day, event). The main coffeeshop26 app has an Order Placement API at `POST /api/orders` returning `OrderDTO`. The existing order modal UI currently displays a receipt after order submission. The LLM is already configured in the main app via Quarkus Langchain4j with Docker Model Runner (OpenAI-compatible endpoint at `localhost:12434`, model `ai/smollm2:360M-Q4_K_M`).

## Requirements Discussion

### First Round Questions

**Q1:** The raw idea mentions the receipt service should "call the history service" and "create a personalized message that incorporates a historical event." The weather service also exists (port 8085) and returns weather conditions. Should the receipt service call BOTH the history service AND the weather service, then feed both data points to the LLM for a richer personalized message, or strictly only the history service as stated?
**Answer:** Yes, call both the history service AND the weather service to feed both data points to the LLM.

**Q2:** For the "agentic application pattern" -- two possible interpretations exist with Camel Quarkus. The first is a straightforward orchestration route: Camel receives the order data, makes parallel REST calls to the history and weather services, aggregates the results, sends a prompt to the LLM via the `camel-quarkus-langchain4j-chat` component, and returns the formatted receipt. The second is a more sophisticated "tool-use" agentic pattern where the LLM is given tools (history lookup, weather lookup) and the agent decides which to call. Which approach is correct?
**Answer:** Use the tool-use agentic pattern where the LLM decides which services to call (NOT simple orchestration). This is the more sophisticated approach where the LLM is given tools (history lookup, weather lookup) and the agent decides which to invoke.

**Q3:** For how the receipt service gets invoked -- the frontend currently calls `POST /api/orders` on the main coffeeshop26 app (port 8080), receives an `OrderDTO`, and immediately displays the receipt. Should the frontend make a SECOND call to the receipt service, or should the main app's order endpoint call the receipt service internally and return the personalized message as part of the response?
**Answer:** The main app's order endpoint (`POST /api/orders`) should call the receipt service internally and return the personalized receipt to the frontend. The frontend does NOT make a separate call.

**Q4:** Regarding the LLM configuration -- since this is a standalone Camel Quarkus service, it will use the `camel-quarkus-langchain4j-chat` and `camel-quarkus-langchain4j-tools` components instead of the `@RegisterAiService` approach used in the main app. Should it connect to the same Docker Model Runner endpoint (`localhost:12434`) with the same model?
**Answer:** Yes, connect to the same Docker Model Runner at localhost:12434 using the camel-quarkus-langchain4j-chat component.

**Q5:** For the receipt response format -- should the receipt service return a JSON response containing both the personalized LLM-generated message AND the formatted receipt data (customer name, items, total, timestamp), or only the personalized message string, leaving the existing OrderDTO to provide the receipt details?
**Answer:** Both the personalized message AND formatted receipt data (customer name, items, total) in one JSON response.

**Q6:** For fallback behavior when the LLM or external services are unavailable -- the TrendingService in the main app has a graceful fallback pattern (catches LLM exceptions and falls back to a plain-text summary). Should the receipt service follow the same pattern?
**Answer:** Yes, follow the TrendingService fallback pattern - return a valid receipt with a generic message if services are unreachable.

**Q7:** The existing history service returns events hardcoded to January 29. Should the receipt service treat these as "today in history" events regardless of the actual date (since this is a demo)?
**Answer:** Yes, treat history events as "today in history" regardless of actual date. No date validation needed.

**Q8:** Is there anything to explicitly EXCLUDE from this spec? For example: persistence/database for the receipt service, caching of generated messages, authentication, or any changes to the existing order flow beyond adding the personalized message display?
**Answer:** Exclude persistence, caching, authentication, and any changes to the existing order flow beyond adding personalized message display.

### Existing Code to Reference

**Similar Features Identified:**
- Feature: History Service - Path: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-history-service/`
  - Standalone Quarkus service structure (pom.xml, Dockerfile templates, application.properties, JAX-RS endpoint pattern)
  - `HistoricalEventDTO` record: `record HistoricalEventDTO(int year, int month, int day, String event)`
  - Endpoint: `GET /api/history/today` returns random `HistoricalEventDTO` from hardcoded list
  - Runs on port 8086
- Feature: Weather Service - Path: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/`
  - Same standalone Quarkus service structure pattern
  - `WeatherConditionsDTO` record: `record WeatherConditionsDTO(int temperature, String condition, String description)`
  - Endpoint: `GET /api/weather` returns random `WeatherConditionsDTO` from hardcoded list
  - Runs on port 8085
- Feature: TrendingAiService (LLM prompt pattern) - Path: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/trending/infrastructure/TrendingAiService.java`
  - Uses `@RegisterAiService` with `@SystemMessage` and `@UserMessage` annotations for LLM prompts
  - Demonstrates the prompting style (friendly coffeeshop assistant, short engaging responses)
  - NOTE: The receipt service will use Camel LangChain4j components instead of this annotation-based approach
- Feature: TrendingService (Fallback pattern) - Path: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/trending/application/TrendingService.java`
  - Demonstrates graceful fallback when LLM is unavailable: try LLM, catch exception, fall back to plain-text
  - Uses `DEFAULT_SUMMARY = "Check out our full menu below!"` as fallback
  - Pattern: try { llmSummary } catch { buildFallbackSummary } -- receipt service should follow this pattern
- Feature: OrderResource (API endpoint to modify) - Path: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/OrderResource.java`
  - `POST /api/orders` creates order and returns `OrderDTO` -- needs modification to also call receipt service
  - Currently returns: `OrderDTO(id, customerName, orderStatus, total, createdAt, lineItems)`
- Feature: Order DTOs - Path: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/dto/`
  - `OrderDTO` record: `OrderDTO(UUID id, String customerName, String orderStatus, BigDecimal total, LocalDateTime createdAt, List<OrderLineItemDTO> lineItems)`
  - `OrderLineItemDTO` record: `OrderLineItemDTO(Long id, String itemType, Long itemId, String itemName, int quantity, String size, BigDecimal unitPrice)`
  - These DTOs define the order data that must be passed to the receipt service
- Feature: Frontend Receipt Display - Path: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/resources/META-INF/resources/index.html` (lines 429-498)
  - Shows order confirmation with: success header, order details grid (ID, customer, status, date), line items list, order total, action buttons (Close, New Order)
  - Needs modification to display the personalized LLM-generated message
- Feature: Main App LLM Configuration - Path: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/resources/application.properties`
  - `quarkus.langchain4j.openai.base-url=http://localhost:12434/engines/v1/`
  - `quarkus.langchain4j.openai.chat-model.model-name=ai/smollm2:360M-Q4_K_M`
  - `quarkus.langchain4j.openai.api-key=dummy`
  - `quarkus.langchain4j.openai.chat-model.temperature=0.7`
  - `quarkus.langchain4j.openai.timeout=30s`
  - Receipt service must connect to the same LLM endpoint
- Feature: Maven POM structure - Paths: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-history-service/pom.xml` and `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/pom.xml`
  - History/weather services use: Quarkus 3.31.1, Java 25, quarkus-rest-jackson, quarkus-arc, quarkus-rest, quarkus-jacoco, quarkus-junit5, rest-assured
  - Main app additionally uses: quarkus-langchain4j-openai 1.6.0.CR2, quarkus-hibernate-orm-panache, quarkus-scheduler
  - Receipt service will need: Camel Quarkus extensions (rest, langchain4j-chat, langchain4j-tools, http) plus core Quarkus dependencies

### Follow-up Questions

No follow-up questions were needed. All requirements were sufficiently clarified in the first round.

## Visual Assets

### Files Provided:
No visual assets provided. The mandatory bash check of `/Users/jeremydavis/Workspace/Docker/coffeeshop26/agent-os/specs/2026-01-28-personalized-receipt-messages/planning/visuals/` confirmed no image files are present.

### Visual Insights:
N/A -- No visual assets to analyze.

## Requirements Summary

### Functional Requirements
- Build a standalone Camel Quarkus service (`coffeeshop-receipt-service`) that receives order data and returns a personalized receipt with an LLM-generated message
- The service implements the **tool-use agentic pattern** using Apache Camel's `langchain4j-tools` component: the LLM is given tools (history lookup, weather lookup) and the **agent decides which tools to invoke** rather than the route pre-orchestrating all calls
- Two tools must be registered as Camel consumer routes for the LLM agent to use:
  - **History tool**: calls `GET http://localhost:8086/api/history/today` to retrieve a `HistoricalEventDTO`
  - **Weather tool**: calls `GET http://localhost:8085/api/weather` to retrieve a `WeatherConditionsDTO`
- The LLM agent receives the order context (customer name, items ordered, total) and uses the tools to gather additional context, then generates a positive, personalized message incorporating the gathered data
- The receipt service exposes an API endpoint (e.g., `POST /api/receipt`) that accepts order data and returns a JSON response containing both:
  - The personalized LLM-generated message
  - Formatted receipt data (customer name, items, total)
- The main coffeeshop26 app's `POST /api/orders` endpoint must be modified to internally call the receipt service after creating an order, and return the personalized receipt data to the frontend
- The frontend receipt display (in `index.html`) must be updated to show the personalized message alongside the existing order confirmation details
- Graceful fallback: if the receipt service, LLM, or external services are unavailable, the receipt should still display with a generic fallback message (e.g., "Thank you for your order, [customerName]!")
- History events should be treated as "today in history" regardless of actual calendar date (demo behavior)

### Reusability Opportunities
- **Project scaffolding**: Mirror the `coffeeshop26-history-service` pom.xml structure, adding Camel Quarkus and LangChain4j dependencies
- **Dockerfile templates**: Reuse from `coffeeshop26-history-service/src/main/docker/`
- **LLM prompt tone**: Follow the friendly coffeeshop assistant style from `TrendingAiService.java`
- **Fallback pattern**: Follow the try/catch/fallback approach from `TrendingService.java`
- **DTO record pattern**: Follow the Java record pattern used by `HistoricalEventDTO`, `WeatherConditionsDTO`, `OrderDTO`
- **Frontend receipt section**: Extend the existing receipt display HTML (lines 429-498 of `index.html`) to include the personalized message

### Scope Boundaries
**In Scope:**
- New standalone Camel Quarkus application in `coffeeshop-receipt-service/` directory
- Camel routes implementing the tool-use agentic pattern with `langchain4j-tools` component
- Two tool consumer routes (history lookup, weather lookup)
- REST endpoint to receive order data and return personalized receipt
- LLM integration via `camel-quarkus-langchain4j-chat` connecting to Docker Model Runner at `localhost:12434`
- Modification to main app's `OrderResource.java` to call the receipt service after order creation
- Modification to main app's `index.html` to display the personalized message in the receipt view
- Graceful fallback when LLM or external services are unavailable
- Unit and integration tests for the new service

**Out of Scope:**
- Database or persistence layer in the receipt service (stateless)
- Caching of generated messages
- Authentication or authorization
- Changes to the existing order creation flow or domain logic (only the response is enriched)
- Changes to the history service or weather service
- Docker Compose configuration updates (that is roadmap item 12)

### Technical Considerations
- **Framework**: Apache Camel Quarkus with `camel-quarkus-langchain4j-chat`, `camel-quarkus-langchain4j-tools`, `camel-quarkus-rest`, and HTTP client components
- **Agentic pattern**: Uses Camel's `langchain4j-tools` component where consumer routes register as tools (tagged), and a producer route sends the order context to the LLM which decides which tools to call. The component URI pattern is `langchain4j-tools:toolId[?tags=...&description=...&parameter.name=type]`
- **LLM endpoint**: OpenAI-compatible API at `http://localhost:12434/engines/v1/` with model `ai/smollm2:360M-Q4_K_M`, API key `dummy`, temperature `0.7`, timeout `30s`
- **Service port**: The receipt service needs its own port (suggested: 8087, following the pattern of 8085 for weather and 8086 for history)
- **Inter-service communication**: Main app calls receipt service via REST client; receipt service calls history/weather services via Camel HTTP component within tool routes
- **BOM ordering**: The Quarkus LangChain4j BOM must be imported before other Camel and Quarkus BOMs in the pom.xml `dependencyManagement` section
- **Java version**: Java 25 (matching `maven.compiler.release=25` in sibling services)
- **Quarkus version**: 3.31.1 (matching all existing services)
- **Maven structure**: Follow the same plugin configuration pattern (quarkus-maven-plugin, maven-compiler-plugin, maven-surefire-plugin, maven-failsafe-plugin) as sibling services
- **Small model consideration**: The `smollm2:360M-Q4_K_M` model is very small (360M parameters). The prompt design and tool descriptions must be concise and clear to work well with this model's limited capacity for complex agentic reasoning
