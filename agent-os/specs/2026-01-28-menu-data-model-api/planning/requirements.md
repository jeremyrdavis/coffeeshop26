# Spec Requirements: Menu Data Model and API

## Initial Description
Create domain entities for drinks and pastries with JAX-RS endpoints to retrieve menu items. Includes sample data seeding. This will be implemented in the existing Quarkus project in coffeeshop26.

## Requirements Discussion

### First Round Questions

**Q1:** For drink attributes, I'm assuming we need: name, description, price, and size options (Small/Medium/Large with different prices). Should drinks also have a category field (e.g., "Hot Coffee", "Iced Coffee", "Tea", "Specialty")? Or should we keep it simpler for this demo?
**Answer:** name, description, price, size options (Small/Medium/Large with different prices). NO category field needed - keep it simple.

**Q2:** For pastry attributes, I'm assuming: name, description, price, and a boolean for dietary info (e.g., `isVegan`, `isGlutenFree`). Is that sufficient, or do you want additional fields like calories or allergen warnings?
**Answer:** name, description, price, isVegan, isGlutenFree booleans. NO nutritional info (calories, allergens).

**Q3:** I'm thinking drinks with size options could be modeled as a single Drink entity with an embedded collection of size/price pairs (e.g., `{SMALL: 3.50, MEDIUM: 4.00, LARGE: 4.50}`). Alternatively, we could have a flat structure where size is just metadata and there's one base price. Which approach fits better for the ordering system that comes later?
**Answer:** Option A - Single Drink entity with embedded collection of size/price pairs (e.g., `{SMALL: 3.50, MEDIUM: 4.00, LARGE: 4.50}`)

**Q4:** For the API, I assume we need: `GET /api/menu`, `GET /api/menu/drinks`, `GET /api/menu/pastries`. Should we also include endpoints to get a single item by ID (`GET /api/menu/drinks/{id}`), or is that unnecessary for this demo?
**Answer:** Include individual item endpoints with ID:
- `GET /api/menu` - complete menu
- `GET /api/menu/drinks` - all drinks
- `GET /api/menu/pastries` - all pastries
- `GET /api/menu/drinks/{id}` - single drink
- `GET /api/menu/pastries/{id}` - single pastry

**Q5:** For sample data seeding, I'm assuming 8-10 drinks (mix of coffees, teas, specialty drinks) and 5-6 pastries (croissants, muffins, cookies, etc.) loaded at startup. Does that quantity feel right, or do you want more/fewer items?
**Answer:** 8-10 drinks, 5-6 pastries - confirmed

**Q6:** Should the menu items have an "available" or "active" boolean field to support temporarily hiding items, or should all seeded items always appear on the menu?
**Answer:** NOT needed - all items always appear

**Q7:** Is there anything you explicitly want to exclude from this spec? For example: admin CRUD operations for menu items, image URLs for items, inventory tracking, or seasonal/limited-time item support?
**Answer:**
- INCLUDE: Admin CRUD operations for menu items
- EXCLUDE: Image URLs, inventory tracking, seasonal/limited-time items

### Existing Code to Reference

No similar existing features identified for reference. The project contains basic Quarkus scaffolding:
- `MyEntity.java` - example Panache entity
- `GreetingResource.java` - example JAX-RS resource

These can serve as starting point templates for the DDD architecture to be implemented.

### Follow-up Questions

**Follow-up 1:** I noticed the gallery images include a sandwich alongside the expected drinks and pastries. Should sandwiches or other food items be included in the menu model, or should we strictly limit this spec to drinks and pastries as originally discussed?
**Answer:** Limit the menu to drinks and pastries only. Sandwiches and other food items are out of scope.

## Visual Assets

### Files Provided:
- `hero.png`: Coffeeshop hero image showing a barista preparing coffee drinks at an espresso machine. Warm, inviting atmosphere with pastries visible on shelves in background.
- `about.jpg`: Two customers enjoying coffee at a table, holding takeaway cups. Establishes the casual coffeeshop customer experience.
- `gallery1.png` through `gallery9.png`: Product gallery images including blueberry muffins/scones, iced coffee drinks, cupcakes, and a sandwich (noted as out of scope).
- `team1.png` through `team4.png`: Staff/team member portraits.
- `test1.png` through `test3.png`: Customer testimonial portraits.
- `callout-bg.jpg`, `testimonials-bg.jpg`: Background images for website sections.

### Visual Insights:
- The coffeeshop has a modern, warm aesthetic
- Products shown include specialty coffee drinks and baked pastries (muffins, cupcakes)
- The imagery supports a typical coffeeshop menu with drinks and pastries
- Sandwich visible in gallery is explicitly out of scope per user clarification
- Fidelity level: High-fidelity photography (website assets, not wireframes)

## Requirements Summary

### Functional Requirements

**Drink Entity:**
- name (String)
- description (String)
- Embedded size/price collection with entries for SMALL, MEDIUM, LARGE sizes, each with its own price

**Pastry Entity:**
- name (String)
- description (String)
- price (BigDecimal)
- isVegan (boolean)
- isGlutenFree (boolean)

**Public API Endpoints:**
- `GET /api/menu` - Returns complete menu with both drinks and pastries
- `GET /api/menu/drinks` - Returns all drinks
- `GET /api/menu/pastries` - Returns all pastries
- `GET /api/menu/drinks/{id}` - Returns single drink by ID
- `GET /api/menu/pastries/{id}` - Returns single pastry by ID

**Admin CRUD Endpoints:**
- Create, Read, Update, Delete operations for drinks
- Create, Read, Update, Delete operations for pastries

**Sample Data Seeding:**
- 8-10 drinks (mix of coffees, teas, specialty drinks) loaded at startup
- 5-6 pastries (croissants, muffins, cookies, etc.) loaded at startup

### Reusability Opportunities
- `MyEntity.java` can serve as a template for Panache entity patterns
- `GreetingResource.java` can serve as a template for JAX-RS resource structure
- DDD architecture patterns should be established with this feature for future features to follow

### Scope Boundaries

**In Scope:**
- Drink domain entity with name, description, and size/price pairs
- Pastry domain entity with name, description, price, and dietary flags
- Public GET endpoints for menu retrieval
- Admin CRUD endpoints for menu management
- Sample data seeding at application startup

**Out of Scope:**
- Image URLs for menu items
- Inventory tracking
- Seasonal or limited-time item support
- Availability/active flags on items
- Category fields for organizing items
- Sandwiches or other food categories beyond drinks and pastries
- Nutritional information (calories, allergen warnings)

### Technical Considerations
- Implementation in existing Quarkus project at `/Users/jeremydavis/Workspace/Docker/coffeeshop26/coffeeshop26/`
- Use Hibernate ORM with Panache for persistence
- Use JAX-RS (RESTEasy Reactive) for REST endpoints
- Follow DDD architecture with domain, application, and infrastructure layers
- PostgreSQL database (with H2 option for dev/demo)
- Size enum (SMALL, MEDIUM, LARGE) for drink sizes
- Embedded collection pattern for drink size/price pairs
