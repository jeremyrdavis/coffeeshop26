# Task Breakdown: Order Modal UI

## Overview
Total Tasks: 22

## Task List

### Frontend State Management

#### Task Group 1: Alpine.js State Extension
**Dependencies:** None

- [x] 1.0 Complete Alpine.js state management for order modal
  - [x] 1.1 Write 4 focused tests for cart state management
    - Test cart item addition (drink with size, pastry without size)
    - Test quantity increment/decrement logic
    - Test cart total calculation
    - Test cart item removal
  - [x] 1.2 Extend x-data object with modal and cart state
    - Add `modalOpen: false` for modal visibility
    - Add `cart: []` array for cart items
    - Add `customerName: ''` for name input
    - Add `orderSubmitting: false` for submission loading state
    - Add `orderError: null` for submission error handling
    - Add `orderResult: null` for receipt display
    - Follow existing pattern from lines 14-37 of index.html
  - [x] 1.3 Implement cart management functions
    - `addToCart(item, itemType, size)` - adds item or increments quantity
    - `updateQuantity(cartIndex, delta)` - increments/decrements quantity
    - `removeFromCart(cartIndex)` - removes item from cart
    - `getCartTotal()` - calculates running total
    - `clearCart()` - resets cart and order state for new order
  - [x] 1.4 Implement customer name validation function
    - `isValidCustomerName()` - returns boolean
    - Validate: required, letters/spaces/hyphens only
    - Use regex pattern: `/^[a-zA-Z\s-]+$/`
  - [x] 1.5 Ensure cart state tests pass
    - Run ONLY the 4 tests written in 1.1
    - Verify cart operations work correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- The 4 tests written in 1.1 pass
- Cart state updates reactively
- Cart total calculates correctly
- Customer name validation works

### Modal Structure

#### Task Group 2: Modal Container and Layout
**Dependencies:** Task Group 1

- [x] 2.0 Complete modal container implementation
  - [x] 2.1 Write 3 focused tests for modal behavior
    - Test modal opens when Order Now button clicked
    - Test modal closes when X button clicked or backdrop clicked
    - Test body scroll is prevented when modal is open
  - [x] 2.2 Add Order Now button to landing page
    - Position below header section (after line 46)
    - Use amber button styling: `bg-amber-800 hover:bg-amber-700 text-white font-semibold py-3 px-8 rounded-lg text-lg`
    - Add `@click="modalOpen = true"` to trigger modal
    - Center button with appropriate margins
  - [x] 2.3 Create modal overlay and container structure
    - Full-screen overlay: `fixed inset-0 z-50 bg-black bg-opacity-50`
    - Add `x-show="modalOpen"` for visibility control
    - Add `@click.self="modalOpen = false"` on backdrop for dismiss
    - Centered modal panel: `max-w-2xl mx-auto my-8 max-h-[90vh] overflow-y-auto`
    - Use card styling: `bg-white rounded-lg shadow-xl`
  - [x] 2.4 Add modal header with close button
    - Header with title "Place Your Order"
    - Close button (X) in top-right corner
    - Add `@click="modalOpen = false; clearCart()"` to close button
    - Sticky header for scroll behavior
  - [x] 2.5 Implement body scroll lock when modal open
    - Add `:class="{ 'overflow-hidden': modalOpen }"` to body element
    - Or use Alpine.js `x-effect` to toggle body class
  - [x] 2.6 Ensure modal container tests pass
    - Run ONLY the 3 tests written in 2.1
    - Verify modal opens/closes correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- The 3 tests written in 2.1 pass
- Order Now button visible and styled correctly
- Modal opens/closes properly
- Body scroll is locked when modal is open

### Menu Display in Modal

#### Task Group 3: Item Listing and Selection
**Dependencies:** Task Group 2

- [x] 3.0 Complete menu item listing in modal
  - [x] 3.1 Write 4 focused tests for menu display and selection
    - Test drinks section displays all drinks with size options
    - Test pastries section displays all pastries with dietary badges
    - Test size selection defaults to Medium for drinks
    - Test Add button adds item to cart with correct data
  - [x] 3.2 Create Drinks section in modal body
    - Section header: "Drinks" with border styling matching existing h2 pattern
    - Iterate over `drinks` array using `x-for`
    - Display drink name, description
    - Follow grid pattern from lines 81-98 of index.html
  - [x] 3.3 Implement size selection for drinks
    - Radio button group or segmented control for S/M/L
    - Use `x-model` bound to temporary selection state per drink
    - Display abbreviated labels with prices: "S $X.XX | M $X.XX | L $X.XX"
    - Default selection to "MEDIUM"
    - Price display updates based on selection
  - [x] 3.4 Create Pastries section in modal body
    - Section header: "Sweet Treats" with border styling
    - Iterate over `pastries` array using `x-for`
    - Display pastry name, description, price
    - Include Vegan/GF badges matching lines 110-121 of index.html
  - [x] 3.5 Add "Add to Cart" button for each item
    - Button on each item card
    - Use amber styling: `bg-amber-600 hover:bg-amber-700 text-white text-sm py-1 px-3 rounded`
    - For drinks: `@click="addToCart(drink, 'DRINK', selectedSize)"`
    - For pastries: `@click="addToCart(pastry, 'PASTRY', null)"`
  - [x] 3.6 Ensure menu display tests pass
    - Run ONLY the 4 tests written in 3.1
    - Verify menu items display correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- The 4 tests written in 3.1 pass
- Drinks display with size selection
- Pastries display with dietary badges
- Add to Cart buttons work correctly

### Cart and Checkout

#### Task Group 4: Cart Display and Quantity Controls
**Dependencies:** Task Group 3

- [x] 4.0 Complete cart display and controls
  - [x] 4.1 Write 4 focused tests for cart UI
    - Test cart items display with correct name, size, quantity, price
    - Test plus button increments quantity
    - Test minus button decrements quantity (removes at 1)
    - Test running total updates correctly
  - [x] 4.2 Create cart section in modal
    - Section header: "Your Order" with item count
    - Show empty state message when cart is empty
    - List cart items with `x-for` over `cart` array
  - [x] 4.3 Implement cart item display
    - Item name (with size for drinks, e.g., "Latte (Medium)")
    - Unit price display
    - Line total (quantity x unit price)
  - [x] 4.4 Add quantity controls for each cart item
    - Minus button: `@click="updateQuantity(index, -1)"`
    - Quantity display between buttons
    - Plus button: `@click="updateQuantity(index, 1)"`
    - Button styling: small circular buttons with +/- icons
    - Visual feedback with hover states
  - [x] 4.5 Display running total
    - Calculate and display cart total prominently
    - Use `x-text="'$' + getCartTotal().toFixed(2)"`
    - Bold styling: `text-xl font-bold text-amber-800`
  - [x] 4.6 Ensure cart UI tests pass
    - Run ONLY the 4 tests written in 4.1
    - Verify cart interactions work correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- The 4 tests written in 4.1 pass
- Cart items display correctly
- Quantity controls work properly
- Running total updates in real-time

### Order Submission

#### Task Group 5: Customer Input and Order Placement
**Dependencies:** Task Group 4

- [x] 5.0 Complete order submission flow
  - [x] 5.1 Write 4 focused tests for order submission
    - Test customer name validation (valid and invalid inputs)
    - Test Place Order button disabled state logic
    - Test successful order submission and receipt display
    - Test error handling with retry option
  - [x] 5.2 Add customer name input section
    - Label: "Your Name"
    - Text input with `x-model="customerName"`
    - Input styling: `border rounded-lg px-4 py-2 w-full`
    - Error state styling: `border-red-500` when invalid
    - Error message display when validation fails
  - [x] 5.3 Create Place Order button
    - Button text: "Place Order"
    - Use primary button styling from spec (line 89)
    - Add `:disabled` binding when cart empty or name invalid
    - Disabled styling: `opacity-50 cursor-not-allowed`
    - Add `@click="submitOrder()"` handler
  - [x] 5.4 Implement submitOrder() async function
    - Set `orderSubmitting = true` at start
    - Build CreateOrderRequest JSON from cart state
    - Map cart items to CreateOrderLineItemRequest format
    - POST to `/api/orders` with JSON body
    - Follow fetch pattern from lines 20-37 of index.html
    - Handle success: store OrderDTO in `orderResult`
    - Handle error: set `orderError` with user-friendly message
    - Set `orderSubmitting = false` in finally block
  - [x] 5.5 Add loading state during submission
    - Show spinner (reuse SVG from lines 54-57)
    - Display "Placing order..." text
    - Hide cart/form content during submission
  - [x] 5.6 Implement error display with retry
    - Show error message using red error styling (line 63)
    - Add "Try Again" button to retry submission
    - Clear error state on retry attempt
  - [x] 5.7 Ensure order submission tests pass
    - Run ONLY the 4 tests written in 5.1
    - Verify submission flow works correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- The 4 tests written in 5.1 pass
- Customer name validates correctly
- Order submits successfully to API
- Loading and error states display properly

### Receipt Display

#### Task Group 6: Order Confirmation Receipt
**Dependencies:** Task Group 5

- [x] 6.0 Complete receipt display
  - [x] 6.1 Write 3 focused tests for receipt display
    - Test receipt shows order ID, customer name, status
    - Test receipt lists all line items with details
    - Test Close/New Order buttons work correctly
  - [x] 6.2 Create receipt view in modal
    - Show when `orderResult` is not null
    - Hide cart/form content when receipt is displayed
    - Success header: "Order Confirmed!" with checkmark icon
  - [x] 6.3 Display order details
    - Order ID (UUID): `orderResult.id`
    - Customer name: `orderResult.customerName`
    - Order status: `orderResult.orderStatus`
    - Created timestamp formatted nicely
  - [x] 6.4 List order line items
    - Iterate over `orderResult.lineItems`
    - Display: item name, size (if drink), quantity, unit price
    - Format: "Latte (Medium) x 2 @ $4.50"
  - [x] 6.5 Display order total prominently
    - Large, bold total: `orderResult.total`
    - Styling: `text-2xl font-bold text-amber-800`
  - [x] 6.6 Add action buttons
    - "Close" button: closes modal and resets state
    - "New Order" button: clears cart/receipt, keeps modal open
    - Both buttons call `clearCart()` to reset state
  - [x] 6.7 Ensure receipt display tests pass
    - Run ONLY the 3 tests written in 6.1
    - Verify receipt displays correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- The 3 tests written in 6.1 pass
- Receipt displays all order details
- Line items show correctly
- Action buttons reset state properly

### Testing

#### Task Group 7: Test Review and Gap Analysis
**Dependencies:** Task Groups 1-6

- [x] 7.0 Review existing tests and fill critical gaps only
  - [x] 7.1 Review tests from Task Groups 1-6
    - Review the 4 tests written for cart state (Task 1.1)
    - Review the 3 tests written for modal behavior (Task 2.1)
    - Review the 4 tests written for menu display (Task 3.1)
    - Review the 4 tests written for cart UI (Task 4.1)
    - Review the 4 tests written for order submission (Task 5.1)
    - Review the 3 tests written for receipt display (Task 6.1)
    - Total existing tests: 22 tests
  - [x] 7.2 Analyze test coverage gaps for Order Modal UI feature only
    - Identify critical user workflows that lack test coverage
    - Focus ONLY on gaps related to this spec's feature requirements
    - Do NOT assess entire application test coverage
    - Prioritize end-to-end order flow testing
  - [x] 7.3 Write up to 8 additional strategic tests maximum
    - Add maximum of 8 new tests to fill identified critical gaps
    - Suggested focus areas:
      - Full order workflow: add items -> enter name -> submit -> verify receipt
      - Edge cases: empty cart submission attempt, special characters in name
      - Responsive behavior: modal displays correctly on mobile viewport
      - Integration: verify API request format matches CreateOrderRequest DTO
    - Do NOT write comprehensive coverage for all scenarios
    - Skip edge cases that are not business-critical
  - [x] 7.4 Run feature-specific tests only
    - Run ONLY tests related to Order Modal UI feature (tests from 1.1, 2.1, 3.1, 4.1, 5.1, 6.1, and 7.3)
    - Expected total: approximately 30 tests maximum
    - Do NOT run the entire application test suite
    - Verify critical workflows pass

**Acceptance Criteria:**
- All feature-specific tests pass (approximately 30 tests total)
- Critical user workflows for Order Modal UI are covered
- No more than 8 additional tests added when filling in testing gaps
- Testing focused exclusively on this spec's feature requirements

## Execution Order

Recommended implementation sequence:

1. **Alpine.js State Extension (Task Group 1)** - Foundation for all modal functionality
2. **Modal Container and Layout (Task Group 2)** - Structure before content
3. **Item Listing and Selection (Task Group 3)** - Menu display in modal
4. **Cart Display and Quantity Controls (Task Group 4)** - Cart management UI
5. **Customer Input and Order Placement (Task Group 5)** - Order submission flow
6. **Order Confirmation Receipt (Task Group 6)** - Receipt display after submission
7. **Test Review and Gap Analysis (Task Group 7)** - Final testing verification

## Technical Notes

- All changes are made to a single file: `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/src/main/resources/META-INF/resources/index.html`
- No build step required - Alpine.js and Tailwind CSS are loaded via CDN
- Menu data is already loaded in Alpine.js state (`drinks` and `pastries` arrays)
- Follow existing code patterns from index.html for consistency
- POST endpoint: `/api/orders` with CreateOrderRequest JSON structure
- Response: OrderDTO with id, customerName, orderStatus, total, lineItems
