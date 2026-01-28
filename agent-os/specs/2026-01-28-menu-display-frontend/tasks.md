# Task Breakdown: Menu Display Frontend

## Overview
Total Tasks: 25

This is a frontend-only implementation using CDN-loaded libraries (Alpine.js and Tailwind CSS). No build step is required. All tasks focus on creating a single `index.html` file with inline JavaScript and Tailwind CSS styling.

## Task List

### Project Setup

#### Task Group 1: Directory Structure and Base HTML
**Dependencies:** None

- [ ] 1.0 Complete project setup
  - [ ] 1.1 Create static resources directory structure
    - Create `src/main/resources/META-INF/resources/` directory if it does not exist
    - This is the standard Quarkus location for serving static files
  - [ ] 1.2 Create base `index.html` file with HTML5 boilerplate
    - Add `<!DOCTYPE html>` declaration
    - Set proper `<html lang="en">` attribute
    - Include `<meta charset="UTF-8">` and viewport meta tag for responsive design
    - Add page title: "Coffee Shop Menu" or similar
  - [ ] 1.3 Add CDN script tags for Alpine.js and Tailwind CSS
    - Include Tailwind CSS: `<script src="https://cdn.tailwindcss.com"></script>`
    - Include Alpine.js with defer: `<script defer src="https://cdn.jsdelivr.net/npm/alpinejs@3.x.x/dist/cdn.min.js"></script>`
    - Ensure correct load order (Tailwind before Alpine)
  - [ ] 1.4 Verify static file serving works
    - Start Quarkus dev server (`./mvnw quarkus:dev`)
    - Access `http://localhost:8080/` and confirm index.html loads
    - Verify no 404 errors in browser console

**Acceptance Criteria:**
- Directory structure exists at `src/main/resources/META-INF/resources/`
- `index.html` loads successfully at `http://localhost:8080/`
- No console errors for CDN script loading
- Page displays basic HTML content

---

### Page Structure

#### Task Group 2: HTML Layout and Sections
**Dependencies:** Task Group 1

- [ ] 2.0 Complete page structure
  - [ ] 2.1 Create page header with coffeeshop branding
    - Add header element with coffeeshop name/title
    - Style with Tailwind: centered text, large font, appropriate padding
    - Consider adding a subtle tagline or decorative element
  - [ ] 2.2 Create main content container with max-width and centering
    - Use Tailwind container class or custom max-width (e.g., `max-w-6xl mx-auto`)
    - Add horizontal padding for mobile spacing (`px-4` or `px-6`)
    - Add vertical padding for section separation
  - [ ] 2.3 Create "Our Drinks" section with header
    - Add section element with semantic HTML
    - Add `<h2>` section header: "Our Drinks"
    - Style header with Tailwind (font size, weight, margin-bottom)
    - Add placeholder for drink cards grid
  - [ ] 2.4 Create "Sweet Treats" section with header
    - Add section element with semantic HTML
    - Add `<h2>` section header: "Sweet Treats"
    - Style header consistently with drinks section
    - Add placeholder for pastry cards grid
  - [ ] 2.5 Create optional footer with copyright info
    - Add footer element at bottom of page
    - Include basic copyright text or coffeeshop info
    - Style with Tailwind: muted text, centered, appropriate padding

**Acceptance Criteria:**
- Page has clear visual hierarchy with header, two sections, and footer
- Section headers are visible and properly styled
- Container is centered with appropriate max-width
- Layout looks reasonable on desktop viewport

---

### Alpine.js Data Layer

#### Task Group 3: Alpine.js Component and API Integration
**Dependencies:** Task Group 2

- [ ] 3.0 Complete Alpine.js data layer
  - [ ] 3.1 Add Alpine.js `x-data` component to main container
    - Wrap main content area with `x-data` attribute
    - Initialize data object with: `drinks: []`, `pastries: []`, `loading: true`, `error: null`
    - Structure component as inline JavaScript object or function returning object
  - [ ] 3.2 Implement fetch function for API data
    - Create `fetchMenu()` async function within Alpine component
    - Use `fetch('/api/menu')` to call the backend endpoint
    - Parse response with `response.json()`
    - Extract `drinks` and `pastries` arrays from response
  - [ ] 3.3 Add `x-init` to trigger data fetch on component mount
    - Add `x-init="fetchMenu()"` to component element
    - Ensure fetch is called immediately when page loads
  - [ ] 3.4 Implement loading state management
    - Set `loading = true` at start of fetch
    - Set `loading = false` after fetch completes (success or failure)
    - Use `try/finally` pattern to ensure loading is always cleared
  - [ ] 3.5 Implement error state management
    - Wrap fetch in `try/catch` block
    - Set `error` property with user-friendly message on catch
    - Clear `error` before retry attempts
  - [ ] 3.6 Verify API integration works
    - Check browser Network tab for successful `/api/menu` request
    - Use browser console to verify `drinks` and `pastries` arrays are populated
    - Confirm loading state transitions correctly

**Acceptance Criteria:**
- Alpine component initializes without JavaScript errors
- API call to `/api/menu` succeeds (200 response)
- `drinks` and `pastries` arrays contain data from API
- Loading state transitions from `true` to `false` after fetch

---

### UI Components

#### Task Group 4: Loading and Error States
**Dependencies:** Task Group 3

- [ ] 4.0 Complete loading and error state UI
  - [ ] 4.1 Implement loading spinner component
    - Create centered spinner using Tailwind `animate-spin` on SVG or border element
    - Display "Loading menu..." text below spinner
    - Use `x-show="loading"` for conditional display
    - Center vertically and horizontally in viewport or content area
  - [ ] 4.2 Implement error message display
    - Create error message container with red/error styling
    - Display user-friendly message: "Unable to load menu. Please try again."
    - Use `x-show="error"` for conditional display
    - Style prominently so users notice the error
  - [ ] 4.3 Implement retry button functionality
    - Add "Retry" button below error message
    - Bind click handler with `@click="fetchMenu()"` to retry fetch
    - Style button with Tailwind (padding, background, hover state)
    - Ensure error is cleared and loading starts on retry
  - [ ] 4.4 Hide main content during loading/error
    - Wrap drinks and pastries sections with `x-show="!loading && !error"`
    - Ensure smooth transitions between states if desired

**Acceptance Criteria:**
- Loading spinner displays while fetching data
- Error message displays when API call fails (test by stopping backend)
- Retry button successfully re-triggers fetch
- Menu content is hidden during loading and error states

---

#### Task Group 5: Drink Cards
**Dependencies:** Task Group 4

- [ ] 5.0 Complete drink card implementation
  - [ ] 5.1 Create drink card grid container
    - Add grid container in "Our Drinks" section
    - Apply responsive grid classes: `grid gap-6 grid-cols-1 sm:grid-cols-2 lg:grid-cols-3`
  - [ ] 5.2 Implement drink card iteration with `x-for`
    - Use `<template x-for="drink in drinks" :key="drink.id">` to iterate
    - Ensure each card is wrapped in proper container element
  - [ ] 5.3 Display drink name as card title
    - Bind drink name with `x-text="drink.name"`
    - Style as bold, larger text (e.g., `text-lg font-semibold`)
  - [ ] 5.4 Display drink description
    - Bind description with `x-text="drink.description"`
    - Style as smaller, muted text (e.g., `text-sm text-gray-600`)
  - [ ] 5.5 Display all three size prices
    - Format as "S: $X.XX | M: $X.XX | L: $X.XX"
    - Use JavaScript to format prices with `toFixed(2)`
    - Access prices via `drink.prices.SMALL`, `drink.prices.MEDIUM`, `drink.prices.LARGE`
    - Style price line with appropriate spacing and font size
  - [ ] 5.6 Apply card styling
    - White background: `bg-white`
    - Rounded corners: `rounded-lg`
    - Subtle shadow: `shadow` or `shadow-md`
    - Padding: `p-4` or `p-6`
    - Consider hover effect for interactivity

**Acceptance Criteria:**
- Drink cards display in responsive grid (3/2/1 columns)
- Each drink shows name, description, and all three prices
- Prices are formatted correctly with dollar sign and 2 decimal places
- Cards have consistent, clean styling

---

#### Task Group 6: Pastry Cards with Dietary Badges
**Dependencies:** Task Group 5

- [ ] 6.0 Complete pastry card implementation
  - [ ] 6.1 Create pastry card grid container
    - Add grid container in "Sweet Treats" section
    - Apply same responsive grid classes as drinks: `grid gap-6 grid-cols-1 sm:grid-cols-2 lg:grid-cols-3`
  - [ ] 6.2 Implement pastry card iteration with `x-for`
    - Use `<template x-for="pastry in pastries" :key="pastry.id">` to iterate
    - Ensure each card is wrapped in proper container element
  - [ ] 6.3 Display pastry name and description
    - Bind pastry name with `x-text="pastry.name"`
    - Bind description with `x-text="pastry.description"`
    - Use same styling as drink cards for consistency
  - [ ] 6.4 Display pastry price
    - Format as "$X.XX" using `toFixed(2)`
    - Access price via `pastry.price`
    - Style prominently within card
  - [ ] 6.5 Implement Vegan badge
    - Create green badge with white text: `bg-green-500 text-white`
    - Display text "Vegan" or use leaf icon
    - Use `x-show="pastry.isVegan"` for conditional rendering
    - Add rounded corners and padding: `rounded-full px-2 py-1 text-xs`
  - [ ] 6.6 Implement Gluten-Free badge
    - Create amber badge with dark text: `bg-amber-400 text-amber-900`
    - Display text "GF" or "Gluten-Free"
    - Use `x-show="pastry.isGlutenFree"` for conditional rendering
    - Style consistently with Vegan badge
  - [ ] 6.7 Position dietary badges prominently
    - Place badges in top-right corner of card or below description
    - Use flexbox or absolute positioning for badge container
    - Add gap between multiple badges: `gap-2`
  - [ ] 6.8 Apply card styling consistent with drinks
    - Match drink card styling: white background, rounded corners, shadow, padding

**Acceptance Criteria:**
- Pastry cards display in responsive grid matching drinks section
- Each pastry shows name, description, and price
- Vegan badge appears only on vegan items (green, prominent)
- Gluten-Free badge appears only on gluten-free items (amber, prominent)
- Badges are easily visible for customers with dietary restrictions
- Card styling is consistent with drink cards

---

### Responsive Design and Polish

#### Task Group 7: Responsive Layout and Final Styling
**Dependencies:** Task Group 6

- [ ] 7.0 Complete responsive design and polish
  - [ ] 7.1 Verify mobile layout (< 640px)
    - Cards display in single column
    - Header and text sizes appropriate for mobile
    - Adequate padding and spacing
    - No horizontal scroll
  - [ ] 7.2 Verify tablet layout (640px - 1023px)
    - Cards display in two columns
    - Spacing between cards is consistent
    - Section headers properly sized
  - [ ] 7.3 Verify desktop layout (1024px+)
    - Cards display in three columns
    - Content container is centered with max-width
    - Layout looks balanced and professional
  - [ ] 7.4 Add finishing touches to typography
    - Ensure consistent font sizing across sections
    - Verify color contrast meets accessibility standards
    - Add any needed spacing adjustments
  - [ ] 7.5 Add subtle hover effects to cards
    - Consider `hover:shadow-lg` or `hover:scale-105` transitions
    - Add `transition` classes for smooth animations
    - Ensure hover states are not distracting

**Acceptance Criteria:**
- Layout responds correctly at all three breakpoints
- No horizontal scrolling on any viewport size
- Visual design is clean, modern, and consistent
- Cards have subtle interactive feedback on hover

---

### Manual Testing

#### Task Group 8: End-to-End Testing and Verification
**Dependencies:** Task Group 7

- [ ] 8.0 Complete manual testing
  - [ ] 8.1 Test happy path data loading
    - Start Quarkus backend with `./mvnw quarkus:dev`
    - Load page and verify loading spinner appears briefly
    - Verify drinks section populates with all drink items
    - Verify pastries section populates with all pastry items
    - Confirm prices display correctly formatted
  - [ ] 8.2 Test dietary badges display correctly
    - Identify pastries that should show Vegan badge
    - Identify pastries that should show Gluten-Free badge
    - Verify badges appear on correct items only
    - Verify badges are visually prominent
  - [ ] 8.3 Test error state and retry
    - Stop backend server
    - Reload page and verify error message appears
    - Click retry button
    - Start backend server
    - Click retry button again and verify menu loads
  - [ ] 8.4 Test responsive behavior
    - Use browser dev tools to test mobile viewport (375px width)
    - Test tablet viewport (768px width)
    - Test desktop viewport (1200px width)
    - Verify grid columns adjust correctly at each breakpoint
  - [ ] 8.5 Cross-browser verification (if required)
    - Test in Chrome
    - Test in Firefox
    - Test in Safari (if on macOS)
    - Note any browser-specific issues

**Acceptance Criteria:**
- Menu loads and displays correctly from backend API
- All drink and pastry data is accurately displayed
- Error handling works as expected
- Responsive layout works across viewport sizes
- No JavaScript errors in browser console

---

## Execution Order

Recommended implementation sequence:

1. **Task Group 1: Directory Structure and Base HTML** - Set up project foundation
2. **Task Group 2: HTML Layout and Sections** - Create page structure
3. **Task Group 3: Alpine.js Component and API Integration** - Implement data layer
4. **Task Group 4: Loading and Error States** - Add state handling UI
5. **Task Group 5: Drink Cards** - Build drink display components
6. **Task Group 6: Pastry Cards with Dietary Badges** - Build pastry display with badges
7. **Task Group 7: Responsive Layout and Final Styling** - Polish responsive design
8. **Task Group 8: End-to-End Testing and Verification** - Verify complete implementation

## Technical Notes

- **No build step required**: All dependencies loaded via CDN
- **Single file implementation**: Everything in `index.html` (HTML, CSS via Tailwind classes, JS via Alpine.js)
- **API endpoint**: `GET /api/menu` returns `{ drinks: [...], pastries: [...] }`
- **Static file location**: `src/main/resources/META-INF/resources/index.html`
- **Local development URL**: `http://localhost:8080/`

## Out of Scope Reminders

Per the spec, the following are explicitly excluded from this implementation:
- Order/add-to-cart functionality
- Shopping cart
- Checkout flow
- User authentication
- Search or filtering
- Sorting options
- Pagination
- Image support for menu items
