# Elasticsearch E-Commerce Platform

A modern e-commerce search platform built with Java 25, Spring Boot, Elasticsearch, and Hexagonal Architecture.

This project also demonstrates AI-assisted software development using GitHub Copilot.

## Features

- Product search with pagination, facets, price and availability filters.
- Autocomplete suggestions.
- Language-specific synonym rules and search analyzers for English and French.
- Query rules for boosting, pinning and hiding products.
- Search result caching and peer-to-peer cache invalidation.
- OpenAPI documentation, health checks and Prometheus metrics.

## Prerequisites

- JDK 25 and Maven for local development.
- Docker and Docker Compose for the bundled services and Testcontainers integration tests.

## Getting started

From the project directory, start the application and its dependencies:

```shell
docker compose up --build
```

Prometheus and Grafana configuration files are included in their images rather than bind-mounted. After changing files under `monitoring`, run `docker compose up --build` again to apply them; this also works with a remote Docker daemon that cannot access the client filesystem.

The Compose stack exposes:

| Service | Address |
|---|---|
| Application | http://localhost:8080 |
| Elasticsearch | http://localhost:9200 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 |

Swagger UI is available at http://localhost:8080/swagger-ui.html. The OpenAPI specification is available as JSON at http://localhost:8080/v3/api-docs and YAML at http://localhost:8080/v3/api-docs.yaml. It includes API metadata, endpoint groups, query parameter descriptions, and request-body schemas. Health and metrics are available at `/actuator/health` and `/actuator/prometheus`.

![Swagger UI overview showing the API endpoint groups](docs/swagger-ui.jpg)

The application creates the `products` and `query-rules` indices if they do not already exist. It does not populate the product index; search results depend on products indexed in Elasticsearch.

To run the application directly instead, start Elasticsearch with access to the same synonym files as the application, then run:

```shell
mvn spring-boot:run
```

By default, the application writes synonym files under `./data/synonyms`, while Elasticsearch reads them from `analysis` under its configuration directory. These must refer to the same files, including when Elasticsearch runs in a container. The Compose configuration provides a shared volume for this purpose.

> The Compose stack disables Elasticsearch security and exposes administrative endpoints. It is intended for local development, not production deployment.

## API examples

Search for products, optionally filtering by brand, category, price and availability:

```shell
curl "http://localhost:8080/products/search?q=shoes&brand=Acme&minPrice=20&maxPrice=100&available=true&page=1&size=20"
```

Request autocomplete suggestions:

```shell
curl "http://localhost:8080/autocomplete?q=shoe"
```

Create a French synonym rule:

```shell
curl -X POST "http://localhost:8080/synonyms" -H "Content-Type: application/json" -d "{\"term\":\"canape\",\"synonyms\":[\"sofa\"],\"language\":\"fr\"}"
```

The `/synonyms` and `/query-rules` endpoints support listing and creating rules; use `PUT` or `DELETE` on `/{id}` to update or delete a rule. The cache endpoints are `/cache/invalidate` and `/internal/cache/invalidate`; the latter is intended for peer nodes rather than public use. See Swagger UI for request and response schemas.

## Internationalization and synonyms

Search uses the language selected by the `Accept-Language` header (`en` or `fr`, defaulting to English). Synonym requests accept an optional `language` field, also defaulting to `en`. Rules are stored in `synonyms-en.txt` and `synonyms-fr.txt`; example files are in [`src/main/resources/synonyms`](src/main/resources/synonyms).

Localized error messages use Spring message bundles configured as `messages`. Both English and French bundles must be present on the classpath for translated error titles and details; otherwise message keys may be returned instead.

An existing `products` index is not automatically updated when its analyzer configuration changes. If upgrading from the earlier single-synonym-file configuration, plan an index migration or recreation and reindex products; deleting an index removes its data.

## Configuration

Defaults are defined in [`application.yml`](src/main/resources/application.yml):

| Environment variable | Default | Purpose |
|---|---|---|
| `ELASTICSEARCH_URI` | `http://localhost:9200` | Elasticsearch endpoint |
| `ELASTICSEARCH_INDEX` | `products` | Product index |
| `ELASTICSEARCH_QUERY_RULE_INDEX` | `query-rules` | Query rule index |
| `SYNONYMS_DIRECTORY` | `./data/synonyms` | Application-side synonym directory |
| `SYNONYMS_ELASTICSEARCH_DIRECTORY` | `analysis` | Elasticsearch configuration-relative synonym directory |
| `CLUSTER_NODE_ID` | `node-1` | Cache cluster node identifier |

## Building and testing

```shell
mvn test
mvn verify
```

`mvn test` runs unit and architecture tests. `mvn verify` also runs the `*IT` integration tests using Testcontainers and checks the JaCoCo coverage threshold; it requires a working Docker environment. If the message bundles are absent, localized error assertions cannot pass.

## Project documentation

- [Business requirements](docs/business/business-requirements.md)
- [Target architecture](docs/architecture/target-architecture.md)
- [Domain model and ports](docs/architecture/domain-model-and-ports.md)
- [Architecture decision records](docs/adr)
