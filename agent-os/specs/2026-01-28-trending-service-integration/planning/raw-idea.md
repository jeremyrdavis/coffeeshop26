# Raw Idea: Trending Service Integration

**Roadmap Item:** #7

**Description:**

This functionality will live inside the Quarkus application in coffeeshop26 (not a separate service). It will pull the past hour's orders from the database and call a local LLM served by Docker Desktop to create a trending summary. It will then expose the current summary via a REST endpoint.
