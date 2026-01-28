# Spec Requirements: Order Placement API

## Initial Description
Implement JAX-RS endpoints for creating orders and retrieving order details. Validate order contents against available menu items. This is an API-only spec (the Order domain model already exists, UI comes in item 5).

## Requirements Discussion

### First Round Questions

**Q1:** I assume the base path will be `/api/orders` to match the existing pattern (e.g., `/api/menu`). For the order ID path parameter, should we use the UUID directly (e.g., `/api/orders/{id}` where id is a UUID string like `550e8400-e29b-41d4-a716-446655440000`), or would you prefer a different identifier format?
**Answer:** `/api/orders` with UUID directly in path (e.g., `/api/orders/550e8400-e29b-41d4-a716-446655440000`)

**Q2:** I'm planning to include these endpoints in this spec: POST /api/orders (Create a new order), GET /api/orders/{id} (Get order by ID). Should we also include GET /api/orders to list all orders, or defer that to a later admin/dashboard spec?
**Answer:** Include all three endpoints:
- `POST /api/orders` - Create a new order
- `GET /api/orders/{id}` - Get order by ID
- `GET /api/orders` - List all orders

**Q3:** I assume we should NOT include status update endpoints (like PUT /api/orders/{id}/status) in this spec, since status transitions are typically barista/admin operations. Is that correct?
**Answer:** Correct - ignore/exclude status updates for now (defer to later spec)

**Q4:** For the create order request body, I'm thinking of a structure that mirrors the existing CreateOrderLineItemCommand record. Is this the structure you had in mind?
**Answer:** Confirmed structure:
```json
{
  "customerName": "Alice",
  "lineItems": [
    { "itemType": "DRINK", "itemId": 1, "quantity": 2, "size": "MEDIUM" },
    { "itemType": "PASTRY", "itemId": 3, "quantity": 1 }
  ]
}
```

**Q5:** For the order response, should the response include a Location header pointing to the new order URL on creation (following REST best practices)?
**Answer:** Yes, include Location header on POST response (REST best practice)

**Q6:** Should the API layer catch service exceptions and return structured JSON error responses, let Quarkus default exception mapping handle them, or create a centralized exception mapper?
**Answer:** Option (b) - Let Quarkus default exception mapping handle errors

**Q7:** Are there any specific error scenarios we should handle specially?
**Answer:** No special handling needed

**Q8:** Is there anything that should explicitly be OUT of scope for this API spec?
**Answer:** Out of scope: Authentication, rate limiting, pagination, order modification after creation

### Existing Code to Reference

**Similar Features Identified:**
- Feature: MenuResource - Path: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/menu/infrastructure/MenuResource.java`
- Feature: AdminMenuResource - Path: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/java/io/arrogantprogrammer/menu/infrastructure/AdminMenuResource.java`
- Components to potentially reuse: DTO record patterns (DrinkDTO, DrinkCreateDTO), DtoMapper pattern for entity-to-DTO conversion
- Backend logic to reference: CreateOrderLineItemCommand record for order line item input structure

### Follow-up Questions
No follow-up questions were needed. User's answers were clear and comprehensive.

## Visual Assets

### Files Provided:
No visual assets provided.

### Visual Insights:
N/A - This is an API-only spec with no UI components.

## Requirements Summary

### Functional Requirements
- Create new orders via POST endpoint with customer name and line items
- Retrieve individual order details by UUID via GET endpoint
- List all orders via GET endpoint
- Validate order line items against available menu items (drinks and pastries)
- Return Location header on successful order creation pointing to the new order resource
- Support line items for both DRINK (with size) and PASTRY item types

### Reusability Opportunities
- Follow JAX-RS patterns from MenuResource and AdminMenuResource
- Use Java record pattern for DTOs (similar to DrinkDTO, DrinkCreateDTO)
- Implement DtoMapper pattern for entity-to-DTO conversion
- Leverage existing OrderService methods: createOrder, getOrderById, getAllOrders
- Use existing CreateOrderLineItemCommand record structure for input validation

### Scope Boundaries
**In Scope:**
- POST /api/orders - Create a new order
- GET /api/orders/{id} - Get order by UUID
- GET /api/orders - List all orders
- Request/response DTOs for order operations
- Menu item validation (verify items exist)
- Location header on POST response
- Quarkus default error handling

**Out of Scope:**
- Status update endpoints (PUT /api/orders/{id}/status) - deferred to later spec
- Authentication/authorization
- Rate limiting
- Pagination for order lists
- Order modification after creation (PUT/PATCH)
- UI components (covered in item 5)

### Technical Considerations
- Base path: `/api/orders`
- Order ID format: UUID string in path parameter
- Request body uses itemType enum (DRINK, PASTRY), itemId (Long), quantity (Integer), and optional size (for drinks)
- Follow existing DDD architecture: Resource in infrastructure layer, delegates to OrderService in application layer
- Use Quarkus default exception mapping for error responses
- Existing domain entities available: Order (aggregate root), OrderLineItem, OrderStatus, ItemType
- Existing service methods available: OrderService.createOrder(), getOrderById(), getAllOrders()
