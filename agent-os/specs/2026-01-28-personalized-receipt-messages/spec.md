# Specification: Personalized Receipt Messages

## Goal
Build a standalone Camel Quarkus agentic service (`coffeeshop-receipt-service`) that uses the LLM tool-use pattern to generate personalized receipt messages incorporating weather and historical event data, integrate it with the main coffeeshop app's order flow, and display the personalized message on the frontend receipt.

## User Stories
- As a customer, I want to receive a personalized message on my receipt that references the weather and a fun historical fact so that my coffeeshop experience feels unique and memorable
- As a shop owner, I want the receipt to always display correctly with a fallback generic message so that the customer experience is never broken when AI services are unavailable

## Specific Requirements

**New Standalone Camel Quarkus Application (`coffeeshop-receipt-service`)**
- Create a new Maven project in `/coffeeshop-receipt-service/` at the same level as sibling services
- Use Quarkus 3.31.1, Java 25, matching the sibling service conventions
- Import the LangChain4j BOM (`dev.langchain4j:langchain4j-bom`) FIRST in `dependencyManagement`, before the Quarkus BOM
- Dependencies: `camel-quarkus-langchain4j-chat`, `camel-quarkus-langchain4j-tools`, `camel-quarkus-rest`, `camel-quarkus-http`, `camel-quarkus-jackson`, `quarkus-arc`, `quarkus-junit5`, `rest-assured`
- Run on port 8087 (following the pattern: weather=8085, history=8086, receipt=8087)
- Package: `io.arrogantprogrammer.receipt`
- Include Dockerfile templates matching the sibling service pattern

**Receipt REST Endpoint**
- Expose `POST /api/receipt` accepting a JSON body with order data (customer name, line items with name/quantity/size/unitPrice, total)
- Define a `ReceiptRequest` record to model the inbound order data and a `ReceiptLineItem` record for each item
- Define a `ReceiptResponse` record containing: `personalizedMessage` (String), `customerName` (String), `items` (List of line item details), and `total` (BigDecimal)
- The Camel REST DSL route receives the request, invokes the LLM agent, and returns the `ReceiptResponse`
- Return 200 OK with the JSON response

**Camel LangChain4j Tool-Use Agentic Pattern**
- Define a Camel `RouteBuilder` that configures the agentic flow using `langchain4j-tools` and `langchain4j-chat` components
- Register two tool consumer routes the LLM can invoke:
  - **History tool**: `from("langchain4j-tools:historyTool?tags=receipt&description=Get a historical event that happened on this day&...")` which calls `GET http://localhost:8086/api/history/today` via the Camel HTTP component and returns the event data as a string
  - **Weather tool**: `from("langchain4j-tools:weatherTool?tags=receipt&description=Get current weather conditions&...")` which calls `GET http://localhost:8085/api/weather` via the Camel HTTP component and returns the weather data as a string
- The producer route sends a `List<ChatMessage>` (system message + user message with order context) to `langchain4j-tools` with the `receipt` tag, so the LLM decides which tools to call
- The LLM autonomously decides which tools to invoke based on the prompt; the route does NOT pre-orchestrate the calls

**LLM Prompt Design**
- System message: instruct the LLM to act as a friendly coffeeshop assistant that writes short, warm, personalized receipt messages (1-2 sentences) incorporating weather and historical facts when available
- User message: include the customer name, items ordered, and total, then ask for a personalized message
- Keep prompts concise and direct since the model (`smollm2:360M-Q4_K_M`) is a small 360M-parameter model with limited capacity for complex reasoning
- Tool descriptions must be short and unambiguous so the small model can reliably decide to invoke them

**LLM and Docker Model Runner Configuration**
- Configure in `application.properties`: base URL `http://localhost:12434/engines/v1/`, model `ai/smollm2:360M-Q4_K_M`, API key `dummy`, temperature `0.7`, timeout `30s`
- Use the `quarkus.langchain4j.openai.*` property namespace consistent with the main app's configuration
- The chat model is autowired into the Camel LangChain4j components via the Quarkus CDI registry

**Graceful Fallback Behavior**
- Wrap the LLM agent invocation in error handling (Camel `doTry`/`doCatch` or `onException`)
- If the LLM, history service, or weather service is unreachable, return a valid `ReceiptResponse` with a generic fallback message: "Thank you for your order, [customerName]!"
- Log a warning when falling back so operators can diagnose connectivity issues
- The receipt data (customer name, items, total) must always be returned regardless of LLM availability

**Main App OrderResource Modification**
- After creating the order in `OrderResource.createOrder()`, call the receipt service at `http://localhost:8087/api/receipt` via a REST client, passing the order data (customer name, line items, total)
- Define a new response DTO (e.g., `OrderWithReceiptDTO`) that wraps the existing `OrderDTO` fields plus a `personalizedMessage` string field
- If the receipt service call fails, fall back to returning the `OrderDTO` data with a generic message (e.g., "Thank you for your order!") so the order flow is never blocked
- The `POST /api/orders` endpoint returns the enriched response containing both order data and personalized message

**Frontend Receipt Display Update**
- Add a new `personalizedMessage` property read from the order response in the `submitOrder()` function
- Display the personalized message in the receipt section between the "Order Confirmed!" header and the order details grid
- Style as a visually distinct element (e.g., an amber/warm-toned card or banner with italic text) consistent with the existing Tailwind amber color scheme
- If `personalizedMessage` is null or empty, hide the message element gracefully using Alpine.js `x-show`

**Unit and Integration Tests**
- Test the receipt REST endpoint with a mock LLM response to verify the response structure
- Test the fallback behavior when the LLM is unavailable
- Use `@QuarkusTest` and RestAssured following the sibling service test patterns
- Test the main app's modified `OrderResource` to verify it handles receipt service failures gracefully

## Visual Design
No visual assets provided. The personalized message should appear as a warm-toned banner between the "Order Confirmed!" header and the order details grid, using the existing amber color scheme and card styling from `index.html`.

## Existing Code to Leverage

**History Service project structure (`coffeeshop26-history-service/`)**
- Mirror the Maven POM structure (Quarkus 3.31.1, Java 25, plugin configuration, native profile) as the base for the new receipt service
- Reuse the Dockerfile templates from `src/main/docker/`
- `HistoricalEventDTO` record (`year`, `month`, `day`, `event`) defines the JSON shape returned by `GET /api/history/today` that the history tool route must parse

**Weather Service DTO (`coffeeshop26-weather-service/`)**
- `WeatherConditionsDTO` record (`temperature`, `condition`, `description`) defines the JSON shape returned by `GET /api/weather` that the weather tool route must parse

**TrendingService fallback pattern (`trending/application/TrendingService.java`)**
- Demonstrates the try/catch/fallback approach: attempt LLM call, catch exceptions, fall back to a plain-text default message
- Uses `DEFAULT_SUMMARY` constant and `Log.warnf()` for fallback logging
- The receipt service should replicate this pattern using Camel error handling constructs

**OrderResource and Order DTOs (`order/infrastructure/`)**
- `OrderResource.createOrder()` is the method to modify: after `orderService.createOrder()`, add a REST client call to the receipt service
- `OrderDTO` and `OrderLineItemDTO` records define the data that must be mapped into the `ReceiptRequest` sent to the receipt service
- The response must be enriched from `OrderDTO` to a new DTO that includes `personalizedMessage`

**Frontend submitOrder and receipt display (`index.html`)**
- `submitOrder()` (line 134) calls `POST /api/orders` and stores the response in `orderResult` -- needs to also extract `personalizedMessage` from the response
- Receipt display section (lines 429-498) shows order details with Alpine.js `x-text` bindings -- needs a new element inserted for the personalized message

## Out of Scope
- Database or persistence layer in the receipt service (it is stateless)
- Caching of previously generated messages
- Authentication or authorization on any endpoint
- Changes to the existing order creation domain logic (only the API response is enriched)
- Changes to the history service or weather service codebases
- Docker Compose configuration updates (deferred to roadmap item 12)
- Rate limiting or throttling of LLM calls
- Message history or conversation memory in the LLM agent
- Streaming or Server-Sent Events for the personalized message generation
- Custom model fine-tuning or model selection beyond the configured `smollm2:360M-Q4_K_M`
