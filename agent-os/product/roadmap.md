# Product Roadmap

1. [ ] Menu Data Model and API — Create domain entities for drinks and pastries with JAX-RS endpoints to retrieve menu items; includes sample data seeding `S`

2. [ ] Menu Display Frontend — Build SPA page that fetches and displays drinks and pastries from the backend API in a responsive grid layout `S`

3. [ ] Order Domain Model — Create order aggregate with line items, customer name, and order status; implement repository and service layer following DDD patterns `M`

4. [ ] Order Placement API — Implement JAX-RS endpoints for creating orders and retrieving order details; validate order contents against available menu items `S`

5. [ ] Order Modal UI — Create modal component for order placement with item selection, quantity controls, customer name input, and order submission `M`

6. [ ] Receipt Generation — Implement receipt display showing order summary, itemized list with prices, and total; displayed after successful order submission `S`

7. [ ] Trending Service Integration — Create separate trending analytics service and Camel route to aggregate order data; expose trending items endpoint `M`

8. [ ] Trending Display UI — Add "What's Trending" section to frontend that polls trending endpoint and displays popular items with order counts `S`

9. [ ] Local LLM Docker Setup — Configure Docker Compose to run local LLM service (e.g., Ollama); document setup and model selection `M`

10. [ ] LLM Camel Integration — Create Camel route to call local LLM service for generating personalized receipt messages based on order contents and customer name `M`

11. [ ] Personalized Receipt Messages — Integrate LLM-generated messages into receipt display; handle fallback gracefully if LLM service is unavailable `S`

12. [ ] Docker Compose Orchestration — Create complete Docker Compose configuration for all services (backend, frontend, trending service, LLM); include health checks and networking `M`

13. [ ] Demo Documentation — Write getting-started guide explaining architecture, how to run the demo, and key code patterns to study `S`

> Notes
> - Order items by technical dependencies and product architecture
> - Each item should represent an end-to-end (frontend + backend) functional and testable feature
> - Items 1-6 establish core ordering functionality (MVP)
> - Items 7-8 add the trending integration feature
> - Items 9-11 add LLM personalization
> - Items 12-13 complete the demonstration package
