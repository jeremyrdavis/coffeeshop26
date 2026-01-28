# Spec Requirements: Order Modal UI

## Initial Description
Create modal component for order placement with item selection, quantity controls, customer name input, and order submission.

Context provided:
- This is roadmap item 5 for the coffeeshop26 demo application
- The existing frontend is at `coffeeshop26/src/main/resources/META-INF/resources/index.html` using Alpine.js and Tailwind CSS via CDN
- The Order Placement API is already implemented at `/api/orders` (POST to create, GET to retrieve)
- The menu displays drinks (with S/M/L sizes and prices) and pastries (with single price and dietary badges)
- Previous features implemented: Menu Data Model/API, Menu Display Frontend, Order Domain Model, Order Placement API

## Requirements Discussion

### First Round Questions

**Q1:** I assume the modal will be triggered by clicking/tapping on a menu item card (either a drink or pastry). Is that correct, or should there be a separate "Add to Order" button on each card, or perhaps a floating cart button?
**Answer:** "Order Now" button displayed prominently on the landing page (not clicking on menu items)

**Q2:** For drinks that require size selection (Small/Medium/Large), I'm thinking the modal should show size options with their respective prices and default to Medium. Should we also allow quantity adjustment (e.g., +/- buttons with a default of 1), or do users just add the same item multiple times?
**Answer:** List all items and sizes on the modal. Default to Medium for drinks. Include +/- buttons for quantity increment.

**Q3:** I assume we're building a single-item-at-a-time flow where the user selects an item, configures it, adds to order, and the modal closes - with a separate "View Order / Checkout" action to enter customer name and submit. Alternatively, should the modal support a full cart experience with multiple items visible and editable before submission?
**Answer:** Full cart experience in the modal window with multiple items present (not single-item-at-a-time)

**Q4:** For the customer name input, I'm assuming a simple required text field that appears during checkout (before final submission). Should there be any validation beyond "not empty" - for example, minimum length, no special characters, or character limit?
**Answer:** Reasonable validation - not empty, no special characters is sufficient

**Q5:** After successful order submission, the API returns an OrderDTO with the full order details. I assume we'll show a brief success state in the modal (or a toast notification) and then the next roadmap item (#6 Receipt Generation) will handle the detailed receipt display. Is that correct, or should this modal also display the full order summary?
**Answer:** "Place Order" button, then display the receipt once clicked

**Q6:** For error handling during submission, I assume we'll display an error message in the modal with a retry option if the API call fails. Should we also handle the case where menu items have become unavailable (validation error from backend)?
**Answer:** Basic error handling is sufficient (no inventory tracking)

**Q7:** Is there anything that should explicitly NOT be part of this feature? For example: item customizations (extra shot, oat milk), saved order history, user authentication, or payment processing?
**Answer:** Item customizations (extra shot, oat milk), saved order history, user authentication, payment processing - none of these should be part of this feature

### Existing Code to Reference

**Similar Features Identified:**
- Feature: Menu Display Frontend - Path: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/resources/META-INF/resources/index.html`
  - Alpine.js state management pattern with `x-data` and `x-init`
  - Fetch API pattern for calling backend endpoints
  - Loading and error state handling
  - Tailwind CSS styling with amber color scheme
  - Responsive grid layout patterns
  - Card component styling

**API DTOs to Reference:**
- `CreateOrderRequest`: customerName (String), lineItems (List<CreateOrderLineItemRequest>)
- `CreateOrderLineItemRequest`: itemType (String: "DRINK" or "PASTRY"), itemId (Long), quantity (int), size (String: "SMALL", "MEDIUM", "LARGE" or null)
- `OrderDTO`: id (UUID), customerName, orderStatus, total (BigDecimal), createdAt, lineItems
- `OrderLineItemDTO`: id, itemType, itemId, itemName, quantity, size, unitPrice

### Follow-up Questions
No follow-up questions were necessary.

## Visual Assets

### Files Provided:
No visual assets provided.

### Visual Insights:
N/A - No visual assets to analyze.

## Requirements Summary

### Functional Requirements
- "Order Now" button prominently displayed on the landing page to trigger the modal
- Modal displays full menu (both drinks and pastries) with all available options
- Drinks display with size selection (Small/Medium/Large) defaulting to Medium
- Each item has +/- quantity controls (increment/decrement buttons)
- Full cart experience: users can add multiple items before checkout
- Customer name input field with validation (required, no special characters)
- "Place Order" button to submit the order via POST to `/api/orders`
- Receipt display within the modal after successful order submission
- Running total calculation displayed as items are added/modified
- Ability to remove items from the cart
- Modal close/cancel functionality

### Reusability Opportunities
- Alpine.js state management pattern from existing `index.html`
- Fetch API wrapper pattern for API calls with loading/error states
- Tailwind CSS component styling (cards, buttons, form inputs)
- Amber color scheme and typography from existing design
- Loading spinner component
- Error display pattern with retry button

### Scope Boundaries
**In Scope:**
- Order modal UI component
- Item listing with size selection for drinks
- Quantity controls (+/- buttons)
- Full cart management (add, update quantity, remove items)
- Customer name input with basic validation
- Order submission to existing API
- Receipt display after successful submission
- Basic error handling for API failures
- Responsive design following existing patterns

**Out of Scope:**
- Item customizations (extra shot, oat milk, etc.)
- Saved order history
- User authentication
- Payment processing
- Inventory tracking / item availability
- Order status updates after submission

### Technical Considerations
- Must integrate with existing `index.html` Alpine.js application
- Use Tailwind CSS via CDN (already loaded)
- Use Alpine.js via CDN (already loaded)
- POST to `/api/orders` with `CreateOrderRequest` JSON structure
- Handle `OrderDTO` response for receipt display
- Menu data already available in Alpine.js state (`drinks` and `pastries` arrays)
- Follow existing error handling patterns (try/catch with user-friendly messages)
- Maintain responsive design across mobile, tablet, and desktop
