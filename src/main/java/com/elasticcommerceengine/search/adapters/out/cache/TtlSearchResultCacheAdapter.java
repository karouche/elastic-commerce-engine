package com.elasticcommerceengine.search.adapters.out.cache;

import com.elasticcommerceengine.search.application.port.out.SearchResultCachePort;
import com.elasticcommerceengine.search.domain.SearchQuery;
import com.elasticcommerceengine.search.domain.SearchResult;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

public final class TtlSearchResultCacheAdapter implements SearchResultCachePort {

    private final Duration ttl;
    private final int maxEntries;
    private final LongSupplier nanoClock;
    private final ConcurrentHashMap<SearchQuery, Entry> entries = new ConcurrentHashMap<>();

    public TtlSearchResultCacheAdapter(Duration ttl, int maxEntries) {
        this(ttl, maxEntries, System::nanoTime);
    }

    TtlSearchResultCacheAdapter(Duration ttl, int maxEntries, LongSupplier nanoClock) {
        this.ttl = ttl;
        this.maxEntries = maxEntries;
        this.nanoClock = nanoClock;
    }

    @Override
    public Optional<SearchResult> get(SearchQuery query) {
        Entry entry = entries.get(query);
        if (entry == null) {
            return Optional.empty();
        }
        if (isExpired(entry, nanoClock.getAsLong())) {
            entries.remove(query, entry);
            return Optional.empty();
        }
        return Optional.of(entry.result());
    }

    @Override
    public void put(SearchQuery query, SearchResult result) {
        long now = nanoClock.getAsLong();
        if (entries.size() >= maxEntries) {
            entries.values().removeIf(entry -> isExpired(entry, now));
        }
        if (entries.size() < maxEntries) {
            entries.put(query, new Entry(result, now));
        }
    }

    private boolean isExpired(Entry entry, long now) {
        return now - entry.storedAtNanos() >= ttl.toNanos();
    }

    private record Entry(SearchResult result, long storedAtNanos) {
    }
}
