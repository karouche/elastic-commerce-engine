# Target Architecture

## Overview

Elastic Commerce Engine is a modern Search & Discovery platform designed to demonstrate enterprise-grade backend engineering practices.

Technology stack:

- Java 25
- Spring Boot 4
- Elasticsearch 9
- Hexagonal Architecture
- Virtual Threads
- Docker Compose
- Prometheus
- Grafana
- Testcontainers
- ArchUnit
- GitHub Actions

---

# Architecture Goals

The architecture must demonstrate:

- Clean Architecture principles
- Hexagonal Architecture
- DDD Lite
- Separation of concerns
- Search platform engineering
- Observability-first mindset

The architecture must remain understandable and not be overengineered.

---

# High Level Architecture

```mermaid
flowchart LR

Client["Client Applications"]

SearchAPI["REST API"]

UseCases["Application Use Cases"]

Domain["Domain Model"]

SearchPort["Product Search Port"]

SynonymPort["Synonym Port"]

RulePort["Query Rule Port"]

Elastic["Elasticsearch"]

Cache["Cluster Cache"]

Metrics["Prometheus/Micrometer"]

Client --> SearchAPI
SearchAPI --> UseCases

UseCases --> Domain

UseCases --> SearchPort
UseCases --> SynonymPort
UseCases --> RulePort

SearchPort --> Elastic
SynonymPort --> Elastic
RulePort --> Elastic

SearchAPI --> Metrics
SearchAPI --> Cache
```

---

# Project Structure

```text
elastic-commerce-engine
│
├── src
│   ├── main
│   │   ├── java
│   │   └── resources
│   │
│   └── test
│
├── docs
│   ├── adr
│   └── architecture
│
├── monitoring
│   ├── prometheus
│   └── grafana
│
├── docker
│
├── .github
│
└── docker-compose.yml
```

---

# Java Package Structure

```text
com.elasticcommerceengine
│
├── common
│
├── search
│
├── autocomplete
│
├── synonym
│
├── queryrule
│
├── cache
│
├── observability
│
└── configuration
```

Package-by-feature is mandatory.

---

# Search Feature

```text
search
│
├── domain
│   ├── Product
│   ├── ProductId
│   ├── SearchQuery
│   ├── SearchResult
│   ├── Facet
│   └── FacetValue
│
├── application
│   ├── port
│   │   ├── in
│   │   └── out
│   │
│   └── usecase
│
└── adapters
    ├── in
    └── out
```

---

# Search Domain

Domain objects:

```text
Product
ProductId

SearchQuery

SearchResult

Facet

FacetValue
```

The domain must not reference Elasticsearch.

---

# Search Application

Inbound ports:

```java
SearchProductsUseCase
```

Outbound ports:

```java
ProductSearchPort
```

Implementation:

```java
SearchProductsService
```

---

# Search Adapters

Inbound:

```text
SearchController
```

Outbound:

```text
ElasticsearchProductSearchAdapter
```

---

# Autocomplete Feature

```text
autocomplete
│
├── domain
│   └── AutocompleteSuggestion
│
├── application
│
└── adapters
```

Use Cases:

```text
FindSuggestionsUseCase
```

Ports:

```text
AutocompletePort
```

Adapter:

```text
ElasticsearchAutocompleteAdapter
```

---

# Synonym Feature

Purpose:

Manage synonym dictionaries.

```text
synonym
│
├── domain
│   └── SynonymRule
│
├── application
│
└── adapters
```

Use Cases:

```text
CreateSynonymRuleUseCase

UpdateSynonymRuleUseCase

DeleteSynonymRuleUseCase

GetSynonymRulesUseCase
```

Adapter:

```text
ElasticsearchSynonymAdapter
```

---

# Query Rules Feature

Purpose:

Business search optimization.

Examples:

- Product boosting
- Product pinning
- Product demotion

```text
queryrule
│
├── domain
│   ├── QueryRule
│   ├── RuleCondition
│   └── RuleAction
│
├── application
│
└── adapters
```

Use Cases:

```text
CreateQueryRuleUseCase

UpdateQueryRuleUseCase

FindQueryRuleUseCase

DeleteQueryRuleUseCase
```

---

# Cache Feature

Purpose:

Distributed cache invalidation.

```text
cache
│
├── domain
│
├── application
│
└── adapters
```

Domain:

```java
CacheEntry
CacheKey
```

Use Cases:

```java
InvalidateCacheUseCase

PropagateInvalidationUseCase
```

Adapters:

```java
LocalCacheAdapter

PeerNodeAdapter
```

---

# Cluster Communication

```mermaid
sequenceDiagram

participant A as Node A
participant B as Node B
participant C as Node C

A->>A: Update Local Cache

A->>B: Invalidate Cache

A->>C: Invalidate Cache

B->>B: Refresh Cache

C->>C: Refresh Cache
```

---

# Observability Feature

```text
observability
│
├── metrics
│
├── logging
│
└── tracing
```

---

# Metrics

Business Metrics:

```text
search_requests_total

search_zero_results_total

search_latency

autocomplete_requests_total

synonym_updates_total

query_rule_updates_total

cache_hits_total

cache_misses_total
```

Technical Metrics:

```text
jvm_memory_used

jvm_threads_live

http_server_requests

virtual_threads_created
```

---

# REST API

Search:

```http
GET /products/search?q=ps5
```

Autocomplete:

```http
GET /autocomplete?q=ps
```

Synonyms:

```http
POST /synonyms

GET /synonyms

PUT /synonyms/{id}

DELETE /synonyms/{id}
```

Query Rules:

```http
POST /query-rules

GET /query-rules

PUT /query-rules/{id}

DELETE /query-rules/{id}
```

Cache:

```http
POST /cache/invalidate
```

Internal Cluster:

```http
POST /internal/cache/invalidate
```

---

# Elasticsearch Index Strategy

Catalog:

```text
products
```

Synonyms:

```text
synonyms
```

Query Rules:

```text
query-rules
```

---

# Infrastructure Components

```mermaid
flowchart LR

API["Elastic Commerce Engine"]

ES["Elasticsearch"]

PROM["Prometheus"]

GRAF["Grafana"]

API --> ES
PROM --> API
GRAF --> PROM
```

---

# Testing Strategy

## Unit Tests

Test:

- Domain
- Use Cases

Tools:

- JUnit 5
- AssertJ
- Mockito

---

## Integration Tests

Test:

- Elasticsearch adapters
- REST APIs

Tools:

- Testcontainers

---

## Architecture Tests

Tools:

- ArchUnit

Architecture rules:

- Domain must not depend on Spring
- Domain must not depend on Elasticsearch
- Adapters cannot access domain internals directly
- Controllers cannot access repositories

---

# Future Extensions

The architecture should allow future integration of:

## Recommendations

```text
recommendation
```

Examples:

- Similar products
- Frequently bought together

---

## Vector Search

```text
vectorsearch
```

Capabilities:

- Semantic search
- Embeddings
- Hybrid search

---

## AI Search

```text
aisearch
```

Capabilities:

- Spring AI
- RAG
- Query rewriting
- AI-generated answers

These additions must not require major architecture refactoring.

---

# Definition Of Done

A feature is complete when:

- Domain model exists
- Use case exists
- Port contracts exist
- Adapter implementation exists
- Unit tests exist
- Integration tests exist
- OpenAPI documentation exists
- Metrics are exposed
- Architecture rules remain respected

The project should resemble a simplified internal Search Platform used by a large e-commerce company rather than a tutorial application.