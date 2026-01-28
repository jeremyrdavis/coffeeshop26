# Task Breakdown: Menu Data Model and API

## Overview
Total Tasks: 6 Task Groups with 38 Sub-tasks

This feature implements domain entities for drinks and pastries with JAX-RS REST endpoints to retrieve and manage menu items, including sample data seeding for the coffeeshop application.

## Task List

### Domain Layer

#### Task Group 1: Domain Entities and Value Objects
**Dependencies:** None

- [x] 1.0 Complete domain layer entities
  - [x] 1.1 Write 4-6 focused tests for domain entities
    - Test Size enum values exist (SMALL, MEDIUM, LARGE)
    - Test Drink entity creation with valid size/price map
    - Test Drink entity requires at least one size/price pair
    - Test Pastry entity creation with all fields
    - Test Pastry price has 2 decimal precision
    - Test dietary flag combinations on Pastry
  - [x] 1.2 Create Size enum
    - Location: `io.arrogantprogrammer.menu.domain.Size`
    - Values: SMALL, MEDIUM, LARGE
  - [x] 1.3 Create Drink entity
    - Location: `io.arrogantprogrammer.menu.domain.Drink`
    - Extend PanacheEntity for auto-generated Long ID
    - Fields: name (String), description (String)
    - Use `@ElementCollection` with `Map<Size, BigDecimal>` for size/price pairs
    - Add `@Entity` annotation
    - Reference: `MyEntity.java` for Panache pattern
  - [x] 1.4 Create Pastry entity
    - Location: `io.arrogantprogrammer.menu.domain.Pastry`
    - Extend PanacheEntity for auto-generated Long ID
    - Fields: name (String), description (String), price (BigDecimal)
    - Dietary flags: isVegan (boolean), isGlutenFree (boolean)
    - Add `@Entity` annotation
    - Price stored with 2 decimal precision
  - [x] 1.5 Ensure domain layer tests pass
    - Run ONLY the 4-6 tests written in 1.1
    - Verify entities compile and instantiate correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- Size enum has exactly 3 values: SMALL, MEDIUM, LARGE
- Drink entity persists with embedded size/price collection
- Pastry entity persists with all required fields
- Both entities extend PanacheEntity correctly
- The 4-6 tests written in 1.1 pass

---

### Application Layer

#### Task Group 2: Application Service
**Dependencies:** Task Group 1

- [x] 2.0 Complete application service layer
  - [x] 2.1 Write 4-6 focused tests for MenuService
    - Test getAllDrinks() returns list of drinks
    - Test getAllPastries() returns list of pastries
    - Test getDrinkById() returns drink when found
    - Test getDrinkById() returns empty Optional when not found
    - Test getPastryById() returns pastry when found
    - Test getPastryById() returns empty Optional when not found
  - [x] 2.2 Create MenuService
    - Location: `io.arrogantprogrammer.menu.application.MenuService`
    - Use `@ApplicationScoped` CDI annotation
    - Implement query methods using Panache active record pattern:
      - `getAllDrinks()`: returns `List<Drink>`
      - `getAllPastries()`: returns `List<Pastry>`
      - `getDrinkById(Long id)`: returns `Optional<Drink>`
      - `getPastryById(Long id)`: returns `Optional<Pastry>`
    - Implement admin mutation methods:
      - `createDrink(Drink drink)`: persists and returns Drink
      - `updateDrink(Long id, Drink drink)`: updates and returns Optional<Drink>
      - `deleteDrink(Long id)`: deletes and returns boolean success
      - `createPastry(Pastry pastry)`: persists and returns Pastry
      - `updatePastry(Long id, Pastry pastry)`: updates and returns Optional<Pastry>
      - `deletePastry(Long id)`: deletes and returns boolean success
    - Use `@Transactional` for mutation methods
  - [x] 2.3 Ensure application layer tests pass
    - Run ONLY the 4-6 tests written in 2.1
    - Verify service methods work with Panache
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- MenuService is properly annotated with @ApplicationScoped
- All query methods return correct types
- All mutation methods handle transactions correctly
- The 4-6 tests written in 2.1 pass

---

### Infrastructure Layer - DTOs

#### Task Group 3: Data Transfer Objects
**Dependencies:** Task Group 1

- [x] 3.0 Complete DTO layer
  - [x] 3.1 Write 3-4 focused tests for DTOs
    - Test DrinkDTO record creation and field access
    - Test PastryDTO record creation and field access
    - Test MenuDTO contains both drink and pastry lists
    - Test DTO mapping from entity to DTO
  - [x] 3.2 Create DrinkDTO record
    - Location: `io.arrogantprogrammer.menu.infrastructure.dto.DrinkDTO`
    - Fields: id (Long), name (String), description (String), prices (Map<String, BigDecimal>)
    - Note: prices map uses String keys for JSON serialization of Size enum
  - [x] 3.3 Create PastryDTO record
    - Location: `io.arrogantprogrammer.menu.infrastructure.dto.PastryDTO`
    - Fields: id (Long), name (String), description (String), price (BigDecimal), isVegan (boolean), isGlutenFree (boolean)
  - [x] 3.4 Create MenuDTO record
    - Location: `io.arrogantprogrammer.menu.infrastructure.dto.MenuDTO`
    - Fields: drinks (List<DrinkDTO>), pastries (List<PastryDTO>)
  - [x] 3.5 Create DrinkCreateDTO and DrinkUpdateDTO records
    - Location: `io.arrogantprogrammer.menu.infrastructure.dto`
    - DrinkCreateDTO: name (String), description (String), prices (Map<String, BigDecimal>)
    - DrinkUpdateDTO: name (String), description (String), prices (Map<String, BigDecimal>)
  - [x] 3.6 Create PastryCreateDTO and PastryUpdateDTO records
    - Location: `io.arrogantprogrammer.menu.infrastructure.dto`
    - PastryCreateDTO: name (String), description (String), price (BigDecimal), isVegan (boolean), isGlutenFree (boolean)
    - PastryUpdateDTO: name (String), description (String), price (BigDecimal), isVegan (boolean), isGlutenFree (boolean)
  - [x] 3.7 Create DtoMapper utility class
    - Location: `io.arrogantprogrammer.menu.infrastructure.dto.DtoMapper`
    - Static methods to convert entities to DTOs and vice versa
    - Handle Size enum to String conversion for JSON compatibility
  - [x] 3.8 Ensure DTO tests pass
    - Run ONLY the 3-4 tests written in 3.1
    - Verify records compile and serialize correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- All DTOs are Java records (immutable)
- DrinkDTO prices use String keys for JSON serialization
- MenuDTO correctly aggregates drinks and pastries
- DtoMapper handles all entity-to-DTO conversions
- The 3-4 tests written in 3.1 pass

---

### Infrastructure Layer - REST API

#### Task Group 4: Public Menu API Resource
**Dependencies:** Task Groups 2 and 3

- [x] 4.0 Complete public menu API
  - [x] 4.1 Write 5-6 focused tests for MenuResource
    - Test GET /api/menu returns 200 with MenuDTO containing drinks and pastries
    - Test GET /api/menu/drinks returns 200 with list of DrinkDTO
    - Test GET /api/menu/pastries returns 200 with list of PastryDTO
    - Test GET /api/menu/drinks/{id} returns 200 with DrinkDTO when found
    - Test GET /api/menu/drinks/{id} returns 404 when not found
    - Test GET /api/menu/pastries/{id} returns 404 when not found
  - [x] 4.2 Create MenuResource
    - Location: `io.arrogantprogrammer.menu.infrastructure.MenuResource`
    - Base path: `@Path("/api/menu")`
    - Inject MenuService
    - Reference: `GreetingResource.java` for JAX-RS pattern
  - [x] 4.3 Implement GET /api/menu endpoint
    - Returns MenuDTO with all drinks and pastries
    - Use `@GET`, `@Produces(MediaType.APPLICATION_JSON)`
  - [x] 4.4 Implement GET /api/menu/drinks endpoints
    - `GET /api/menu/drinks` returns List<DrinkDTO>
    - `GET /api/menu/drinks/{id}` returns DrinkDTO or 404
    - Use `@Path("drinks")` and `@PathParam("id")`
  - [x] 4.5 Implement GET /api/menu/pastries endpoints
    - `GET /api/menu/pastries` returns List<PastryDTO>
    - `GET /api/menu/pastries/{id}` returns PastryDTO or 404
    - Use `@Path("pastries")` and `@PathParam("id")`
  - [x] 4.6 Ensure public API tests pass
    - Run ONLY the 5-6 tests written in 4.1
    - Verify all GET endpoints return correct responses
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- All endpoints produce APPLICATION_JSON
- 404 responses returned for non-existent items
- MenuDTO correctly aggregates all menu items
- The 5-6 tests written in 4.1 pass

---

#### Task Group 5: Admin Menu API Resource
**Dependencies:** Task Groups 2 and 3

- [x] 5.0 Complete admin menu API
  - [x] 5.1 Write 6-8 focused tests for AdminMenuResource
    - Test POST /api/admin/menu/drinks creates drink and returns 201
    - Test PUT /api/admin/menu/drinks/{id} updates drink and returns 200
    - Test PUT /api/admin/menu/drinks/{id} returns 404 when not found
    - Test DELETE /api/admin/menu/drinks/{id} returns 204 on success
    - Test POST /api/admin/menu/pastries creates pastry and returns 201
    - Test PUT /api/admin/menu/pastries/{id} updates pastry and returns 200
    - Test DELETE /api/admin/menu/pastries/{id} returns 204 on success
    - Test DELETE /api/admin/menu/pastries/{id} returns 404 when not found
  - [x] 5.2 Create AdminMenuResource
    - Location: `io.arrogantprogrammer.menu.infrastructure.AdminMenuResource`
    - Base path: `@Path("/api/admin/menu")`
    - Inject MenuService
    - Note: Authentication/authorization is out of scope for this spec
  - [x] 5.3 Implement drink CRUD endpoints
    - `POST /api/admin/menu/drinks` creates drink, returns 201 with DrinkDTO
    - `PUT /api/admin/menu/drinks/{id}` updates drink, returns DrinkDTO or 404
    - `DELETE /api/admin/menu/drinks/{id}` deletes drink, returns 204 or 404
    - Use `@Consumes(MediaType.APPLICATION_JSON)` for input
  - [x] 5.4 Implement pastry CRUD endpoints
    - `POST /api/admin/menu/pastries` creates pastry, returns 201 with PastryDTO
    - `PUT /api/admin/menu/pastries/{id}` updates pastry, returns PastryDTO or 404
    - `DELETE /api/admin/menu/pastries/{id}` deletes pastry, returns 204 or 404
    - Use `@Consumes(MediaType.APPLICATION_JSON)` for input
  - [x] 5.5 Ensure admin API tests pass
    - Run ONLY the 6-8 tests written in 5.1
    - Verify all CRUD operations work correctly
    - Do NOT run the entire test suite at this stage

**Acceptance Criteria:**
- POST endpoints return 201 with created resource
- PUT endpoints return updated resource or 404
- DELETE endpoints return 204 on success or 404
- All endpoints use proper HTTP methods and status codes
- The 6-8 tests written in 5.1 pass

---

### Data Seeding

#### Task Group 6: Sample Data and Final Integration
**Dependencies:** Task Groups 1-5

- [x] 6.0 Complete sample data seeding and integration verification
  - [x] 6.1 Create import.sql with sample drinks
    - Location: `src/main/resources/import.sql`
    - Include 10 drinks: Espresso, Americano, Latte, Cappuccino, Mocha, Cold Brew, Iced Latte, Chai Latte, Matcha Latte, Hot Chocolate
    - Each drink has SMALL, MEDIUM, LARGE prices
    - Price increments of $0.50-$1.00 between sizes
    - Insert drink_prices entries for the ElementCollection
  - [x] 6.2 Add sample pastries to import.sql
    - Include 6 pastries: Croissant, Blueberry Muffin, Chocolate Chip Cookie, Cinnamon Roll, Banana Bread, Vegan Brownie
    - Mix of dietary options: at least 1 vegan (Vegan Brownie), at least 1 gluten-free
    - Prices appropriate for pastry items ($2.50-$5.00 range)
  - [x] 6.3 Configure sequence reset in import.sql
    - Reset sequences after seed data insertion
    - Ensure new entities get IDs after seeded data
  - [x] 6.4 Write 3-4 integration tests for seeded data
    - Test that 10 drinks are loaded on startup
    - Test that 6 pastries are loaded on startup
    - Test GET /api/menu returns expected count of items
    - Test at least one vegan pastry exists
  - [x] 6.5 Run full feature test suite
    - Run ALL tests from Task Groups 1-6
    - Expected total: approximately 25-34 tests
    - Verify all endpoints work with seeded data
    - Confirm end-to-end functionality

**Acceptance Criteria:**
- 10 drinks seeded with correct size/price pairs
- 6 pastries seeded with mix of dietary options
- At least 1 vegan pastry and 1 gluten-free pastry
- Sequences reset correctly for new entity creation
- All feature tests pass (approximately 25-34 tests total)
- GET /api/menu returns complete menu with all seeded items

---

## Execution Order

Recommended implementation sequence based on technical dependencies:

```
1. Task Group 1: Domain Entities (Size enum, Drink, Pastry)
   |
   +---> 2. Task Group 2: Application Service (MenuService)
   |
   +---> 3. Task Group 3: DTOs (DrinkDTO, PastryDTO, MenuDTO, mappers)
         |
         +---> 4. Task Group 4: Public Menu API (MenuResource)
         |
         +---> 5. Task Group 5: Admin Menu API (AdminMenuResource)
               |
               +---> 6. Task Group 6: Sample Data Seeding and Integration
```

**Notes:**
- Task Groups 2 and 3 can be implemented in parallel after Group 1
- Task Groups 4 and 5 can be implemented in parallel after Groups 2 and 3
- Task Group 6 must be last as it depends on all other components

## File Structure

After implementation, the following files will exist:

```
src/main/java/io/arrogantprogrammer/menu/
  domain/
    Size.java
    Drink.java
    Pastry.java
  application/
    MenuService.java
  infrastructure/
    MenuResource.java
    AdminMenuResource.java
    dto/
      DrinkDTO.java
      PastryDTO.java
      MenuDTO.java
      DrinkCreateDTO.java
      DrinkUpdateDTO.java
      PastryCreateDTO.java
      PastryUpdateDTO.java
      DtoMapper.java

src/main/resources/
  import.sql (updated with menu seed data)

src/test/java/io/arrogantprogrammer/menu/
  domain/
    DrinkTest.java
    PastryTest.java
  application/
    MenuServiceTest.java
  infrastructure/
    MenuResourceTest.java
    AdminMenuResourceTest.java
    MenuIntegrationTest.java
```

## Visual Reference

Visual assets in `planning/visuals/` provide context for menu item inspiration:
- `hero.png`: Espresso machine and pastry display
- `gallery1.png` - `gallery9.png`: Product photography of drinks and baked goods
- Drinks shown: Specialty iced coffees, hot lattes
- Pastries shown: Muffins, cupcakes, scones
- Note: Sandwich in gallery is explicitly out of scope
