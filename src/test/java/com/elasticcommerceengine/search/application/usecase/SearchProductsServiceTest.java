package com.elasticcommerceengine.search.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.elasticcommerceengine.search.application.port.out.MerchandisingRulesPort;
import com.elasticcommerceengine.search.application.port.out.ProductSearchPort;
import com.elasticcommerceengine.search.application.port.out.SearchMetricsPort;
import com.elasticcommerceengine.search.application.port.out.SearchResultCachePort;
import com.elasticcommerceengine.search.domain.MerchandisingRules;
import com.elasticcommerceengine.search.domain.SearchQuery;
import com.elasticcommerceengine.search.domain.SearchResult;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SearchProductsServiceTest {

    private final SearchQuery query = new SearchQuery("shoes", 1, 20, Map.of());
    private final SearchResult result = new SearchResult(List.of(), 5, 1, 20, List.of());

    private ProductSearchPort productSearchPort;
    private MerchandisingRulesPort rulesPort;
    private SearchResultCachePort cache;
    private SearchMetricsPort searchMetrics;
    private SearchProductsService service;

    @BeforeEach
    void setUp() {
        productSearchPort = mock(ProductSearchPort.class);
        rulesPort = mock(MerchandisingRulesPort.class);
        cache = mock(SearchResultCachePort.class);
        searchMetrics = mock(SearchMetricsPort.class);
        service = new SearchProductsService(productSearchPort, rulesPort, cache, searchMetrics);
    }

    @Test
    void servesCachedResultWithoutQueryingElasticsearch() {
        when(cache.get(query)).thenReturn(Optional.of(result));

        assertThat(service.searchProducts(query)).isSameAs(result);

        verify(searchMetrics).recordCacheHit();
        verify(searchMetrics).recordSuccess(any(), eq(false));
        verifyNoInteractions(productSearchPort, rulesPort);
        verify(cache, never()).put(any(), any());
    }

    @Test
    void searchesWithMerchandisingRulesAndCachesOnMiss() {
        MerchandisingRules rules = MerchandisingRules.NONE;
        when(cache.get(query)).thenReturn(Optional.empty());
        when(rulesPort.rulesFor("shoes")).thenReturn(rules);
        when(productSearchPort.search(query, rules)).thenReturn(result);

        assertThat(service.searchProducts(query)).isSameAs(result);

        verify(searchMetrics).recordCacheMiss();
        verify(cache).put(query, result);
    }

    @Test
    void recordsZeroResultsWhenNothingMatches() {
        SearchResult empty = new SearchResult(List.of(), 0, 1, 20, List.of());
        when(cache.get(query)).thenReturn(Optional.empty());
        when(productSearchPort.search(any(), any())).thenReturn(empty);

        service.searchProducts(query);

        verify(searchMetrics).recordSuccess(any(), eq(true));
    }

    @Test
    void recordsFailureAndDoesNotCacheWhenSearchFails() {
        IllegalStateException failure = new IllegalStateException("cluster unavailable");
        when(cache.get(query)).thenReturn(Optional.empty());
        when(productSearchPort.search(any(), any())).thenThrow(failure);

        assertThatThrownBy(() -> service.searchProducts(query)).isSameAs(failure);

        verify(searchMetrics).recordFailure(any());
        verify(cache, never()).put(any(), any());
    }
}
