# Tech Stack

## Framework and Runtime

- **Application Framework:** Quarkus
- **Language/Runtime:** Java 25
- **Build Tool:** Maven
- **Integration Framework:** Apache Camel (Quarkus extension)

## Frontend

- **Architecture:** Single Page Application (SPA)
- **JavaScript:** Vanilla JavaScript or lightweight framework
- **CSS Framework:** Modern CSS (Flexbox/Grid) or Tailwind CSS
- **Build:** Static assets served by Quarkus or separate dev server

## Backend

- **REST API:** JAX-RS (RESTEasy Reactive)
- **Dependency Injection:** CDI (Contexts and Dependency Injection)
- **Architecture:** Domain-Driven Design (DDD)
  - Domain layer with aggregates and entities
  - Application services for business logic
  - Infrastructure layer for REST resources
- **Logging:** Quarkus built-in logging (JBoss Logging)

## Integration

- **Integration Framework:** Apache Camel with Quarkus
- **Patterns Used:**
  - REST DSL for service-to-service communication
  - Content-based routing
  - Service aggregation

## AI/LLM

- **LLM Runtime:** Docker-hosted local LLM (e.g., Ollama)
- **Model:** Small local model suitable for text generation (e.g., Llama 2, Mistral)
- **Integration:** REST API calls via Camel routes

## Database and Storage

- **Database:** PostgreSQL (or H2 for development/demo)
- **ORM:** Hibernate ORM with Panache
- **Migrations:** Flyway or Quarkus dev services

## Containerization and Deployment

- **Containerization:** Docker
- **Orchestration:** Docker Compose
- **Services Containerized:**
  - Quarkus backend application
  - Frontend (if separate)
  - Trending analytics service
  - Local LLM service (Ollama)
  - Database (PostgreSQL)

## Testing and Quality

- **Unit Testing:** JUnit 5
- **Integration Testing:** Quarkus Test Framework, REST Assured
- **Mocking:** Mockito
- **Linting/Formatting:** Checkstyle or project-defined standards

## Development Tools

- **IDE:** IntelliJ IDEA or VS Code with Java extensions
- **Live Reload:** Quarkus Dev Mode (`quarkus dev`)
- **API Testing:** curl, HTTPie, or Postman
