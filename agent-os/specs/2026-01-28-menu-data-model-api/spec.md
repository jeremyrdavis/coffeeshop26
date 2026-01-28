# Specification: Menu Data Model and API

## Goal
Create domain entities for drinks and pastries with JAX-RS REST endpoints to retrieve and manage menu items, including sample data seeding for the coffeeshop application.

## User Stories
- As a customer, I want to browse the complete menu so that I can decide what to order
- As an admin, I want to manage menu items (create, update, delete) so that I can keep the menu current

## Specific Requirements

**Drink Domain Entity**
- Create Drink entity with fields: id (Long), name (String), description (String)
- Implement embedded size/price collection using `@ElementCollection` with Map<Size, BigDecimal> structure
- Define Size enum with values: SMALL, MEDIUM, LARGE
- Use PanacheEntity base class for active record pattern with auto-generated ID
- Place entity in domain layer: `io.arrogantprogrammer.menu.domain.Drink`
- All drinks must have at least one size/price pair defined

**Pastry Domain Entity**
- Create Pastry entity with fields: id (Long), name (String), description (String), price (BigDecimal)
- Include dietary flags: isVegan (boolean), isGlutenFree (boolean)
- Use PanacheEntity base class for active record pattern with auto-generated ID
- Place entity in domain layer: `io.arrogantprogrammer.menu.domain.Pastry`
- Price stored as BigDecimal with 2 decimal precision

**Size Enum**
- Create Size enum in domain layer with values: SMALL, MEDIUM, LARGE
- Place in: `io.arrogantprogrammer.menu.domain.Size`

**Public Menu API Resource**
- Create MenuResource at path `/api/menu` in infrastructure layer
- `GET /api/menu` returns MenuDTO containing both drinks and pastries lists
- `GET /api/menu/drinks` returns list of all DrinkDTO objects
- `GET /api/menu/pastries` returns list of all PastryDTO objects
- `GET /api/menu/drinks/{id}` returns single DrinkDTO or 404 if not found
- `GET /api/menu/pastries/{id}` returns single PastryDTO or 404 if not found
- All endpoints produce JSON (MediaType.APPLICATION_JSON)
- Use RESTEasy Reactive with `@Path`, `@GET`, `@Produces` annotations

**Admin CRUD API Resource**
- Create AdminMenuResource at path `/api/admin/menu` in infrastructure layer
- `POST /api/admin/menu/drinks` creates new drink, returns 201 with created DrinkDTO
- `PUT /api/admin/menu/drinks/{id}` updates drink, returns DrinkDTO or 404
- `DELETE /api/admin/menu/drinks/{id}` deletes drink, returns 204 or 404
- `POST /api/admin/menu/pastries` creates new pastry, returns 201 with created PastryDTO
- `PUT /api/admin/menu/pastries/{id}` updates pastry, returns PastryDTO or 404
- `DELETE /api/admin/menu/pastries/{id}` deletes pastry, returns 204 or 404

**DTO Layer**
- Create DrinkDTO record with: id, name, description, Map<String, BigDecimal> prices
- Create PastryDTO record with: id, name, description, price, isVegan, isGlutenFree
- Create MenuDTO record with: List<DrinkDTO> drinks, List<PastryDTO> pastries
- Create DrinkCreateDTO/DrinkUpdateDTO for input validation on admin endpoints
- Create PastryCreateDTO/PastryUpdateDTO for input validation on admin endpoints
- Place DTOs in: `io.arrogantprogrammer.menu.infrastructure.dto`

**Application Service Layer**
- Create MenuService in application layer for business logic orchestration
- Inject repositories/use Panache active record for data access
- Service methods: getAllDrinks(), getAllPastries(), getDrinkById(Long), getPastryById(Long)
- Admin methods: createDrink(), updateDrink(), deleteDrink(), createPastry(), updatePastry(), deletePastry()
- Use `@ApplicationScoped` CDI annotation
- Place in: `io.arrogantprogrammer.menu.application.MenuService`

**Sample Data Seeding**
- Create import.sql with 8-10 drinks and 5-6 pastries
- Drinks should include: Espresso, Americano, Latte, Cappuccino, Mocha, Cold Brew, Iced Latte, Chai Latte, Matcha Latte, Hot Chocolate
- Each drink has SMALL, MEDIUM, LARGE prices with $0.50-$1.00 increments between sizes
- Pastries should include: Croissant, Blueberry Muffin, Chocolate Chip Cookie, Cinnamon Roll, Banana Bread, Vegan Brownie
- Include mix of dietary options: at least 1 vegan item, at least 1 gluten-free item
- Sequence should be reset after seed data insertion

## Visual Design

**`planning/visuals/gallery1.png` through `gallery9.png`**
- Product photography shows specialty coffee drinks (iced, hot) for drink inspiration
- Baked goods visible include muffins, cupcakes, scones - inform pastry names
- Warm, artisan aesthetic suggests craft coffee descriptions
- Sandwich visible in one image is explicitly out of scope

**`planning/visuals/hero.png`**
- Espresso machine prominent - supports espresso-based drink offerings
- Pastries visible on shelves in background
- Professional barista environment informs product quality positioning

## Existing Code to Leverage

**MyEntity.java (Panache Entity Pattern)**
- Demonstrates PanacheEntity extension for auto-generated Long ID
- Shows `@Entity` annotation usage
- Use as template for Drink and Pastry entities
- Active record pattern with public fields

**GreetingResource.java (JAX-RS Pattern)**
- Shows `@Path`, `@GET`, `@Produces` annotation structure
- Template for MenuResource and AdminMenuResource
- MediaType constants for content type declaration

**GreetingResourceTest.java (REST Assured Testing)**
- Demonstrates `@QuarkusTest` annotation for integration tests
- Shows RestAssured given/when/then pattern
- Use as template for MenuResourceTest

**import.sql (Data Seeding)**
- Existing file for seed data insertion
- SQL insert statements executed on startup in dev/test
- Sequence reset pattern shown in comments

**pom.xml (Dependencies)**
- quarkus-hibernate-orm-panache already included for entities
- quarkus-rest-jackson for JSON serialization
- quarkus-jdbc-postgresql for database connectivity
- All required dependencies present, no additions needed

## Out of Scope
- Image URLs or photo references for menu items
- Inventory tracking or stock levels
- Seasonal or limited-time item flags
- Availability/active status toggles on items
- Category or grouping fields for menu organization
- Sandwiches or food items beyond drinks and pastries
- Nutritional information (calories, allergens)
- Authentication/authorization for admin endpoints (future spec)
- Price history or audit logging
- Menu item ordering/sorting preferences
