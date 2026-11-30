# Elastic Commerce Engine - Project Context

## Purpose

Elastic Commerce Engine is a modern Search & Discovery platform for e-commerce.

The project showcases enterprise-grade backend engineering practices using:

- Java 25
- Spring Boot 4
- Elasticsearch 9
- Hexagonal Architecture
- Virtual Threads
- Prometheus
- Grafana
- Testcontainers

This project is intended to resemble a real-world Search Platform used by large e-commerce companies.

Examples:

- Fnac Darty
- Decathlon
- ManoMano
- Carrefour
- Leroy Merlin
- CDiscount

The objective is not to build a complete e-commerce application.

The objective is to build the Search Platform powering such systems.

---

# Business Domain

The platform is responsible for helping customers discover products.

Product discovery includes:

- Search
- Autocomplete
- Facets
- Synonyms
- Ranking
- Query Rules
- Merchandising Rules

The platform exposes APIs used by:

- Websites
- Mobile applications
- Internal merchandising tools

---

# Ubiquitous Language

Use the following business vocabulary consistently.

## Product

A product represents an item that can be purchased.

Examples:

- Playstation 5
- Samsung Television
- iPhone 18
- Dyson Vacuum Cleaner

A product may contain:

- Identifier
- Title
- Description
- Brand
- Category
- Price
- Availability
- Attributes

---

## Search Query

Represents what the user is searching for.

Examples:

- ps5
- iphone
- smart tv samsung

A Search Query is a business concept.

It is not an Elasticsearch query.

---

## Search Result

Represents the outcome of a search.

Contains:

- Matching products
- Total count
- Facets
- Applied rules
- Metadata

SearchResult must remain independent from Elasticsearch.

---

## Facet

A facet allows users to filter search results.

Examples:

Brand

- Samsung
- Sony
- Apple

Category

- TV
- Smartphone
- Laptop

Price Range

- 0-100€
- 100-500€
- 500€+

Facets are business concepts.

---

## Autocomplete Suggestion

Suggestions shown while users type.

Examples:

User types:

ps

Suggestions:

- ps5
- ps5 slim
- ps5 controller

Autocomplete is distinct from Search.

---

## Synonym Rule

Defines equivalent terms.

Examples:

tv => television

iphone => smartphone

usb key => flash drive

Purpose:

Improve recall.

---

## Query Rule

Business rules applied to specific queries.

Examples:

Query:

ps5

Rule:

Boost Sony Playstation 5 products.

Query:

black friday

Rule:

Promote products on sale.

---

## Ranking

Determines product ordering.

Ranking combines multiple signals.

Examples:

- Relevance
- Popularity
- Availability
- Freshness
- Business Boost

Ranking strategies should remain business concepts.

---

## Merchandising

Business teams influence search results.

Examples:

- Promote products
- Demote products
- Hide products
- Pin products

Merchandising must be represented explicitly in the domain model.

---

# Search Concepts

The system should demonstrate common search engineering techniques.

Examples:

- Full text search
- Fuzzy matching
- Typo tolerance
- Faceted navigation
- Synonym expansion
- Query rewriting
- Ranking strategies
- Boosting
- Filtering

Implementations may use Elasticsearch internally.

Domain concepts must remain independent.

---

# Product Attributes

Products can contain dynamic attributes.

Examples:

Television

- Screen Size
- Resolution
- Refresh Rate

Smartphone

- Storage
- Color
- Memory

Laptop

- CPU
- Memory
- Disk Size

Attributes should be modeled as flexible domain concepts.

Avoid hard-coding category-specific structures.

---

# Cluster Architecture

The platform runs on multiple instances.

Example:

+-----------+
| Instance A|
+-----------+

+-----------+
| Instance B|
+-----------+

+-----------+
| Instance C|
+-----------+

Responsibilities:

- Serve search traffic
- Maintain local cache
- Propagate cache invalidation

The project demonstrates distributed system concepts without external messaging infrastructure.

Use peer-to-peer HTTP communication.

Do not use:

- Kafka
- Redis
- RabbitMQ

---

# Observability

Observability is a first-class feature.

The platform must expose:

Business Metrics

- Search Requests
- Zero Result Searches
- Autocomplete Requests
- Cache Hit Ratio

Technical Metrics

- JVM Metrics
- Virtual Thread Metrics
- HTTP Metrics
- Elasticsearch Metrics

Monitoring Stack:

- Micrometer
- Prometheus
- Grafana

---

# Expected Features

## Search

Search products by text query.

Support:

- Pagination
- Filtering
- Sorting
- Facets

---

## Autocomplete

Provide suggestions while typing.

Low latency is required.

---

## Synonyms

Manage synonym rules through APIs.

Examples:

POST /synonyms

GET /synonyms

DELETE /synonyms/{id}

---

## Query Rules

Manage business search rules.

Examples:

POST /query-rules

GET /query-rules

DELETE /query-rules/{id}

---

## Cache Propagation

Invalidate cache across all nodes.

Example:

PUT /cache/product/{id}

Triggers:

- Local cache refresh
- Cluster notification

---

# Coding Expectations

Generated code should resemble code written by senior backend engineers.

Priorities:

1. Readability
2. Maintainability
3. Architecture consistency
4. Testability

Avoid:

- Overengineering
- Unnecessary abstractions
- Excessive design patterns

Prefer:

- Records
- Immutable objects
- Constructor injection
- Explicit naming

---

# Demonstration Goals

The project must demonstrate knowledge of:

- Search Engineering
- Backend Architecture
- Elasticsearch
- Distributed Systems
- Java Modern Features
- Observability
- Testing Practices

This is not a tutorial project.

This should feel like a simplified internal platform that could realistically exist within a large e-commerce company.