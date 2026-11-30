# Copilot Instructions - Elastic Commerce Engine

## Project Overview

Elastic Commerce Engine is a modern Search & Discovery platform designed to showcase enterprise-grade backend engineering practices.

The project demonstrates:

- Java 25
- Spring Boot 4
- Elasticsearch 9
- Hexagonal Architecture
- DDD Lite
- Virtual Threads
- Micrometer
- Prometheus
- Grafana
- Testcontainers
- ArchUnit
- GitHub Actions

This project is intended as a professional portfolio and must reflect production-quality engineering standards.

---

# Architecture Principles

The project follows Hexagonal Architecture.

Layers:

- Domain
- Application
- Adapters

Dependency direction must always point inward.

Adapters -> Application -> Domain

The Domain layer must depend on nothing else.

---

# Domain Layer Rules

The Domain layer contains:

- Entities
- Value Objects
- Domain Services
- Domain Exceptions
- Domain Ports

The Domain layer MUST NOT depend on:

- Spring
- Elasticsearch
- HTTP
- Micrometer
- Prometheus
- Jackson
- Infrastructure concerns

Forbidden examples:

```java
@Autowired

@RestController

@Service

ElasticsearchClient

SearchResponse

ResponseEntity
```

Domain code must remain framework agnostic.

Prefer immutable models.

Use records whenever appropriate.

Example:

```java
public record ProductId(String value) {}
```

---

# Application Layer Rules

The Application layer orchestrates use cases.

Responsibilities:

- Execute business use cases
- Coordinate ports
- Manage transactions
- Validate application-level rules

The Application layer must not contain infrastructure code.

Use cases should be small and focused.

Example:

```java
SearchProductsUseCase

AutocompleteUseCase

UpdateSynonymRuleUseCase

RefreshClusterCacheUseCase
```

One use case per business action.

---

# Adapter Layer Rules

Adapters are the only components allowed to interact with technologies.

Examples:

- REST Controllers
- Elasticsearch Adapters
- Prometheus Integration
- Grafana Dashboards
- External APIs

Adapters implement ports defined by the application/domain layers.

Example:

```java
class ElasticsearchProductSearchAdapter
        implements ProductSearchPort
```

---

# Package Organization

Use Package By Feature.

Preferred structure:

com.elasticcommerceengine

    search
        domain
        application
        adapters

    autocomplete
        domain
        application
        adapters

    synonym
        domain
        application
        adapters

    queryrule
        domain
        application
        adapters

Avoid package-by-layer structures such as:

controller
service
repository
dto

at the root level.

---

# Elasticsearch Rules

Elasticsearch code must remain isolated.

Only outbound adapters may use:

```java
ElasticsearchClient
SearchRequest
SearchResponse
Query
Aggregation
```

Never expose Elasticsearch classes outside adapters.

Never leak Elasticsearch concepts into domain objects.

Allowed:

```java
SearchResult
Facet
Product
```

Forbidden:

```java
SearchHit
SearchResponse
BoolQueryBuilder
```

The domain must remain compatible with future migration to:

- OpenSearch
- Solr
- Google Retail Search

---

# API Design Rules

Use REST APIs.

Endpoints should be resource-oriented.

Examples:

GET /products/search

GET /autocomplete

GET /synonyms

POST /synonyms

PUT /query-rules/{id}

Use DTOs at the controller boundary.

Never expose domain models directly.

Use Problem Details (RFC7807) for error handling.

---

# Java Coding Standards

Prefer:

- Records
- Sealed interfaces where appropriate
- Pattern matching
- Constructor injection
- Immutable objects
- Explicit naming

Avoid:

- Field injection
- Mutable shared state
- Static utility classes
- God objects
- Deep inheritance hierarchies

Example:

```java
public record SearchQuery(
        String term,
        int page,
        int pageSize
) {}
```

---

# Virtual Threads

Use Virtual Threads for request processing.

Preferred:

```java
Executors.newVirtualThreadPerTaskExecutor()
```

Avoid:

```java
Executors.newFixedThreadPool(...)
```

Avoid explicit thread pool sizing.

Do not create custom virtual thread pools.

Assume workloads are blocking and IO-bound.

---

# Caching Rules

The platform demonstrates distributed cache propagation.

Requirements:

- Local in-memory cache
- Peer-to-peer invalidation
- HTTP propagation

No Redis.

No Kafka.

No RabbitMQ.

The goal is educational simplicity.

---

# Observability Rules

Observability is mandatory.

Every significant use case should expose metrics.

Use:

- Micrometer
- Prometheus

Metrics naming convention:

search_requests_total

search_latency

search_zero_results_total

autocomplete_requests_total

cache_hits_total

cache_misses_total

Prefer tags instead of metric name duplication.

Example:

```java
Counter.builder("search_requests_total")
       .tag("type", "autocomplete")
```

---

# Logging Rules

Use structured logging.

Log business events.

Do not log secrets.

Do not log passwords.

Do not log personal data.

Preferred:

```java
log.info(
    "Search executed. term={} results={}",
    term,
    resultCount
);
```

---

# Testing Rules

Testing is mandatory.

### Unit Tests

Use:

- JUnit 5
- AssertJ
- Mockito

### Integration Tests

Use:

- Testcontainers
- Elasticsearch containers

### Architecture Tests

Use:

- ArchUnit

Examples:

- Domain cannot depend on Spring
- Domain cannot depend on Elasticsearch
- Controllers cannot access repositories directly

---

# Documentation Rules

Every public API must be documented.

Generate OpenAPI documentation.

Every major feature must include:

- Purpose
- Architecture
- Example requests
- Example responses

---

# Naming Rules

Names must be business-oriented.

Good:

Product

Facet

QueryRule

AutocompleteSuggestion

SearchResult

Bad:

SearchDto

SearchResponseObject

DataManager

Utils

Helper

Manager

Processor

Avoid generic names.

All names should reflect domain language.

---

# Pull Request Rules

Every contribution must:

- Compile
- Pass tests
- Pass architecture rules
- Pass quality gate

Code readability is preferred over micro-optimizations.

Favor maintainability over cleverness.

---

# Copilot Guidance

When generating code:

1. Follow Hexagonal Architecture.
2. Respect layer boundaries.
3. Prefer immutable models.
4. Use records whenever possible.
5. Isolate Elasticsearch in adapters.
6. Generate tests alongside production code.
7. Generate clean, production-quality code.
8. Favor readability over brevity.
9. Use business terminology.
10. Never introduce framework dependencies into the domain layer.