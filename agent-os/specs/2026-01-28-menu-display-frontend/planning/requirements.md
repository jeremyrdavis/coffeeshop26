# Spec Requirements: Menu Display Frontend

## Initial Description
Build SPA page that fetches and displays drinks and pastries from the backend API in a responsive grid layout. The backend API already exists at `/api/menu` with endpoints for fetching the complete menu, drinks only, or pastries only. Each drink has id, name, description, and prices (map of SMALL/MEDIUM/LARGE to price). Each pastry has id, name, description, price, isVegan, and isGlutenFree flags.

## Requirements Discussion

### First Round Questions

**Q1:** The tech stack mentions "Vanilla JavaScript or lightweight framework" for the SPA. I'm assuming we should use vanilla JavaScript with ES6+ modules to keep the demo simple and dependency-free, making it easier for developers learning the stack to follow. Is that correct, or would you prefer a lightweight framework like Alpine.js or Petite-Vue for declarative data binding?
**Answer:** A lightweight framework is fine, no strong preference (you can recommend one)

**Q2:** For CSS, I'm assuming we should use modern CSS with CSS Grid/Flexbox rather than Tailwind, keeping the demo self-contained without build tooling. The menu grid could use CSS custom properties (variables) for easy theming. Is that correct, or would you prefer Tailwind CSS for utility-first styling?
**Answer:** Use Tailwind CSS

**Q3:** For layout, I'm thinking of a responsive card grid that shows 3 columns on desktop (1200px+), 2 columns on tablet (768px-1199px), 1 column on mobile (<768px). Should drinks and pastries be displayed in separate sections with headers (e.g., "Our Drinks" / "Sweet Treats"), or combined into a single grid with visual differentiation?
**Answer:** Confirmed - responsive card grid with 3/2/1 columns, separate sections for drinks and pastries with headers

**Q4:** For drink pricing (SMALL/MEDIUM/LARGE), I'm planning to display all three sizes with prices inside each drink card, perhaps as a small table or inline list like "S: $3.50 | M: $4.25 | L: $5.00". Is that approach correct, or would you prefer showing only one price (e.g., "from $3.50") with sizes revealed on hover/click?
**Answer:** Option A - Display all three sizes with prices in each card (S: $3.50 | M: $4.25 | L: $5.00)

**Q5:** For pastry dietary flags (isVegan, isGlutenFree), I'm assuming we should display these as small badge icons or labels on the pastry cards (e.g., a leaf icon for vegan, "GF" badge for gluten-free). Should these badges be prominent to help customers with dietary restrictions easily spot them, or subtle as secondary information?
**Answer:** Prominent - easy to spot for customers with dietary restrictions

**Q6:** For serving the frontend, I'm assuming we should use Quarkus static resources (META-INF/resources directory) so the SPA is served directly by the Quarkus backend on the same port. This avoids CORS issues and simplifies deployment. Is that correct, or should the frontend be a separate service?
**Answer:** Quarkus static resources (META-INF/resources), same port as backend

**Q7:** For loading states and error handling, I'm planning to show a simple loading spinner while fetching data and a user-friendly error message if the API call fails (with a retry button). Is that sufficient, or do you need more sophisticated handling?
**Answer:** Simple loading spinner + error message with retry button is sufficient

**Q8:** Is there anything that should be explicitly excluded from this initial implementation? For example, should we avoid adding any order/cart functionality (since that's a future feature), or are there any design elements you want to defer?
**Answer:** Defer order functionality to later steps - this spec is ONLY for displaying the menu

### Existing Code to Reference

No similar existing features identified for reference. This is the first frontend implementation for the project. The backend API and DTOs are already implemented:
- `MenuResource.java` - REST endpoint at `/api/menu`
- `MenuDTO.java` - Contains lists of DrinkDTO and PastryDTO
- `DrinkDTO.java` - id, name, description, prices (Map of Size to price)
- `PastryDTO.java` - id, name, description, price, isVegan, isGlutenFree

### Follow-up Questions

**Follow-up 1:** Since you're open to a lightweight framework recommendation, I suggest Alpine.js for this menu display. It's tiny (~17KB), no build step required, declarative syntax similar to Vue (x-for, x-if, x-bind), perfect for "sprinkles of interactivity" like loading states, works seamlessly with Tailwind CSS (same creator), and easy to learn for developers familiar with HTML. Is Alpine.js acceptable, or would you prefer vanilla JS or another option?
**Answer:** Alpine.js is acceptable

## Visual Assets

### Files Provided:
No visual assets provided.

### Visual Insights:
N/A - No mockups or wireframes were provided. Implementation will follow standard coffeeshop menu card patterns with the specifications gathered through Q&A.

## Requirements Summary

### Functional Requirements
- Fetch menu data from GET /api/menu endpoint on page load
- Display drinks in a dedicated section with "Our Drinks" header
- Display pastries in a dedicated section with "Sweet Treats" header
- Show drink cards with name, description, and all three size prices (S/M/L format)
- Show pastry cards with name, description, single price, and dietary badges
- Display prominent vegan and gluten-free badges on applicable pastry cards
- Show loading spinner while fetching data
- Show error message with retry button if API call fails
- Responsive grid layout: 3 columns desktop, 2 columns tablet, 1 column mobile

### Technical Stack
- **JavaScript Framework:** Alpine.js (lightweight, declarative, no build step required)
- **CSS Framework:** Tailwind CSS (utility-first styling)
- **Serving Location:** Quarkus static resources at `src/main/resources/META-INF/resources/`
- **API Endpoint:** GET /api/menu (returns MenuDTO with drinks and pastries arrays)

### Reusability Opportunities
- This is the first frontend implementation; patterns established here will inform future frontend features
- Card component styling can be reused for future order modals
- Loading/error state patterns can be reused across the application

### Scope Boundaries

**In Scope:**
- Menu display page (index.html or menu.html)
- Fetching and rendering menu data from API
- Responsive card grid layout for drinks and pastries
- Size/price display for drinks
- Dietary badge display for pastries
- Loading spinner during data fetch
- Error handling with retry capability
- Basic styling with Tailwind CSS

**Out of Scope:**
- Order button functionality (deferred to future roadmap item)
- Shopping cart
- Checkout flow
- User authentication
- Admin menu management UI
- Search or filtering functionality
- Sorting options
- Pagination (assuming menu is small enough to display all items)

### Technical Considerations
- No build tooling required - Alpine.js and Tailwind CSS can be loaded via CDN
- Frontend served from same origin as backend (no CORS configuration needed)
- API returns JSON; Alpine.js will handle data binding and rendering
- Tailwind CSS provides responsive breakpoint utilities (sm:, md:, lg:)
- Static files go in `src/main/resources/META-INF/resources/` directory (standard Quarkus location)
