package com.elasticcommerceengine.search.domain;

import java.util.List;

public record SearchResult(
        List<Product> products,
        long totalCount,
        int page,
        int pageSize,
        List<Facet> facets
) {

    public SearchResult {
        products = List.copyOf(products);
        facets = List.copyOf(facets);
    }

    public boolean hasNoResults() {
        return totalCount == 0;
    }
}
