package com.elasticcommerceengine.search.adapters.in.web;

import com.elasticcommerceengine.search.domain.SearchResult;

import java.util.List;

record ProductSearchResponse(
        List<ProductResponse> products,
        long totalCount,
        int page,
        int pageSize,
        List<FacetResponse> facets
) {

    static ProductSearchResponse from(SearchResult result) {
        return new ProductSearchResponse(
                result.products().stream().map(ProductResponse::from).toList(),
                result.totalCount(),
                result.page(),
                result.pageSize(),
                result.facets().stream().map(FacetResponse::from).toList()
        );
    }
}
