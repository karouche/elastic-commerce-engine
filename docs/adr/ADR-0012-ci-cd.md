# ADR-0012 - Continuous Integration

## Status

Accepted

## Decision

Use GitHub Actions.

## Pipeline

1. Build
2. Unit Tests
3. Integration Tests
4. Architecture Tests
5. Sonar Analysis
6. Docker Image Build

## Artifacts

Publish:

- OpenAPI specification
- JaCoCo report
- Docker image

## Goals

Provide production-inspired delivery practices.

## Consequences

Every change is validated automatically.