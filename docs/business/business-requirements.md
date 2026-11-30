# Business Requirements

## Project Overview

Elastic Commerce Engine is a backend platform designed to power product discovery for a large e-commerce website.

The system is inspired by the search platforms used by companies such as:

- Fnac Darty
- Decathlon
- ManoMano
- Carrefour
- Leroy Merlin

The purpose of the application is to help customers find products quickly and efficiently.

The platform must provide enterprise-grade search capabilities while demonstrating modern Java engineering practices.

---

# Business Problem

Large e-commerce catalogs may contain hundreds of thousands or millions of products.

Customers often experience difficulties finding products because:

- Search terms are ambiguous
- Users make typing mistakes
- Product names differ from customer vocabulary
- Product catalogs constantly evolve

The platform must improve product discoverability.

---

# Business Goals

The platform must:

- Improve search relevance
- Reduce zero-result searches
- Improve navigation through facets
- Support merchandising teams
- Provide observability and monitoring
- Support horizontal scaling

---

# Primary Users

## Customer

The customer searches for products.

Examples:

- ps5
- samsung tv
- iphone 18

The customer expects:

- Relevant results
- Fast response time
- Useful filters
- Helpful suggestions

---

## Merchandising Manager

The merchandising team controls product visibility.

Examples:

- Promote products
- Pin products
- Demote products
- Hide products

The platform must provide APIs to manage these rules.

---

## Search Engineer

The search engineer maintains search quality.

Responsibilities:

- Manage synonyms
- Analyze search metrics
- Investigate zero-result searches
- Optimize ranking

---

# Functional Requirements

## FR-001 Product Search

Users must be able to search products using free text.

Example:

GET /products/search?q=ps5

The platform should:

- Search product titles
- Search descriptions
- Search attributes

---

## FR-002 Faceted Navigation

Users must be able to refine search results.

Supported facets:

- Brand
- Category
- Price Range
- Availability

Example:

Brand=Sony
Category=Console

---

## FR-003 Autocomplete

Users must receive suggestions while typing.

Example:

Input:

ps

Suggestions:

- ps5
- ps5 slim
- ps5 controller

Autocomplete responses should be fast.

Target latency:

< 50 milliseconds

---

## FR-004 Synonym Management

Search engineers must manage business synonyms.

Example:

tv

television
smart tv

The platform must support:

- Create
- Update
- Delete
- List

operations.

---

## FR-005 Query Rules

Business teams must influence search results.

Example:

Query:

ps5

Action:

Promote Sony Playstation 5

Examples:

- Boost products
- Pin products
- Hide products

---

## FR-006 Distributed Cache Invalidation

The platform may run on multiple application instances.

When data changes:

- Local caches must be invalidated
- Other nodes must be notified

The implementation should not require external messaging systems.

---

# Non Functional Requirements

## NFR-001 Availability

The platform should support multiple instances.

Example:

4 application nodes.

---

## NFR-002 Performance

Search requests:

95th percentile
< 150 milliseconds

Autocomplete:

95th percentile
< 50 milliseconds

---

## NFR-003 Scalability

The application must support:

- Horizontal scaling
- Stateless APIs

except for local caches.

---

## NFR-004 Observability

The platform must expose metrics.

Examples:

- Search traffic
- Zero-result searches
- Search latency
- Cache hit ratio

---

## NFR-005 Testability

Every use case must be testable independently.

Business rules must not depend on Spring.

---

## NFR-006 Internationalization

The platform supports French (FR) and English (EN).

Customer-facing and API-facing messages are localized with message bundles:

- `messages.properties` (EN, default)
- `messages_fr.properties` (FR)

The language of each request comes from the `Accept-Language` header and falls back to EN.

Both bundles must define the same keys. Examples of localized keys:

| Key | EN | FR |
|---|---|---|
| `problem.title.notFound` | Resource not found | Ressource introuvable |
| `problem.title.badRequest` | Invalid request | Requête invalide |
| `problem.title.invalidSearchQuery` | Invalid search query | Requête de recherche invalide |
| `search.term.blank` | Search term must not be blank | Le terme de recherche ne doit pas être vide |
| `synonym.notFound` | Synonym rule {0} not found | La règle de synonyme {0} est introuvable |

Synonym rules are language-specific. Each language has its own synonym file (`synonyms-en.txt`, `synonyms-fr.txt`), and a search uses the analyzer for the request language.

---

# Domain Concepts

The system relies on the following concepts:

- Product
- Search Query
- Search Result
- Facet
- Facet Value
- Autocomplete Suggestion
- Synonym Rule
- Query Rule
- Ranking Strategy
- Cache Invalidation

These concepts define the ubiquitous language of the platform.

---

# Product Discovery Lifecycle

Customer enters query

↓

Autocomplete suggests alternatives

↓

Search executes

↓

Synonyms expand query

↓

Query Rules are applied

↓

Results are ranked

↓

Facets are computed

↓

Response is returned

---

# Future Evolution

The architecture must allow future integration of:

## Semantic Search

Vector search.

Embedding-based retrieval.

---

## Hybrid Search

Keyword search
+
Vector search.

---

## AI Assisted Search

Query rewriting.

RAG.

Answer generation.

---

## Recommendation Engine

Frequently bought together.

Similar products.

Cross-sell.

---

# Success Criteria

The project is considered successful if it demonstrates:

- Modern Java expertise
- Search engineering expertise
- Elasticsearch expertise
- Hexagonal architecture
- Observability best practices
- Distributed system considerations
- Production-quality code

The system should feel like a simplified internal Search Platform used by a large e-commerce company rather than a tutorial application.