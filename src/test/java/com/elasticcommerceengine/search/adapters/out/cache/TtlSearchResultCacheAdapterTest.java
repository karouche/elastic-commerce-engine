package com.elasticcommerceengine.search.adapters.out.cache;

import static org.assertj.core.api.Assertions.assertThat;

import com.elasticcommerceengine.search.domain.SearchQuery;
import com.elasticcommerceengine.search.domain.SearchResult;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class TtlSearchResultCacheAdapterTest {

    private static final SearchResult EMPTY = new SearchResult(List.of(), 0, 1, 20, List.of());

    @Test
    void returnsCachedResultUntilTtlExpires() {
        AtomicLong nanos = new AtomicLong();
        TtlSearchResultCacheAdapter cache = new TtlSearchResultCacheAdapter(Duration.ofSeconds(30), 10, nanos::get);
        SearchQuery query = new SearchQuery("shoes", 1, 20, null);

        cache.put(query, EMPTY);
        nanos.set(Duration.ofSeconds(29).toNanos());
        assertThat(cache.get(query)).contains(EMPTY);

        nanos.set(Duration.ofSeconds(30).toNanos());
        assertThat(cache.get(query)).isEmpty();
    }

    @Test
    void doesNotStoreNewEntriesWhenFullOfLiveEntries() {
        AtomicLong nanos = new AtomicLong();
        TtlSearchResultCacheAdapter cache = new TtlSearchResultCacheAdapter(Duration.ofMinutes(1), 1, nanos::get);
        SearchQuery first = new SearchQuery("shoes", 1, 20, null);
        SearchQuery second = new SearchQuery("boots", 1, 20, null);

        cache.put(first, EMPTY);
        cache.put(second, EMPTY);

        assertThat(cache.get(first)).contains(EMPTY);
        assertThat(cache.get(second)).isEmpty();
    }
}
