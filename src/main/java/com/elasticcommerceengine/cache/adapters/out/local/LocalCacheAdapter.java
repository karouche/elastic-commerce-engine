package com.elasticcommerceengine.cache.adapters.out.local;

import com.elasticcommerceengine.cache.application.port.out.LocalCachePort;
import com.elasticcommerceengine.cache.domain.CacheKey;
import org.springframework.cache.CacheManager;

public final class LocalCacheAdapter implements LocalCachePort {

    private final CacheManager cacheManager;

    public LocalCacheAdapter(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    @Override
    public void invalidate(CacheKey key) {
        for (String cacheName : cacheManager.getCacheNames()) {
            var cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.evict(key.value());
            }
        }
    }
}
