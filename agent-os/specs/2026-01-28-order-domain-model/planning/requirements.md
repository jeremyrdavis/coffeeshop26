# Spec Requirements: Order Domain Model

## Initial Description
**Feature: Order Domain Model**
- Create order aggregate with line items, customer name, and order status
- Implement repository and service layer following DDD patterns
- This is item 3 from the roadmap (items 1-2 are complete)
- The menu entities (Drink, Pastry) already exist from item 1

## Requirements Discussion

### First Round Questions

**Q1:** I assume the Order will be the aggregate root containing a list of OrderLineItem child entities (not separate aggregates). Is that correct, or should line items be modeled differently?
**Answer:** Correct - Order is aggregate root with OrderLineItem children

**Q2:** For OrderLineItem, I'm thinking each line item stores: the menu item type (drink or pastry), the item ID, quantity, selected size (for drinks only), and the captured price at order time. Should we also store the item name (denormalized for receipt display), or will we always look up the current menu item?
**Answer:** Store denormalized item name for receipts (along with item type, item ID, quantity, selected size for drinks, captured price)

**Q3:** For OrderStatus, I assume a simple flow: PENDING -> CONFIRMED -> READY -> COMPLETED (with possibly CANCELLED as a terminal state). Is that correct, or do you need different statuses for this demo app?
**Answer:** Confirmed - PENDING -> CONFIRMED -> READY -> COMPLETED (with CANCELLED as terminal state)

**Q4:** For customer information, I assume we only need the customer name (as mentioned in the roadmap). Should we also capture email or phone number for a more realistic demo, or keep it minimal with just name?
**Answer:** Just name - no email or phone

**Q5:** For price calculation, I assume the Order aggregate will calculate its total by summing line item prices (price * quantity), with each line item capturing the price at the time of order creation. Should the Order store a total field (computed and persisted), or calculate it on-demand each time?
**Answer:** Persist the calculated total field (computed once at creation)

**Q6:** For Order ID generation, should we use the same pattern as existing entities (auto-generated Long via PanacheEntity), or do you want a more user-friendly format like a UUID or order number (e.g., "ORD-2026-0001")?
**Answer:** Use UUID instead of auto-generated Long

**Q7:** What business rules should the Order enforce? I'm assuming: (a) at least one line item required, (b) quantity must be positive, (c) status transitions must follow the defined flow. Are there other validations needed, such as maximum items per order or minimum order value?
**Answer:** Confirmed - at least one line item, positive quantity, status transition flow. No additional rules needed.

**Q8:** Is there anything that should explicitly be out of scope for this domain model (e.g., payment processing, order history tracking, inventory management)?
**Answer:** Payment processing, order history tracking, inventory management are out of scope

### Existing Code to Reference

**Similar Features Identified:**
- Feature: Menu Domain - Path: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/menu/`
- Domain entities to reference: `Drink.java`, `Pastry.java`, `Size.java` (for entity patterns)
- Service layer to reference: `MenuService.java` (for application service patterns)
- Uses Panache active record pattern with `@ApplicationScoped` services

No additional similar features identified by user.

### Follow-up Questions

No follow-up questions were needed - all requirements were clearly specified.

## Visual Assets

### Files Provided:
No visual assets provided.

### Visual Insights:
N/A - No diagrams or mockups were provided for the domain model.

## Requirements Summary

### Functional Requirements
- **Order Aggregate Root**: Order entity serves as the aggregate root
- **OrderLineItem Children**: Line items are child entities owned by Order
- **OrderLineItem Fields**:
  - Menu item type (drink or pastry)
  - Menu item ID (reference to Drink or Pastry)
  - Item name (denormalized for receipt display)
  - Quantity
  - Selected size (for drinks only, using existing Size enum)
  - Captured price at order time (BigDecimal)
- **Order Fields**:
  - UUID as primary identifier
  - Customer name (String)
  - Order status (enum)
  - Total price (BigDecimal, persisted, computed at creation)
  - List of OrderLineItems
  - Timestamps (created at minimum)
- **OrderStatus Enum Values**: PENDING, CONFIRMED, READY, COMPLETED, CANCELLED
- **Status Flow**: PENDING -> CONFIRMED -> READY -> COMPLETED (CANCELLED is terminal from any state)

### Reusability Opportunities
- Follow existing Panache entity patterns from Drink/Pastry
- Reuse Size enum from menu domain for drink size selection
- Follow MenuService patterns for OrderService implementation
- Use BigDecimal with precision 10, scale 2 for prices (matching existing pattern)

### Scope Boundaries
**In Scope:**
- Order aggregate with line items
- OrderService with business logic
- OrderRepository (if needed beyond Panache)
- Business validations (at least one item, positive quantity, status transitions)
- Price calculation and total persistence

**Out of Scope:**
- Payment processing
- Order history tracking
- Inventory management
- API endpoints (covered in separate spec - item 4)
- UI components (covered in separate spec - item 5)

### Technical Considerations
- **ID Generation**: UUID for Order (not auto-generated Long)
- **Price Handling**: Capture prices at order time (not current menu prices)
- **Denormalization**: Store item names in line items for receipt display
- **Status Transitions**: Enforce valid state machine transitions in domain logic
- **Existing Integrations**: Must reference existing Drink and Pastry entities by ID
- **Package Structure**: Follow DDD layers - domain, application, infrastructure
- **Patterns**: Match existing MenuService patterns for consistency
