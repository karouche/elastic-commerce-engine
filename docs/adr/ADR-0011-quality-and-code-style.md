# ADR-0011 - Quality Standards

## Status

Accepted

## Decision

Adopt modern Java development practices.

## Rules

Prefer:

- Records
- Constructor injection
- Immutable objects
- Explicit naming

Avoid:

- Field injection
- Static utility classes
- Mutable DTOs when unnecessary

## Static Analysis

Use:

- SonarQube
- Checkstyle
- SpotBugs

## Build Policy

All Pull Requests must:

- Compile
- Pass tests
- Pass quality gate

## Consequences

The project showcases professional-grade development standards.