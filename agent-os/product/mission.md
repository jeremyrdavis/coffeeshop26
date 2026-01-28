# Product Mission

## Pitch

Coffeeshop26 is a demonstration application that helps developers learning enterprise Java understand Quarkus, Apache Camel, and Docker integration by providing a realistic, full-stack coffeeshop ordering system with modern features including AI-generated content.

## Users

### Primary Customers
- **Java Developers**: Engineers looking to learn or evaluate Quarkus as a backend framework
- **Integration Developers**: Developers exploring Apache Camel for enterprise integration patterns
- **DevOps Engineers**: Practitioners learning Docker containerization and local LLM deployment

### User Personas

**Backend Developer** (Mid-level, 2-5 years experience)
- **Role:** Java developer exploring modern frameworks
- **Context:** Working at a company considering migration from Spring to Quarkus
- **Pain Points:** Lack of realistic, complete examples showing Quarkus in action; difficulty understanding how components fit together
- **Goals:** Understand Quarkus patterns, see best practices in a real application, learn Docker integration

**Full-Stack Developer** (Junior to Mid-level)
- **Role:** Developer building end-to-end applications
- **Context:** Learning how to connect modern SPAs with Java backends
- **Pain Points:** Tutorials often cover only fragments; hard to see the full picture
- **Goals:** See a complete frontend-to-backend implementation with real business logic

**Integration Engineer** (Mid to Senior level)
- **Role:** Developer responsible for connecting systems
- **Context:** Evaluating Apache Camel for enterprise integration needs
- **Pain Points:** Camel documentation is vast; need practical examples
- **Goals:** Understand how Camel integrates with Quarkus and external services

## The Problem

### Learning Enterprise Java is Fragmented

Developers learning Quarkus, Camel, and Docker often struggle with fragmented tutorials that show isolated concepts without demonstrating how components work together in a realistic application. This leads to incomplete understanding and difficulty applying knowledge to real projects.

**Our Solution:** Provide a complete, working demonstration application that showcases all three technologies working together in a familiar domain (coffeeshop ordering), making it easy to understand patterns and relationships.

### Modern AI Integration is Unclear

Many developers want to understand how to integrate LLMs into Java applications, but examples are scarce and often require cloud API keys or complex setups.

**Our Solution:** Demonstrate local LLM integration via Docker, showing how to generate personalized content without external dependencies.

## Differentiators

### Complete Vertical Slice
Unlike fragmented tutorials that show only REST endpoints or only Camel routes, Coffeeshop26 provides a complete vertical slice from SPA frontend through Quarkus backend, Camel integration, and Docker-hosted services. This results in developers understanding how all pieces connect in production-like scenarios.

### Local-First AI Demo
Unlike demos requiring cloud API keys, our application runs an LLM locally via Docker, demonstrating practical AI integration that developers can immediately run and modify. This results in lower barrier to entry and no cloud costs for experimentation.

### Familiar Domain
Unlike abstract examples, the coffeeshop domain is universally understood, allowing developers to focus on technology rather than business logic comprehension. This results in faster learning and clearer pattern recognition.

## Key Features

### Core Features
- **Menu Display:** Browse available drinks and pastries in a clean, responsive interface
- **Order Placement:** Select items, enter customer name, and submit orders through an intuitive modal workflow
- **Receipt Generation:** View order confirmation with itemized details and personalized AI-generated messages

### Integration Features
- **Trending Orders:** Real-time display of popular items aggregated from a separate analytics service via Camel
- **LLM Personalization:** Docker-hosted local LLM generates unique, personalized messages for each receipt

### Technical Demonstration Features
- **Quarkus Backend:** RESTful APIs using JAX-RS with proper service injection and domain-driven design
- **Camel Routes:** Enterprise integration patterns connecting multiple services
- **Docker Composition:** Multi-container setup demonstrating service orchestration including local LLM
