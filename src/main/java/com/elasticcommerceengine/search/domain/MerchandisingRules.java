package com.elasticcommerceengine.search.domain;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Merchandising decisions that apply to one search term.
 *
 * @param pinned  products shown first, in order; hidden products are removed from this list
 * @param boosts  products whose relevance is raised, keyed by product id
 * @param hidden  products removed from the results
 */
public record MerchandisingRules(List<ProductId> pinned, Map<ProductId, Integer> boosts, Set<ProductId> hidden) {

    public static final MerchandisingRules NONE = new MerchandisingRules(List.of(), Map.of(), Set.of());

    public MerchandisingRules {
        Set<ProductId> hiddenIds = hidden == null ? Set.of() : Set.copyOf(hidden);
        hidden = hiddenIds;
        pinned = pinned == null ? List.of() : pinned.stream()
                .distinct()
                .filter(id -> !hiddenIds.contains(id))
                .toList();
        boosts = boosts == null ? Map.of() : Map.copyOf(boosts);
    }
}
