# ADR-0003 - Package Organization

## Status

Accepted

## Context

Package organization should promote feature cohesion and maintainability.

## Decision

Use Package-By-Feature.

## Structure

com.elasticcommerceengine

    search
    autocomplete
    synonym
    queryrule
    catalog
    cache
    observability

Each feature contains:

    domain
    application
    adapters

## Rejected Alternatives

Package-By-Layer:

- controller
- service
- repository
- dto

## Consequences

Business capabilities remain isolated and easier to evolve.