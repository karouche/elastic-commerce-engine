package com.elasticcommerceengine.search.application.usecase;

import com.elasticcommerceengine.search.application.port.in.SearchProductsUseCase;
import com.elasticcommerceengine.search.application.port.out.MerchandisingRulesPort;
import com.elasticcommerceengine.search.application.port.out.ProductSearchPort;
import com.elasticcommerceengine.search.application.port.out.SearchMetricsPort;
import com.elasticcommerceengine.search.application.port.out.SearchResultCachePort;
import com.elasticcommerceengine.search.domain.MerchandisingRules;
import com.elasticcommerceengine.search.domain.SearchQuery;
import com.elasticcommerceengine.search.domain.SearchResult;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

public final class SearchProductsService implements SearchProductsUseCase {

    private final ProductSearchPort productSearchPort;
    private final MerchandisingRulesPort merchandisingRulesPort;
    private final SearchResultCachePort cache;
    private final SearchMetricsPort searchMetrics;

    public SearchProductsService(ProductSearchPort productSearchPort,
                                 MerchandisingRulesPort merchandisingRulesPort,
                                 SearchResultCachePort cache,
                                 SearchMetricsPort searchMetrics) {
        this.productSearchPort = Objects.requireNonNull(productSearchPort);
        this.merchandisingRulesPort = Objects.requireNonNull(merchandisingRulesPort);
        this.cache = Objects.requireNonNull(cache);
        this.searchMetrics = Objects.requireNonNull(searchMetrics);
    }

    @Override
    public SearchResult searchProducts(SearchQuery query) {
        long startedAt = System.nanoTime();
        try {
            Optional<SearchResult> cached = cache.get(query);
            if (cached.isPresent()) {
                searchMetrics.recordCacheHit();
                searchMetrics.recordSuccess(elapsedSince(startedAt), cached.get().hasNoResults());
                return cached.get();
            }
            searchMetrics.recordCacheMiss();
            MerchandisingRules rules = merchandisingRulesPort.rulesFor(query.term());
            SearchResult result = productSearchPort.search(query, rules);
            cache.put(query, result);
            searchMetrics.recordSuccess(elapsedSince(startedAt), result.hasNoResults());
            return result;
        } catch (RuntimeException ex) {
            searchMetrics.recordFailure(elapsedSince(startedAt));
            throw ex;
        }
    }

    private static Duration elapsedSince(long startedAt) {
        return Duration.ofNanos(System.nanoTime() - startedAt);
    }
}
