# ADR-0009 - Cluster Cache Propagation

## Status

Accepted

## Context

The application may run on multiple instances.

Cache consistency is required.

## Decision

Implement cache invalidation propagation between instances.

## Mechanism

Peer-to-peer HTTP communication.

Internal endpoint:

POST /internal/cache/invalidate

## Rules

The receiving node:

- Updates local cache
- Propagates changes to peers

## Non Goals

No Kafka.

No Redis.

No external messaging system.

## Consequences

The implementation demonstrates distributed coordination concepts.