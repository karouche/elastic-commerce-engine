# ADR-0005 - Adopt Virtual Threads

## Status

Accepted

## Context

Java Virtual Threads are now the recommended concurrency model for IO-bound applications.

## Decision

Use Virtual Threads for request execution.

## Rules

Preferred:

Executors.newVirtualThreadPerTaskExecutor()

Avoid:

Executors.newFixedThreadPool()

Avoid custom pooling of virtual threads.

## Goals

Demonstrate:

- High concurrency
- Simpler programming model
- Modern Java practices

## Consequences

The codebase remains aligned with current Java recommendations.