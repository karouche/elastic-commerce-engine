package com.elasticcommerceengine.search.application.port.out;

import com.elasticcommerceengine.search.domain.MerchandisingRules;
import com.elasticcommerceengine.search.domain.SearchQuery;
import com.elasticcommerceengine.search.domain.SearchResult;

public interface ProductSearchPort {

    SearchResult search(SearchQuery query, MerchandisingRules rules);
}
