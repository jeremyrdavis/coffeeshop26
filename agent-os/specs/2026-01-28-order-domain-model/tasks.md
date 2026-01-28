# Task Breakdown: Order Domain Model

## Overview
Total Tasks: 21 (across 4 task groups)

This spec implements the Order aggregate root with OrderLineItem child entities, following DDD patterns consistent with the existing menu bounded context. This is a backend-only domain model implementation (no API endpoints or UI).

## Task List

### Domain Layer - Enums

#### Task Group 1: Order Enums
**Dependencies:** None

- [x] 1.0 Complete Order enums
  - [x] 1.1 Write 3-4 focused tests for enum behaviors
    - Test OrderStatus enum values exist (PENDING, CONFIRMED, READY, COMPLETED, CANCELLED)
    - Test ItemType enum values exist (DRINK, PASTRY)
    - Test OrderStatus.valueOf() works correctly for valid values
    - Test ItemType.valueOf() works correctly for valid values
  - [x] 1.2 Create OrderStatus enum in `io.arrogantprogrammer.order.domain`
    - Values: PENDING, CONFIRMED, READY, COMPLETED, CANCELLED
    - Location: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/domain/OrderStatus.java`
    - Follow pattern from existing `Size.java` enum in menu domain
  - [x] 1.3 Create ItemType enum in `io.arrogantprogrammer.order.domain`
    - Values: DRINK, PASTRY
    - Location: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/domain/ItemType.java`
    - Simple enum with two values to distinguish line item types
  - [x] 1.4 Ensure enum tests pass
    - Run ONLY the 3-4 tests written in 1.1
    - Verify enums compile and values are accessible

**Acceptance Criteria:**
- OrderStatus enum has all 5 defined values
- ItemType enum has DRINK and PASTRY values
- All enum tests pass
- Enums follow existing project conventions

---

### Domain Layer - Entities

#### Task Group 2: Domain Entities and Aggregate Design
**Dependencies:** Task Group 1

- [x] 2.0 Complete domain entities
  - [x] 2.1 Write 6-8 focused tests for entity behaviors
    - Test Order creation with UUID and customerName
    - Test Order initializes with PENDING status
    - Test Order.addLineItem adds item to collection
    - Test Order.calculateTotal computes sum of (unitPrice * quantity)
    - Test Order.isValidTransition for valid transitions (PENDING->CONFIRMED, CONFIRMED->READY, READY->COMPLETED)
    - Test Order.isValidTransition rejects invalid transitions (PENDING->READY, COMPLETED->CANCELLED)
    - Test Order.isValidTransition allows any state->CANCELLED (except COMPLETED)
    - Test OrderLineItem creation with required fields
  - [x] 2.2 Create OrderLineItem entity
    - Location: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/domain/OrderLineItem.java`
    - Extend PanacheEntity for auto-generated Long ID
    - Fields:
      - `itemType` (ItemType enum, required)
      - `itemId` (Long, required - references Drink or Pastry ID)
      - `itemName` (String, required - denormalized for receipts)
      - `quantity` (int, required, must be positive)
      - `size` (Size enum from menu domain, nullable - only for drinks)
      - `unitPrice` (BigDecimal, precision 10 scale 2, required)
    - ManyToOne relationship to Order with `@JoinColumn(name = "order_id")`
    - Use `@Column(precision = 10, scale = 2)` for unitPrice matching existing pattern
    - Default constructor and builder/constructor for creation
  - [x] 2.3 Create Order entity (aggregate root)
    - Location: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/domain/Order.java`
    - Extend PanacheEntityBase (not PanacheEntity) for custom UUID primary key
    - Fields:
      - `id` (UUID, primary key with `@Id` annotation)
      - `customerName` (String, required)
      - `orderStatus` (OrderStatus enum, default PENDING)
      - `total` (BigDecimal, precision 10 scale 2)
      - `createdAt` (LocalDateTime, set at creation)
      - `lineItems` (List of OrderLineItem with cascade ALL, orphan removal)
    - Use `@GeneratedValue` strategy or manual UUID generation in constructor
    - OneToMany relationship with `cascade = CascadeType.ALL, orphanRemoval = true`
  - [x] 2.4 Implement Order.addLineItem method
    - Add line item to collection
    - Set the back-reference on the line item
    - Maintain bidirectional relationship integrity
  - [x] 2.5 Implement Order.calculateTotal method
    - Sum all line items: unitPrice * quantity
    - Return BigDecimal result
    - Use for computing total at order creation
  - [x] 2.6 Implement Order.isValidTransition method
    - Parameter: target OrderStatus
    - Return boolean indicating if transition is valid
    - Valid transitions:
      - PENDING -> CONFIRMED
      - CONFIRMED -> READY
      - READY -> COMPLETED
      - Any state -> CANCELLED (except from COMPLETED)
    - Used by OrderService to validate before status update
  - [x] 2.7 Implement Order.updateStatus method
    - Parameter: target OrderStatus
    - Call isValidTransition to validate
    - Throw IllegalStateException with descriptive message for invalid transitions
    - Update orderStatus field if valid
  - [x] 2.8 Ensure entity tests pass
    - Run ONLY the 6-8 tests written in 2.1
    - Verify all entity behaviors work correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- Order entity uses UUID as primary key with PanacheEntityBase
- OrderLineItem entity uses Long ID with PanacheEntity
- Bidirectional relationship between Order and OrderLineItem works
- Status transition logic correctly enforces state machine rules
- calculateTotal correctly sums line item prices
- All 6-8 entity tests pass

---

### Application Layer

#### Task Group 3: OrderService Application Layer
**Dependencies:** Task Group 2

- [x] 3.0 Complete OrderService
  - [x] 3.1 Write 6-8 focused tests for OrderService
    - Test createOrder successfully creates order with line items
    - Test createOrder throws exception when no line items provided
    - Test createOrder throws exception for invalid customer name (null/empty)
    - Test createOrder captures prices from MenuService and calculates total
    - Test updateOrderStatus successfully transitions valid states
    - Test updateOrderStatus throws IllegalStateException for invalid transitions
    - Test getOrderById returns Optional with order when found
    - Test getOrderById returns empty Optional when not found
  - [x] 3.2 Create OrderService class
    - Location: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/application/OrderService.java`
    - Use `@ApplicationScoped` annotation matching MenuService pattern
    - Inject MenuService for looking up current menu prices
    - Include section comments for Query Methods and Mutation Methods
  - [x] 3.3 Implement getOrderById method
    - Parameter: UUID orderId
    - Return: `Optional<Order>`
    - Use Panache findById with null check wrapped in Optional
  - [x] 3.4 Implement getAllOrders method
    - Return: `List<Order>`
    - Use Panache listAll() pattern
    - No pagination required for initial implementation
  - [x] 3.5 Implement createOrder method
    - Parameters: customerName (String), line item details (list of item type, item ID, quantity, size)
    - Validations:
      - Customer name must not be null or empty
      - At least one line item required
      - Quantity must be positive for each line item
      - Size required for DRINK items, must be null for PASTRY items
    - For each line item:
      - Look up menu item via MenuService (Drink or Pastry by ID)
      - Throw exception if menu item not found
      - Capture current price from menu item
      - Create OrderLineItem with captured data
    - Create Order with UUID, customerName, PENDING status, createdAt
    - Add all line items to Order
    - Calculate and set total using Order.calculateTotal()
    - Persist Order using Panache
    - Return created Order
    - Use `@Transactional` annotation
  - [x] 3.6 Implement updateOrderStatus method
    - Parameters: UUID orderId, OrderStatus newStatus
    - Find order by ID, throw exception if not found
    - Call Order.updateStatus (which validates and throws if invalid)
    - Return updated Order
    - Use `@Transactional` annotation
  - [x] 3.7 Create CreateOrderLineItemCommand record (optional helper)
    - Location: `coffeeshop26/src/main/java/io/arrogantprogrammer/order/application/CreateOrderLineItemCommand.java`
    - Record with: itemType, itemId, quantity, size (nullable)
    - Used as parameter for createOrder to encapsulate line item input
    - Makes the createOrder method signature cleaner
  - [x] 3.8 Ensure OrderService tests pass
    - Run ONLY the 6-8 tests written in 3.1
    - Verify service behaviors work correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- OrderService follows @ApplicationScoped pattern from MenuService
- createOrder validates all business rules before persisting
- createOrder captures current prices from MenuService
- updateOrderStatus enforces state machine transitions
- All mutating methods use @Transactional
- All 6-8 OrderService tests pass

---

### Testing

#### Task Group 4: Test Review and Integration Verification
**Dependencies:** Task Groups 1-3

- [x] 4.0 Review and verify complete implementation
  - [x] 4.1 Review tests from Task Groups 1-3
    - Review the 3-4 tests from Task Group 1 (enums)
    - Review the 6-8 tests from Task Group 2 (entities)
    - Review the 6-8 tests from Task Group 3 (OrderService)
    - Total existing tests: approximately 15-20 tests
  - [x] 4.2 Analyze test coverage gaps for Order domain only
    - Identify any critical business rules not covered
    - Focus ONLY on Order domain model requirements from spec
    - Prioritize integration between OrderService and domain entities
    - Do NOT assess entire application test coverage
  - [x] 4.3 Write up to 6 additional integration tests if needed
    - Test end-to-end order creation with both DRINK and PASTRY items
    - Test order creation with multiple line items calculates correct total
    - Test full status progression: PENDING -> CONFIRMED -> READY -> COMPLETED
    - Test cancellation from PENDING state
    - Test cancellation from CONFIRMED state
    - Test that COMPLETED orders cannot be cancelled
    - Maximum of 6 additional tests to fill critical gaps
  - [x] 4.4 Run all Order domain tests
    - Run ONLY tests related to Order domain model
    - Expected total: approximately 21-26 tests maximum
    - Do NOT run the entire application test suite
    - Verify all Order-related tests pass
  - [x] 4.5 Verify package structure follows DDD conventions
    - Domain layer: `io.arrogantprogrammer.order.domain`
      - Order.java (aggregate root)
      - OrderLineItem.java (child entity)
      - OrderStatus.java (enum)
      - ItemType.java (enum)
    - Application layer: `io.arrogantprogrammer.order.application`
      - OrderService.java
      - CreateOrderLineItemCommand.java (if created)
    - Confirm consistent with menu bounded context structure

**Acceptance Criteria:**
- All Order domain tests pass (approximately 21-26 tests total)
- Critical business workflows are covered
- No more than 6 additional integration tests added
- Package structure follows DDD layered architecture
- Order domain is self-contained and properly integrated with Menu domain

---

## Execution Order

Recommended implementation sequence:

1. **Task Group 1: Order Enums** - No dependencies, foundational types
2. **Task Group 2: Domain Entities** - Depends on enums, core domain logic
3. **Task Group 3: OrderService** - Depends on entities, orchestrates business operations
4. **Task Group 4: Test Review** - Final verification and integration testing

## Technical Notes

### Key Patterns to Follow
- Use PanacheEntityBase for Order (UUID primary key)
- Use PanacheEntity for OrderLineItem (auto-generated Long ID)
- Follow MenuService patterns for OrderService structure
- Use BigDecimal with precision 10, scale 2 for all monetary values
- Reuse existing Size enum from `io.arrogantprogrammer.menu.domain.Size`

### Files to Create
```
coffeeshop26/src/main/java/io/arrogantprogrammer/order/
  domain/
    Order.java
    OrderLineItem.java
    OrderStatus.java
    ItemType.java
  application/
    OrderService.java
    CreateOrderLineItemCommand.java (optional)

coffeeshop26/src/test/java/io/arrogantprogrammer/order/
  domain/
    OrderStatusTest.java
    ItemTypeTest.java
    OrderTest.java
    OrderLineItemTest.java
  application/
    OrderServiceTest.java
```

### Existing Code References
- Entity pattern: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/menu/domain/Drink.java`
- Service pattern: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/menu/application/MenuService.java`
- Size enum: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/menu/domain/Size.java`
