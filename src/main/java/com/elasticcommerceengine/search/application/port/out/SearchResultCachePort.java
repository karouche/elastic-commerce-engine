package com.elasticcommerceengine.search.application.port.out;

import com.elasticcommerceengine.search.domain.SearchQuery;
import com.elasticcommerceengine.search.domain.SearchResult;
import java.util.Optional;

public interface SearchResultCachePort {

    Optional<SearchResult> get(SearchQuery query);

    void put(SearchQuery query, SearchResult result);
}
