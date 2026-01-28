# Specification: Menu Display Frontend

## Goal
Build a Single Page Application that fetches and displays the coffeeshop menu (drinks and pastries) from the backend API in a responsive grid layout using Alpine.js and Tailwind CSS.

## User Stories
- As a customer, I want to view the complete menu with drinks and pastries so that I can see what items are available
- As a customer with dietary restrictions, I want to easily identify vegan and gluten-free pastries so that I can make informed choices

## Specific Requirements

**Static Resources Directory Structure**
- Create `src/main/resources/META-INF/resources/` directory for Quarkus static file serving
- Main entry file: `index.html` at the root of META-INF/resources
- No build step required; Alpine.js and Tailwind CSS loaded via CDN
- All frontend assets served from same origin as backend API (no CORS needed)

**HTML Page Structure**
- Single `index.html` file with Alpine.js component wrapping the entire menu
- Include Alpine.js via CDN: `<script defer src="https://cdn.jsdelivr.net/npm/alpinejs@3.x.x/dist/cdn.min.js">`
- Include Tailwind CSS via CDN: `<script src="https://cdn.tailwindcss.com">`
- Page header with coffeeshop branding/title
- Two distinct sections: "Our Drinks" and "Sweet Treats" with section headers
- Footer with basic copyright or coffeeshop info (optional)

**Alpine.js Data Component**
- Initialize Alpine component with `x-data` containing: drinks array, pastries array, loading boolean, error string
- Fetch data from `GET /api/menu` on component init using `fetch()` API
- Use `x-init` to trigger data fetch when component mounts
- Handle loading state with `loading: true` initially, set to `false` after fetch completes
- Store error message in `error` property if fetch fails

**API Integration**
- Endpoint: `GET /api/menu` returns JSON with `drinks` and `pastries` arrays
- DrinkDTO fields: `id` (Long), `name` (String), `description` (String), `prices` (Map with keys "SMALL", "MEDIUM", "LARGE" and BigDecimal values)
- PastryDTO fields: `id` (Long), `name` (String), `description` (String), `price` (BigDecimal), `isVegan` (boolean), `isGlutenFree` (boolean)
- Use `async/await` or `.then()` pattern for fetch calls
- Parse response with `response.json()`

**Drink Card Component**
- Display drink name as card title (bold, larger text)
- Display description below name (smaller, muted text)
- Show all three size prices in format: "S: $X.XX | M: $X.XX | L: $X.XX"
- Format prices to 2 decimal places using JavaScript `toFixed(2)`
- Card styling: white background, rounded corners, subtle shadow, padding

**Pastry Card Component**
- Display pastry name as card title (bold, larger text)
- Display description below name (smaller, muted text)
- Show single price formatted as "$X.XX"
- Display prominent dietary badges when applicable (see badge requirements below)
- Card styling: consistent with drink cards for visual harmony

**Dietary Badges**
- Vegan badge: green background with white text, label "Vegan" or leaf icon
- Gluten-Free badge: amber/yellow background with dark text, label "GF" or "Gluten-Free"
- Badges positioned prominently (top-right corner of card or below description)
- Use conditional rendering: `x-show="pastry.isVegan"` and `x-show="pastry.isGlutenFree"`
- Badges should be easily visible for customers with dietary restrictions

**Responsive Grid Layout**
- Mobile (< 640px): Single column layout (`grid-cols-1`)
- Tablet (640px - 1023px): Two column layout (`sm:grid-cols-2`)
- Desktop (1024px+): Three column layout (`lg:grid-cols-3`)
- Use Tailwind CSS grid: `grid gap-6 grid-cols-1 sm:grid-cols-2 lg:grid-cols-3`
- Consistent gap spacing between cards
- Max-width container centered on page with padding

**Loading State**
- Show loading spinner centered on page while `loading === true`
- Use simple CSS spinner or SVG animation (Tailwind animate-spin)
- Display "Loading menu..." text below spinner
- Hide menu content during loading with `x-show="!loading"`

**Error State**
- Display user-friendly error message if API fetch fails
- Error message centered on page with prominent styling (red/error colors)
- Include "Retry" button that re-triggers the fetch function
- Use `x-show="error"` to conditionally display error state
- Clear error state before retry attempt

## Visual Design
No visual assets provided. Implementation follows standard coffeeshop menu card patterns with clean, modern styling.

## Existing Code to Leverage

**MenuResource.java (`/api/menu` endpoint)**
- GET endpoint returns complete menu as MenuDTO
- Response structure: `{ "drinks": [...], "pastries": [...] }`
- No authentication required for this public endpoint
- Drinks and pastries endpoints also available separately if needed

**DrinkDTO.java (drink data structure)**
- Java record with id, name, description, prices fields
- Prices map uses String keys ("SMALL", "MEDIUM", "LARGE") for JSON compatibility
- Values are BigDecimal, serialized as numbers in JSON
- Frontend should handle all three size options

**PastryDTO.java (pastry data structure)**
- Java record with id, name, description, price, isVegan, isGlutenFree fields
- Boolean flags for dietary information serialize as JSON booleans
- Single price field (not size-based like drinks)

**Quarkus Static Resources**
- Files in `src/main/resources/META-INF/resources/` automatically served at root path
- Example: `META-INF/resources/index.html` served at `http://localhost:8080/`
- No additional configuration needed for static file serving

## Out of Scope
- Add to cart or order button functionality (deferred to future roadmap item)
- Shopping cart display or management
- Checkout flow or payment processing
- User authentication or login
- Admin menu management UI
- Search functionality for menu items
- Filtering by dietary preference or category
- Sorting options (by price, name, etc.)
- Pagination (menu assumed small enough to display all items)
- Image support for menu items (no images in current data model)
