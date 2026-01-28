# Task Breakdown: Order Placement API

## Overview
Total Tasks: 16 sub-tasks across 3 task groups

This spec implements JAX-RS REST API endpoints for creating orders and retrieving order details, following existing DDD architecture patterns in the coffeeshop26 application.

## Task List

### Infrastructure Layer - DTOs

#### Task Group 1: Request and Response DTOs
**Dependencies:** None (builds on existing Order domain model)

- [x] 1.0 Complete DTO layer
  - [x] 1.1 Create CreateOrderLineItemRequest record
    - Package: `order.infrastructure.dto`
    - Fields: itemType (String), itemId (Long), quantity (int), size (String, nullable)
    - Use String for enum fields for JSON compatibility (following DrinkDTO pattern)
    - Reference: CreateOrderLineItemCommand record for field structure
  - [x] 1.2 Create CreateOrderRequest record
    - Package: `order.infrastructure.dto`
    - Fields: customerName (String), lineItems (List of CreateOrderLineItemRequest)
    - Represents the JSON request body for POST /api/orders
  - [x] 1.3 Create OrderLineItemDTO record
    - Package: `order.infrastructure.dto`
    - Fields: id (Long), itemType (String), itemId (Long), itemName (String), quantity (int), size (String, nullable), unitPrice (BigDecimal)
    - Use String for enum fields for consistent JSON serialization
  - [x] 1.4 Create OrderDTO record
    - Package: `order.infrastructure.dto`
    - Fields: id (UUID), customerName (String), orderStatus (String), total (BigDecimal), createdAt (LocalDateTime), lineItems (List of OrderLineItemDTO)
    - Represents the JSON response body for order endpoints

**Acceptance Criteria:**
- All DTO records compile without errors
- DTOs use String for enum fields (itemType, size, orderStatus)
- DTOs are located in `order.infrastructure.dto` package
- Record structure matches JSON request/response format from spec

### Infrastructure Layer - Mapper

#### Task Group 2: OrderDtoMapper Utility Class
**Dependencies:** Task Group 1 (DTOs must exist)

- [x] 2.0 Complete mapper layer
  - [x] 2.1 Write 4-6 focused tests for OrderDtoMapper
    - Test toDto(Order) converts entity to OrderDTO correctly
    - Test toDto(OrderLineItem) converts entity to OrderLineItemDTO correctly
    - Test toOrderDtoList(List of Order) converts list correctly
    - Test toCommand(CreateOrderLineItemRequest) converts request to command correctly
    - Test enum to String conversion (ItemType, Size, OrderStatus)
    - Test nullable size field handling
  - [x] 2.2 Create OrderDtoMapper static utility class
    - Package: `order.infrastructure.dto`
    - Private constructor (non-instantiable, following DtoMapper pattern)
    - Reference: Existing DtoMapper class for structural pattern
  - [x] 2.3 Implement toDto(OrderLineItem) method
    - Convert OrderLineItem entity to OrderLineItemDTO
    - Convert ItemType enum to String
    - Convert Size enum to String (handle null for pastries)
    - Include itemName and unitPrice from entity
  - [x] 2.4 Implement toDto(Order) method
    - Convert Order entity to OrderDTO
    - Convert OrderStatus enum to String
    - Map all line items using toDto(OrderLineItem)
    - Include total and createdAt from entity
  - [x] 2.5 Implement toOrderDtoList(List of Order) method
    - Convert list of Order entities to list of OrderDTOs
    - Use stream().map() pattern
  - [x] 2.6 Implement toCommand(CreateOrderLineItemRequest) method
    - Convert CreateOrderLineItemRequest DTO to CreateOrderLineItemCommand
    - Convert String itemType to ItemType enum
    - Convert String size to Size enum (handle null)
    - Pass through itemId and quantity
  - [x] 2.7 Ensure mapper tests pass
    - Run ONLY the 4-6 tests written in 2.1
    - Verify all conversion methods work correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- The 4-6 tests written in 2.1 pass
- OrderDtoMapper is a static utility class with private constructor
- All toDto() methods correctly convert entities to DTOs
- toCommand() correctly converts request DTO to domain command
- Enum values are properly converted to/from Strings

### Infrastructure Layer - Resource

#### Task Group 3: OrderResource JAX-RS Endpoints
**Dependencies:** Task Group 2 (Mapper must exist)

- [x] 3.0 Complete resource layer
  - [x] 3.1 Write 6-8 focused tests for OrderResource endpoints
    - Test POST /api/orders returns 201 Created with OrderDTO
    - Test POST /api/orders includes Location header
    - Test POST /api/orders returns 400 for invalid request (empty name, missing items)
    - Test POST /api/orders returns 404 for non-existent menu item
    - Test GET /api/orders/{id} returns 200 OK with OrderDTO
    - Test GET /api/orders/{id} returns 404 for non-existent order
    - Test GET /api/orders returns 200 OK with list of OrderDTOs
    - Test GET /api/orders returns empty array when no orders exist
  - [x] 3.2 Create OrderResource class structure
    - Package: `order.infrastructure`
    - Class-level annotations: @Path("/api/orders"), @Produces(APPLICATION_JSON), @Consumes(APPLICATION_JSON)
    - Inject OrderService via CDI @Inject
    - Add JBoss Logger for debug logging
    - Reference: MenuResource for structural pattern
  - [x] 3.3 Implement POST /api/orders endpoint
    - Method annotation: @POST
    - Accept CreateOrderRequest as parameter
    - Convert line items to commands using OrderDtoMapper.toCommand()
    - Call OrderService.createOrder(customerName, commands)
    - Return Response with 201 CREATED status
    - Include Location header: `/api/orders/{uuid}`
    - Include OrderDTO in response body
    - Add debug logging with Logger.debugf()
  - [x] 3.4 Implement GET /api/orders/{id} endpoint
    - Method annotation: @GET, @Path("/{id}")
    - Accept UUID path parameter
    - Call OrderService.getOrderById(id)
    - Return 200 OK with OrderDTO if found
    - Throw NotFoundException if order does not exist (following AdminMenuResource pattern)
    - Add debug logging with Logger.debugf()
  - [x] 3.5 Implement GET /api/orders endpoint
    - Method annotation: @GET
    - Call OrderService.getAllOrders()
    - Convert to list of OrderDTOs using OrderDtoMapper.toOrderDtoList()
    - Return 200 OK with list (empty array if no orders)
    - Add debug logging with Logger.debugf()
  - [x] 3.6 Ensure resource tests pass
    - Run ONLY the 6-8 tests written in 3.1
    - Verify all endpoints return correct status codes
    - Verify response bodies match expected DTO structure
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- The 6-8 tests written in 3.1 pass
- POST /api/orders creates orders and returns 201 with Location header
- GET /api/orders/{id} returns order details or 404
- GET /api/orders returns list of all orders
- Error responses use Quarkus default exception mapping
- Debug logging present on all endpoints

## Execution Order

Recommended implementation sequence:

1. **Task Group 1: DTOs** - Create the data transfer objects first as they have no dependencies and are required by the mapper
2. **Task Group 2: Mapper** - Implement the OrderDtoMapper after DTOs exist, as it converts between DTOs and domain objects
3. **Task Group 3: Resource** - Implement the JAX-RS endpoints last, as they depend on both DTOs and the mapper

## File Locations

All new files should be created in:
- DTOs: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/dto/`
- Mapper: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/dto/`
- Resource: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/infrastructure/`
- Tests: `coffeeshop26/src/test/java/io/arrogantprogrammer/order/infrastructure/`

## Reference Files

- MenuResource: `coffeeshop26/src/main/java/io/arrogantprogrammer/menu/infrastructure/MenuResource.java`
- AdminMenuResource: `coffeeshop26/src/main/java/io/arrogantprogrammer/menu/infrastructure/AdminMenuResource.java`
- DtoMapper: `coffeeshop26/src/main/java/io/arrogantprogrammer/menu/infrastructure/dto/DtoMapper.java`
- DrinkDTO: `coffeeshop26/src/main/java/io/arrogantprogrammer/menu/infrastructure/dto/DrinkDTO.java`
- OrderService: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/application/OrderService.java`
- CreateOrderLineItemCommand: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/application/CreateOrderLineItemCommand.java`
