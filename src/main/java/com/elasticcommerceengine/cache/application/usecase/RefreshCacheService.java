package com.elasticcommerceengine.cache.application.usecase;

import com.elasticcommerceengine.cache.application.port.in.RefreshCacheUseCase;
import com.elasticcommerceengine.cache.application.port.out.LocalCachePort;
import com.elasticcommerceengine.cache.domain.CacheKey;

public final class RefreshCacheService implements RefreshCacheUseCase {

    private final LocalCachePort localCache;

    public RefreshCacheService(LocalCachePort localCache) {
        this.localCache = localCache;
    }

    @Override
    public void execute(CacheKey key) {
        localCache.invalidate(key);
    }
}
