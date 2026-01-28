# Specification: Order Modal UI

## Goal
Create a modal component for order placement that provides a full cart experience with menu item selection, quantity controls, customer name input, and receipt display after submission.

## User Stories
- As a customer, I want to click an "Order Now" button on the landing page so that I can start building my order
- As a customer, I want to add multiple drinks and pastries with quantities to my cart so that I can place a complete order in one transaction

## Specific Requirements

**Order Now Button**
- Prominently displayed button on the landing page (not on individual menu item cards)
- Positioned below the header section for visibility
- Uses amber color scheme consistent with existing design
- Opens the order modal when clicked

**Modal Container**
- Full-screen overlay with semi-transparent dark backdrop
- Centered modal panel with max-width for readability
- Close button (X) in top-right corner to dismiss modal
- Scroll behavior for content when items overflow
- Prevents body scroll when modal is open

**Menu Item Listing in Modal**
- Displays all drinks with size options (Small, Medium, Large) and respective prices
- Displays all pastries with single price and dietary badges (Vegan, GF)
- Grouped by category: "Drinks" section followed by "Pastries" section
- Uses existing menu data already loaded in Alpine.js state

**Size Selection for Drinks**
- Radio buttons or segmented control for S/M/L selection
- Defaults to Medium size when item is first added
- Price updates dynamically based on selected size
- Size options display abbreviated labels with prices

**Quantity Controls**
- Plus (+) and minus (-) buttons for each cart item
- Minimum quantity of 1 (minus button removes item when at 1)
- Quantity displayed between the buttons
- Visual feedback on button interaction

**Cart Management**
- Cart state stored in Alpine.js reactive data
- Add items from menu listing to cart
- Update quantity of existing cart items
- Remove items from cart (via minus at quantity 1 or explicit remove)
- Running total calculation updated on every cart change

**Customer Name Input**
- Text input field for customer name
- Validation: required, no special characters (letters, spaces, hyphens only)
- Visual error state for invalid input
- Appears in checkout section before Place Order button

**Place Order Submission**
- Button disabled until cart has items and valid customer name
- Submits POST to `/api/orders` with CreateOrderRequest JSON
- Shows loading state during submission
- Handles errors with user-friendly message and retry option

**Receipt Display**
- Shown within modal after successful order submission
- Displays order ID (UUID), customer name, order status
- Lists all line items with name, size (if drink), quantity, unit price
- Shows order total prominently
- "Close" or "New Order" button to reset and dismiss

## Visual Design
No visual assets provided - follow existing Tailwind CSS patterns from index.html with amber color scheme.

## Existing Code to Leverage

**Alpine.js State Pattern (index.html)**
- `x-data` object with drinks/pastries arrays, loading/error state
- `x-init` for initial data fetch
- `x-show` for conditional rendering
- `x-for` with `:key` for list iteration
- Use same pattern for cart state, modal visibility, and order submission

**Fetch API Pattern (index.html)**
- Async function with try/catch/finally
- Response status checking with `response.ok`
- JSON parsing with `response.json()`
- Loading and error state management
- Apply same pattern for POST to `/api/orders`

**Tailwind CSS Components (index.html)**
- Button styling: `bg-amber-800 hover:bg-amber-700 text-white font-semibold py-2 px-6 rounded-lg`
- Card styling: `bg-white rounded-lg shadow p-6`
- Error display: `bg-red-100 border border-red-400 text-red-700`
- Loading spinner SVG with `animate-spin`
- Typography and spacing patterns

**API Request/Response DTOs**
- CreateOrderRequest: `{ customerName: string, lineItems: CreateOrderLineItemRequest[] }`
- CreateOrderLineItemRequest: `{ itemType: "DRINK"|"PASTRY", itemId: number, quantity: number, size: "SMALL"|"MEDIUM"|"LARGE"|null }`
- OrderDTO response contains id, customerName, orderStatus, total, createdAt, lineItems array
- OrderLineItemDTO contains itemName, quantity, size, unitPrice for receipt display

## Out of Scope
- Item customizations (extra shot, oat milk, flavor syrups)
- Saved order history or order lookup
- User authentication or accounts
- Payment processing or payment methods
- Inventory tracking or item availability status
- Order status updates after submission (real-time tracking)
- Multiple delivery/pickup options
- Promotional codes or discounts
- Saving cart to local storage for persistence
- Animations beyond basic Tailwind transitions
