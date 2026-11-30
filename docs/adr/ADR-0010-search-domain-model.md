# ADR-0010 - Search Domain Model

## Status

Accepted

## Core Concepts

Product

SearchQuery

SearchResult

Facet

FacetValue

AutocompleteSuggestion

SynonymRule

QueryRule

BoostingStrategy

## Decision

These concepts belong to the Domain Layer.

## Rules

Domain concepts:

- Must not reference Elasticsearch
- Must not reference Spring
- Must model business language

## Example

Allowed:

SearchResult

Forbidden:

SearchHit
SearchResponse
BoolQueryBuilder

## Consequences

Business concepts remain independent from implementation details.