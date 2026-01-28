# Specification: Order Placement API

## Goal
Implement JAX-RS REST API endpoints for creating orders and retrieving order details, validating order contents against available menu items and following existing DDD architecture patterns.

## User Stories
- As a customer, I want to place an order with my name and selected items so that the barista can prepare my drinks and pastries
- As a customer, I want to retrieve my order by ID so that I can check its status and details

## Specific Requirements

**POST /api/orders - Create Order**
- Accept JSON body with customerName (String) and lineItems array
- Each lineItem contains itemType (DRINK/PASTRY), itemId (Long), quantity (int), and size (String, required for drinks)
- Validate all line items against available menu items via OrderService
- Return 201 Created with OrderDTO in response body
- Include Location header pointing to new order URL (e.g., `/api/orders/{uuid}`)
- Return 400 Bad Request for validation failures (empty name, missing items, invalid quantity)
- Return 404 Not Found if referenced menu item does not exist

**GET /api/orders/{id} - Get Order by UUID**
- Accept UUID path parameter for order ID
- Return 200 OK with OrderDTO containing full order details and line items
- Return 404 Not Found if order does not exist
- Include all line item details with denormalized item names and captured prices

**GET /api/orders - List All Orders**
- Return 200 OK with List of OrderDTO objects
- Return empty array if no orders exist
- Include full order details for each order in the list

**Request DTOs (Java records in order.infrastructure.dto package)**
- CreateOrderRequest: customerName (String), lineItems (List of CreateOrderLineItemRequest)
- CreateOrderLineItemRequest: itemType (String), itemId (Long), quantity (int), size (String, nullable)
- Use String for enum fields in DTOs for JSON compatibility (following DrinkDTO pattern)
- Mapper converts String to enum when calling OrderService

**Response DTOs (Java records in order.infrastructure.dto package)**
- OrderDTO: id (UUID), customerName (String), orderStatus (String), total (BigDecimal), createdAt (LocalDateTime), lineItems (List of OrderLineItemDTO)
- OrderLineItemDTO: id (Long), itemType (String), itemId (Long), itemName (String), quantity (int), size (String, nullable), unitPrice (BigDecimal)
- Use String for enum fields for consistent JSON serialization

**OrderDtoMapper Utility Class**
- Create OrderDtoMapper in order.infrastructure.dto package following DtoMapper pattern
- Static utility class with private constructor (non-instantiable)
- toDto(Order): converts Order entity to OrderDTO
- toDto(OrderLineItem): converts OrderLineItem entity to OrderLineItemDTO
- toOrderDtoList(List of Order): converts list of orders to list of OrderDTOs
- toCommand(CreateOrderLineItemRequest): converts request DTO to CreateOrderLineItemCommand

**OrderResource JAX-RS Resource Class**
- Create OrderResource in order.infrastructure package following MenuResource pattern
- Use @Path("/api/orders") at class level
- Inject OrderService via CDI @Inject
- Include debug logging with JBoss Logger for each endpoint
- Use @Produces and @Consumes with MediaType.APPLICATION_JSON
- Return Response objects to enable Location header on POST

**Error Handling**
- Let Quarkus default exception mapping handle errors (no custom exception mappers)
- IllegalArgumentException from OrderService maps to 400 Bad Request
- IllegalStateException from OrderService maps to 500 Internal Server Error by default
- Use NotFoundException for 404 responses (following AdminMenuResource pattern)

## Visual Design
N/A - This is an API-only spec with no UI components.

## Existing Code to Leverage

**MenuResource and AdminMenuResource (JAX-RS patterns)**
- Follow same resource class structure with @Path, @GET, @POST annotations
- Use Response.status(Response.Status.CREATED).entity(dto).build() pattern for POST
- Use Response.ok(dto).build() for successful GET responses
- Use Logger.debugf() for parameterized debug logging

**DtoMapper (mapping pattern)**
- Create separate OrderDtoMapper following same static utility class pattern
- Use toDto() naming convention for entity-to-DTO conversion
- Convert enums to String for JSON compatibility in DTOs
- Use private constructor to prevent instantiation

**OrderService (business logic)**
- Use existing createOrder(customerName, List of CreateOrderLineItemCommand) method
- Use existing getOrderById(UUID) returning Optional of Order
- Use existing getAllOrders() returning List of Order
- Service handles validation and menu item lookup

**CreateOrderLineItemCommand (command record)**
- Map from CreateOrderLineItemRequest DTO to this command record
- Convert String itemType to ItemType enum, String size to Size enum
- Pass list of commands to OrderService.createOrder()

## Out of Scope
- Authentication and authorization (no security constraints)
- Rate limiting or throttling
- Pagination for order list endpoint
- Order modification after creation (PUT/PATCH endpoints)
- Order status update endpoints (deferred to later spec)
- Custom exception mappers (use Quarkus defaults)
- WebSocket or SSE for real-time updates
- Order search or filtering endpoints
- Order deletion endpoint
- UI components (covered in separate spec)
