# ADR-0004 - Isolate Elasticsearch Behind Ports

## Status

Accepted

## Context

The platform relies heavily on Elasticsearch.

Vendor dependencies must not leak into the domain.

## Decision

Elasticsearch integration is implemented exclusively through outbound adapters.

## Rules

Allowed:

adapters/out/elasticsearch

Forbidden:

- Elasticsearch APIs in domain
- Elasticsearch APIs in application

## Example

Domain:

ProductSearchPort

Adapter:

ElasticsearchProductSearchAdapter

## Consequences

Future migration to:

- OpenSearch
- Solr
- Google Retail Search

remains possible with minimal impact.