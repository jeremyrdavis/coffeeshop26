# Task Breakdown: Personalized Receipt Messages

## Overview
Total Tasks: 34 sub-tasks across 6 task groups

This feature spans three codebases: a new standalone Camel Quarkus agentic service (`coffeeshop-receipt-service` on port 8087), modifications to the main coffeeshop26 app's `OrderResource` and response DTOs, and frontend updates to display the personalized message in the receipt view. The receipt service uses the Camel LangChain4j tool-use agentic pattern where the LLM autonomously decides which tools (history lookup, weather lookup) to invoke, then generates a personalized receipt message incorporating that context.

## Task List

### New Service - Project Scaffolding

#### Task Group 1: Receipt Service Maven Project and Configuration
**Dependencies:** None

- [x] 1.0 Complete receipt service project scaffolding
  - [x] 1.1 Create Maven project directory structure
    - Create `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop-receipt-service/` at the same level as sibling services (`coffeeshop26-history-service/`, `coffeeshop26-weather-service/`)
    - Create `src/main/java/io/arrogantprogrammer/receipt/` package directory
    - Create `src/main/resources/` directory
    - Create `src/test/java/io/arrogantprogrammer/receipt/` package directory
    - Create `src/main/docker/` directory
  - [x] 1.2 Create `pom.xml` with Camel Quarkus and LangChain4j dependencies
    - Mirror the structure of `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-history-service/pom.xml`
    - GroupId: `io.arrogantprogrammer`, ArtifactId: `coffeeshop-receipt-service`, Version: `0.0.1-SNAPSHOT`
    - Properties: `maven.compiler.release=25`, `quarkus.platform.version=3.31.1`
    - Import the LangChain4j BOM (`dev.langchain4j:langchain4j-bom`) FIRST in `dependencyManagement`, before the Quarkus BOM
    - Dependencies: `camel-quarkus-langchain4j-chat`, `camel-quarkus-langchain4j-tools`, `camel-quarkus-rest`, `camel-quarkus-http`, `camel-quarkus-jackson`, `quarkus-arc`, `quarkus-junit5` (test), `rest-assured` (test)
    - Match the plugin configuration pattern from the history service (quarkus-maven-plugin, maven-compiler-plugin, maven-surefire-plugin, maven-failsafe-plugin with `--add-opens` argLine)
    - Include the `native` profile matching the history service pattern
  - [x] 1.3 Create `application.properties` with port and LLM configuration
    - File: `src/main/resources/application.properties`
    - Set `quarkus.http.port=8087`
    - Set `quarkus.langchain4j.openai.base-url=http://localhost:12434/engines/v1/`
    - Set `quarkus.langchain4j.openai.chat-model.model-name=ai/smollm2:360M-Q4_K_M`
    - Set `quarkus.langchain4j.openai.api-key=dummy`
    - Set `quarkus.langchain4j.openai.chat-model.temperature=0.7`
    - Set `quarkus.langchain4j.openai.timeout=30s`
    - Reference: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/resources/application.properties` for property namespace
  - [x] 1.4 Copy Dockerfile templates from history service
    - Copy all four Dockerfiles from `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-history-service/src/main/docker/` to the new service's `src/main/docker/`
    - Files: `Dockerfile.jvm`, `Dockerfile.legacy-jar`, `Dockerfile.native`, `Dockerfile.native-micro`
    - No modifications needed; these are standard Quarkus Dockerfile templates
  - [x] 1.5 Verify project compiles
    - Run Maven compile on the new project to confirm the pom.xml resolves all dependencies
    - Confirm no compilation errors from the empty source tree

**Acceptance Criteria:**
- Project directory exists at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop-receipt-service/`
- `pom.xml` has LangChain4j BOM imported before Quarkus BOM in `dependencyManagement`
- All Camel Quarkus and LangChain4j dependencies are present
- `application.properties` configures port 8087 and LLM connection to Docker Model Runner
- Dockerfile templates are present in `src/main/docker/`
- Project compiles cleanly with `mvn compile`

---

### New Service - Camel Routes and REST Endpoint

#### Task Group 2: Receipt DTOs, Camel Agentic Routes, and REST Endpoint
**Dependencies:** Task Group 1

- [x] 2.0 Complete receipt service Camel routes and REST endpoint
  - [x] 2.1 Write 6-8 focused tests for the receipt REST endpoint
    - Test `POST /api/receipt` returns 200 OK with JSON response
    - Test response contains `personalizedMessage`, `customerName`, `items`, and `total` fields
    - Test `customerName` in response matches the request input
    - Test `total` in response matches the request input
    - Test `items` list in response is non-empty when items are provided in the request
    - Test that a request with valid order data returns a non-empty `personalizedMessage`
    - Test fallback: when LLM is unavailable, response still contains a valid `personalizedMessage` with the generic fallback message format ("Thank you for your order, [name]!")
    - Test response content type is `application/json`
    - Place in: `io.arrogantprogrammer.receipt.ReceiptRouteTest`
    - Use `@QuarkusTest` with RestAssured `given/when/then` pattern
  - [x] 2.2 Create `ReceiptLineItem` Java record
    - Package: `io.arrogantprogrammer.receipt`
    - File: `src/main/java/io/arrogantprogrammer/receipt/ReceiptLineItem.java`
    - Fields: `name` (String), `quantity` (int), `size` (String), `unitPrice` (BigDecimal)
    - Simple Java Record for deserializing individual line items from the inbound request
  - [x] 2.3 Create `ReceiptRequest` Java record
    - Package: `io.arrogantprogrammer.receipt`
    - File: `src/main/java/io/arrogantprogrammer/receipt/ReceiptRequest.java`
    - Fields: `customerName` (String), `items` (List of ReceiptLineItem), `total` (BigDecimal)
    - Models the inbound JSON body sent from the main app's OrderResource
  - [x] 2.4 Create `ReceiptResponse` Java record
    - Package: `io.arrogantprogrammer.receipt`
    - File: `src/main/java/io/arrogantprogrammer/receipt/ReceiptResponse.java`
    - Fields: `personalizedMessage` (String), `customerName` (String), `items` (List of ReceiptLineItem), `total` (BigDecimal)
    - Models the outbound JSON response returned to the main app
  - [x] 2.5 Create the Camel REST DSL route for `POST /api/receipt`
    - Package: `io.arrogantprogrammer.receipt`
    - File: `src/main/java/io/arrogantprogrammer/receipt/ReceiptRouteBuilder.java`
    - Extend `org.apache.camel.builder.RouteBuilder`
    - Define `restConfiguration()` with `component("platform-http")` and `bindingMode(RestBindingMode.json)`
    - Define `rest("/api/receipt").post().type(ReceiptRequest.class).outType(ReceiptResponse.class).to("direct:processReceipt")`
    - The `direct:processReceipt` route handles the agentic LLM flow (implemented in 2.7)
  - [x] 2.6 Create Camel tool consumer routes for history and weather
    - Add to `ReceiptRouteBuilder` (or a separate `ToolRouteBuilder` class)
    - **History tool route**: `from("langchain4j-tools:historyTool?tags=receipt&description=Get a historical event that happened on this day")` which calls `GET http://localhost:8086/api/history/today` via `to("http://localhost:8086/api/history/today")` and converts the response body to a String
    - **Weather tool route**: `from("langchain4j-tools:weatherTool?tags=receipt&description=Get current weather conditions")` which calls `GET http://localhost:8085/api/weather` via `to("http://localhost:8085/api/weather")` and converts the response body to a String
    - Tool descriptions must be short and unambiguous for the small 360M parameter model
    - These are consumer routes -- the LLM agent decides when to invoke them
  - [x] 2.7 Implement the `direct:processReceipt` agentic route
    - Route receives `ReceiptRequest` body from the REST endpoint
    - Extract customer name, items, and total from the request
    - Build a `List<ChatMessage>` with:
      - System message: instruct the LLM to act as a friendly coffeeshop assistant that writes short, warm, personalized receipt messages (1-2 sentences) incorporating weather and historical facts when available
      - User message: include customer name, items ordered, and total, then ask for a personalized message
    - Send the chat messages to `langchain4j-tools:receipt` (producer) with the `receipt` tag so the LLM can invoke the registered tool routes
    - Extract the LLM response text as the `personalizedMessage`
    - Build and return a `ReceiptResponse` with the personalized message plus the original receipt data
    - Keep prompts concise for the small `smollm2:360M-Q4_K_M` model
  - [x] 2.8 Implement graceful fallback error handling
    - Wrap the LLM agent invocation in Camel `doTry`/`doCatch` or `onException` error handling
    - If the LLM, history service, or weather service is unreachable, return a valid `ReceiptResponse` with the generic fallback message: `"Thank you for your order, [customerName]!"`
    - Log a warning using Camel logging when falling back so operators can diagnose connectivity issues
    - The receipt data (customer name, items, total) must always be returned regardless of LLM availability
    - Reference: fallback pattern from `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/trending/application/TrendingService.java`
  - [x] 2.9 Ensure receipt service tests pass
    - Run ONLY the 6-8 tests written in 2.1
    - Verify `POST /api/receipt` returns valid JSON with all required fields
    - Verify fallback behavior works when LLM is unavailable
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- `ReceiptRequest`, `ReceiptLineItem`, and `ReceiptResponse` records are defined with correct fields
- `POST /api/receipt` accepts JSON order data and returns a JSON response with personalized message and receipt data
- Two Camel tool consumer routes are registered for history and weather lookups
- The LLM agent autonomously decides which tools to invoke (NOT pre-orchestrated)
- Fallback returns a valid receipt with generic message when LLM/services are unavailable
- Warning is logged during fallback
- The 6-8 tests written in 2.1 pass

---

### Main App - API Enrichment

#### Task Group 3: OrderResource Modification and Response DTO
**Dependencies:** Task Group 2 (receipt service must be defined so the contract is known)

- [x] 3.0 Complete main app API enrichment
  - [x] 3.1 Write 4-6 focused tests for the modified OrderResource
    - Test `POST /api/orders` still returns 201 Created with order data
    - Test response includes `personalizedMessage` field
    - Test `personalizedMessage` is a non-empty string when receipt service is available
    - Test fallback: when receipt service is unavailable, `POST /api/orders` still returns 201 with order data and a generic `personalizedMessage` ("Thank you for your order!")
    - Test that existing `OrderDTO` fields (id, customerName, orderStatus, total, createdAt, lineItems) are still present in the response
    - Place in: `io.arrogantprogrammer.order.infrastructure.OrderResourceReceiptTest`
    - Use `@QuarkusTest` with RestAssured
  - [x] 3.2 Create `OrderWithReceiptDTO` response record
    - Package: `io.arrogantprogrammer.order.infrastructure.dto`
    - File: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/dto/OrderWithReceiptDTO.java`
    - Fields: `id` (UUID), `customerName` (String), `orderStatus` (String), `total` (BigDecimal), `createdAt` (LocalDateTime), `lineItems` (List of OrderLineItemDTO), `personalizedMessage` (String)
    - Wraps existing `OrderDTO` fields plus the `personalizedMessage` from the receipt service
    - Reference: existing `OrderDTO` record at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/dto/OrderDTO.java`
  - [x] 3.3 Add mapper method for `OrderWithReceiptDTO`
    - Add a static method to `OrderDtoMapper`: `toOrderWithReceiptDto(Order order, String personalizedMessage)` that creates an `OrderWithReceiptDTO`
    - Reuses the existing `toDto(OrderLineItem)` mapping for line items
    - File: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/dto/OrderDtoMapper.java`
  - [x] 3.4 Modify `OrderResource.createOrder()` to call receipt service
    - File: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/OrderResource.java`
    - After `orderService.createOrder()`, make a REST client call to `http://localhost:8087/api/receipt` via Java's `HttpClient` or a Quarkus REST client
    - Build the receipt request body with: `customerName`, line items (name, quantity, size, unitPrice), and `total` from the created order
    - Parse the receipt service response to extract `personalizedMessage`
    - Return `OrderWithReceiptDTO` (via `OrderDtoMapper.toOrderWithReceiptDto()`) instead of plain `OrderDTO`
    - The response status remains 201 Created with Location header
  - [x] 3.5 Implement fallback when receipt service is unavailable
    - Wrap the receipt service call in a try-catch block
    - On any exception (connection refused, timeout, parse error), fall back to a generic message: `"Thank you for your order!"`
    - Log a warning using `LOG.warnf()` so operators can diagnose receipt service connectivity
    - The order flow must NEVER be blocked by receipt service failures
    - Return the `OrderWithReceiptDTO` with the fallback message
    - Reference: fallback pattern from `TrendingService.java`
  - [x] 3.6 Ensure modified OrderResource tests pass
    - Run ONLY the 4-6 tests written in 3.1
    - Verify `POST /api/orders` returns enriched response with `personalizedMessage`
    - Verify fallback works when receipt service is down
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- `OrderWithReceiptDTO` record includes all `OrderDTO` fields plus `personalizedMessage`
- `POST /api/orders` returns 201 Created with `OrderWithReceiptDTO` containing the personalized message
- Receipt service failure does not block order creation
- Fallback generic message is returned when receipt service is unavailable
- Warning is logged during fallback
- The 4-6 tests written in 3.1 pass

---

### Frontend - Receipt Display Update

#### Task Group 4: Personalized Message Display in Receipt View
**Dependencies:** Task Group 3 (main app must return `personalizedMessage` in the response)

- [x] 4.0 Complete frontend receipt display update
  - [x] 4.1 Extract `personalizedMessage` from order response in `submitOrder()`
    - File: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/resources/META-INF/resources/index.html`
    - In `submitOrder()` (around line 134), the response is already stored in `this.orderResult = orderData`
    - The `personalizedMessage` field will automatically be available as `orderResult.personalizedMessage` since the JSON response now includes it
    - No changes to the `submitOrder()` function body are needed -- the field is included in the `OrderWithReceiptDTO` response and parsed automatically
  - [x] 4.2 Add personalized message display element to receipt section
    - Insert a new element between the "Order Confirmed!" header (line 437) and the "Order Details" grid (line 441)
    - Create a warm-toned banner/card element using Tailwind CSS:
      - Container: `bg-amber-50 border border-amber-200 rounded-lg p-4 mb-6`
      - Text: `text-amber-800 italic text-center`
    - Bind text with Alpine.js: `x-text="orderResult?.personalizedMessage"`
    - Conditionally show with Alpine.js: `x-show="orderResult?.personalizedMessage"` so it hides gracefully when the message is null or empty
    - Reference: existing receipt display at lines 429-498 of `index.html`
  - [x] 4.3 Verify frontend integration visually
    - Confirm the personalized message banner appears between "Order Confirmed!" and the order details grid
    - Confirm the banner hides gracefully when `personalizedMessage` is null or empty
    - Confirm the warm amber styling is consistent with the existing color scheme (`bg-amber-50`, `border-amber-200`, `text-amber-800`)
    - Confirm the receipt still displays correctly with all existing elements (order ID, customer, status, date, line items, total, action buttons)

**Acceptance Criteria:**
- Personalized message appears as a visually distinct amber-toned banner between the "Order Confirmed!" header and the order details grid
- Alpine.js `x-show` hides the banner when `personalizedMessage` is null or empty
- Alpine.js `x-text` binds the message text from `orderResult.personalizedMessage`
- Existing receipt display elements are unchanged and functional
- Styling uses the existing amber color scheme (`bg-amber-50`, `border-amber-200`, `text-amber-800`) with italic text

---

### New Service - Integration Test

#### Task Group 5: Receipt Service Integration Test
**Dependencies:** Task Group 2

- [x] 5.0 Complete receipt service integration test
  - [x] 5.1 Create `ReceiptRouteIT` integration test
    - Package: `io.arrogantprogrammer.receipt`
    - File: `coffeeshop-receipt-service/src/test/java/io/arrogantprogrammer/receipt/ReceiptRouteIT.java`
    - Annotate with `@QuarkusIntegrationTest`
    - Extend `ReceiptRouteTest` -- no additional test methods needed
    - Follows Quarkus convention: same tests run in packaged (JAR) mode
    - Reference: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-history-service/src/test/java/io/arrogantprogrammer/history/HistoricalEventEndpointIT.java`
  - [x] 5.2 Verify integration test passes
    - Run the integration test to confirm the packaged application works
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- `ReceiptRouteIT` extends `ReceiptRouteTest` and is annotated with `@QuarkusIntegrationTest`
- Integration test passes when run in packaged mode

---

### Testing

#### Task Group 6: Test Review and Gap Analysis
**Dependencies:** Task Groups 1-5

- [x] 6.0 Review existing tests and fill critical gaps only
  - [x] 6.1 Review tests from Task Groups 2, 3, and 5
    - Review the 6-8 tests from Task Group 2 (receipt service endpoint and fallback)
    - Review the 4-6 tests from Task Group 3 (modified OrderResource)
    - Review the integration test from Task Group 5
    - Total existing tests: approximately 11-15 tests
  - [x] 6.2 Analyze test coverage gaps for this feature only
    - Identify critical user workflows that lack test coverage
    - Focus ONLY on gaps related to personalized receipt message requirements
    - Do NOT assess entire application test coverage
    - Prioritize end-to-end workflows: order creation -> receipt service call -> personalized message in response
  - [x] 6.3 Write up to 10 additional strategic tests maximum
    - Potential gap tests to consider:
      - Test receipt service returns valid response when both tool routes (history and weather) are unreachable
      - Test receipt service returns valid response when only one tool route is unreachable
      - Test that `ReceiptRequest` correctly deserializes JSON with multiple line items
      - Test that `ReceiptResponse` JSON output includes all required fields with correct types
      - Test main app `POST /api/orders` response still includes Location header after modification
      - Test main app fallback message matches expected generic format ("Thank you for your order!")
      - Test receipt service handles empty items list gracefully
      - Test receipt service handles null or empty customer name gracefully
      - Test end-to-end: main app order creation returns `personalizedMessage` field in JSON response body
      - Test receipt service tool routes are registered (smoke test that Camel context starts)
    - Maximum of 10 additional tests -- skip if existing tests already cover these areas
  - [x] 6.4 Run all feature-specific tests
    - Run ONLY tests related to the personalized receipt message feature:
      - Receipt service tests (from 2.1 and 5.1)
      - Modified OrderResource tests (from 3.1)
      - Additional gap tests (from 6.3)
    - Expected total: approximately 21-25 tests maximum
    - Do NOT run the entire application test suite
    - Verify all critical workflows pass

**Acceptance Criteria:**
- All feature-specific tests pass (approximately 21-25 tests total)
- Critical user workflows for this feature are covered: order creation -> receipt service call -> personalized message returned -> fallback on failure
- No more than 10 additional tests added when filling in testing gaps
- Testing focused exclusively on personalized receipt message requirements

---

## Execution Order

Recommended implementation sequence based on technical dependencies:

```
1. Task Group 1: Receipt Service Maven Project and Configuration
   |
   +---> 2. Task Group 2: Receipt DTOs, Camel Agentic Routes, and REST Endpoint
         |
         +---> 3. Task Group 3: OrderResource Modification and Response DTO
         |     |
         |     +---> 4. Task Group 4: Personalized Message Display in Receipt View
         |
         +---> 5. Task Group 5: Receipt Service Integration Test
               |
               +---> 6. Task Group 6: Test Review and Gap Analysis
```

**Notes:**
- Task Group 1 must complete first so the new project compiles and dependencies are resolved
- Task Group 2 is the core receipt service implementation; it must be complete before the main app can integrate against its `POST /api/receipt` contract
- Task Groups 3 and 5 can proceed in parallel after Task Group 2 (main app integration and receipt service integration test are independent)
- Task Group 4 depends on Task Group 3 because the frontend reads `personalizedMessage` from the enriched `POST /api/orders` response
- Task Group 6 runs last as a final verification pass across all three codebases

## File Structure

After implementation, the following files will be created or modified:

**New files (receipt service):**
```
coffeeshop-receipt-service/
  pom.xml
  src/main/java/io/arrogantprogrammer/receipt/
    ReceiptLineItem.java          (Java Record)
    ReceiptRequest.java           (Java Record)
    ReceiptResponse.java          (Java Record)
    ReceiptRouteBuilder.java      (Camel RouteBuilder with REST DSL, tool routes, agentic flow)
    ChatModelProducer.java        (CDI producer for ChatModel bean)
  src/main/resources/
    application.properties
  src/main/docker/
    Dockerfile.jvm
    Dockerfile.legacy-jar
    Dockerfile.native
    Dockerfile.native-micro
  src/test/java/io/arrogantprogrammer/receipt/
    ReceiptRouteTest.java         (@QuarkusTest)
    ReceiptRouteIT.java           (@QuarkusIntegrationTest)
```

**Modified files (main app):**
```
coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/
  OrderResource.java              (modified: add receipt service call + fallback)
  dto/
    OrderWithReceiptDTO.java      (new: enriched response record)
    OrderDtoMapper.java           (modified: add toOrderWithReceiptDto method)

coffeeshop26/src/main/resources/META-INF/resources/
  index.html                      (modified: add personalized message banner in receipt section)

coffeeshop26/src/test/java/io/arrogantprogrammer/order/infrastructure/
  OrderResourceReceiptTest.java   (new: tests for receipt integration)
```

## Reference Files

- History service project structure: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-history-service/pom.xml`
- History service Dockerfiles: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-history-service/src/main/docker/`
- Weather service DTO: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-weather-service/src/main/java/io/arrogantprogrammer/weather/WeatherConditionsDTO.java`
- History service DTO: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26-history-service/src/main/java/io/arrogantprogrammer/history/HistoricalEventDTO.java`
- TrendingService fallback pattern: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/trending/application/TrendingService.java`
- OrderResource (to modify): `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/OrderResource.java`
- OrderDTO: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/dto/OrderDTO.java`
- OrderLineItemDTO: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/dto/OrderLineItemDTO.java`
- OrderDtoMapper: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/dto/OrderDtoMapper.java`
- Frontend receipt display: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/resources/META-INF/resources/index.html` (lines 429-498)
- Main app LLM config: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/resources/application.properties`
