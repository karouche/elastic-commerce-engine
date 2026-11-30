package com.elasticcommerceengine.search.domain;

import java.util.List;

public record Facet(String name, List<FacetValue> values) {

    public Facet {
        values = List.copyOf(values);
    }
}
