# ADR-0008 - Testing Strategy

## Status

Accepted

## Decision

Adopt Testing Pyramid principles.

## Unit Tests

Frameworks:

- JUnit 5
- AssertJ
- Mockito

## Integration Tests

Frameworks:

- Testcontainers
- Elasticsearch Container

## Architecture Tests

Framework:

- ArchUnit

## Coverage

Target:

80% minimum

Focus:

- Domain
- Application
- Critical adapters

## Consequences

Architecture regressions can be detected automatically.