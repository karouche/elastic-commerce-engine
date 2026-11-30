package com.elasticcommerceengine.search.application.port.in;

import com.elasticcommerceengine.search.domain.SearchQuery;
import com.elasticcommerceengine.search.domain.SearchResult;

public interface SearchProductsUseCase {

    SearchResult searchProducts(SearchQuery query);
}
