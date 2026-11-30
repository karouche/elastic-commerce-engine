package com.elasticcommerceengine.search.adapters.in.web;

import com.elasticcommerceengine.search.domain.Facet;

import java.util.List;

record FacetResponse(String name, List<FacetValueResponse> values) {

    static FacetResponse from(Facet facet) {
        return new FacetResponse(
                facet.name(),
                facet.values().stream()
                        .map(value -> new FacetValueResponse(value.value(), value.productCount()))
                        .toList()
        );
    }

    record FacetValueResponse(String value, long productCount) {
    }
}
