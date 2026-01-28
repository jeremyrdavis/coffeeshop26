# Specification: Order Domain Model

## Goal
Create the Order aggregate root with OrderLineItem child entities, enabling customers to place orders for drinks and pastries with proper status tracking, price calculation, and business validations following DDD patterns.

## User Stories
- As a customer, I want to create an order with multiple menu items so that I can purchase drinks and pastries together
- As a barista, I want to see the order status so that I can track order progression from pending to completed

## Specific Requirements

**Order Entity (Aggregate Root)**
- Use UUID as primary identifier instead of auto-generated Long
- Store customer name as required String field
- Include orderStatus field using OrderStatus enum with default PENDING
- Store calculated total as BigDecimal with precision 10, scale 2
- Include createdAt timestamp using LocalDateTime, set at creation
- Maintain a one-to-many relationship to OrderLineItem collection with cascade ALL and orphan removal
- Use PanacheEntityBase (not PanacheEntity) to support UUID primary key

**OrderLineItem Entity**
- Include auto-generated Long ID using PanacheEntity pattern
- Store itemType using ItemType enum (DRINK or PASTRY)
- Store itemId as Long referencing the Drink or Pastry entity ID
- Store itemName as String (denormalized for receipt display)
- Store quantity as positive integer with validation
- Store size using existing Size enum from menu domain (nullable, only applicable for drinks)
- Store unitPrice as BigDecimal with precision 10, scale 2 (captured at order time)
- Include ManyToOne relationship back to Order entity

**OrderStatus Enum**
- Define values: PENDING, CONFIRMED, READY, COMPLETED, CANCELLED
- PENDING is the initial state for new orders
- CANCELLED is a terminal state reachable from any other state
- Normal progression: PENDING -> CONFIRMED -> READY -> COMPLETED

**ItemType Enum**
- Define values: DRINK, PASTRY
- Used to indicate whether a line item references a Drink or Pastry entity

**Status Transition Logic**
- Implement isValidTransition method in Order entity to enforce state machine rules
- Allow PENDING -> CONFIRMED, CONFIRMED -> READY, READY -> COMPLETED
- Allow any state -> CANCELLED (except from COMPLETED)
- Throw IllegalStateException for invalid transitions with descriptive message

**Price Calculation**
- Calculate total by summing (unitPrice * quantity) for all line items
- Persist the calculated total at order creation time
- Provide calculateTotal method in Order for use during creation
- Line item prices are captured from current menu prices when order is created

**Business Validations**
- Order must have at least one line item (validate on creation)
- Line item quantity must be positive (greater than zero)
- Customer name must not be null or empty
- Size is required for DRINK items, must be null for PASTRY items

**OrderService Application Layer**
- Use @ApplicationScoped annotation matching MenuService pattern
- Implement createOrder method that validates line items, captures prices from menu, calculates total
- Implement updateOrderStatus method that validates transitions and updates status
- Implement getOrderById returning Optional<Order>
- Implement getAllOrders for listing
- Use @Transactional on mutating methods
- Inject MenuService to look up current prices during order creation

**Package Structure**
- Domain layer: `io.arrogantprogrammer.order.domain` containing Order, OrderLineItem, OrderStatus, ItemType
- Application layer: `io.arrogantprogrammer.order.application` containing OrderService
- Follow the same DDD layer structure as the menu bounded context

## Visual Design
No visual assets provided.

## Existing Code to Leverage

**Drink Entity (`menu/domain/Drink.java`)**
- Uses PanacheEntity for active record pattern with auto-generated Long ID
- BigDecimal price with precision 10, scale 2 annotation pattern
- Public field convention for entity properties
- JPA annotations for collections and mappings

**Pastry Entity (`menu/domain/Pastry.java`)**
- Simple entity structure with name, description, price fields
- BigDecimal price column annotation pattern to replicate
- Default constructor and all-args constructor pattern

**Size Enum (`menu/domain/Size.java`)**
- Reuse directly for OrderLineItem.size field when itemType is DRINK
- Values: SMALL, MEDIUM, LARGE

**MenuService (`menu/application/MenuService.java`)**
- @ApplicationScoped service pattern for OrderService
- @Transactional on mutating methods pattern
- Optional return type for findById methods pattern
- Query and mutation method organization with section comments

## Out of Scope
- Payment processing and payment status tracking
- Order history tracking and archival
- Inventory management and stock levels
- API endpoints for Order operations (covered in separate spec)
- UI components for order display (covered in separate spec)
- Email or phone number for customer information
- Order modification after creation
- Order number generation (e.g., "ORD-2026-0001" format)
- Discounts, promotions, or coupon codes
- Tax calculation
