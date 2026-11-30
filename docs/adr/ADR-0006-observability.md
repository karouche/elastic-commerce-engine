# ADR-0006 - Observability First

## Status

Accepted

## Context

A production-grade platform requires full observability.

## Decision

Adopt:

- Micrometer
- Prometheus
- Grafana

## Metrics

Search

- search_requests_total
- search_latency
- search_zero_results_total

Autocomplete

- autocomplete_requests_total

Cache

- cache_hits_total
- cache_misses_total

System

- jvm_threads
- jvm_memory
- http_server_requests

## Dashboards

Grafana dashboards must provide:

- Request throughput
- Error rate
- Response time
- Cache efficiency

## Consequences

Operational visibility becomes a first-class concern.