# ADR-0002 - Adopt Hexagonal Architecture

## Status

Accepted

## Context

The project aims to demonstrate modern enterprise architecture patterns.

## Decision

The application adopts Hexagonal Architecture.

The architecture consists of:

- Domain Layer
- Application Layer
- Adapter Layer

## Rules

### Domain

Must not depend on:

- Spring Framework
- Elasticsearch
- Infrastructure concerns

May only contain:

- Entities
- Value Objects
- Domain Services
- Domain Ports

### Application

Responsible for:

- Use Case orchestration
- Port definitions
- Transaction boundaries

### Adapters

Responsible for:

- REST APIs
- Elasticsearch integration
- Monitoring integration
- External system integration

## Consequences

Business logic remains independent from frameworks and infrastructure technologies.