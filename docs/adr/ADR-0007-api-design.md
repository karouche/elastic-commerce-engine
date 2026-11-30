# ADR-0007 - REST API Standards

## Status

Accepted

## Decision

Use REST APIs exposed through Spring MVC.

## Rules

Resources:

- /products/search
- /autocomplete
- /synonyms
- /query-rules

Errors:

Use RFC7807 Problem Details.

Documentation:

OpenAPI specification generated automatically.

## DTO Rules

Adapters expose DTOs.

Domain objects remain internal.

## Consequences

The API remains clean and consumer-friendly.