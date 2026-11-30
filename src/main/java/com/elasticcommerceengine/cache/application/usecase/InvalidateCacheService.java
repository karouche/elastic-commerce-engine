package com.elasticcommerceengine.cache.application.usecase;

import com.elasticcommerceengine.cache.application.port.in.InvalidateCacheUseCase;
import com.elasticcommerceengine.cache.application.port.out.CachePropagationPort;
import com.elasticcommerceengine.cache.application.port.out.LocalCachePort;
import com.elasticcommerceengine.cache.domain.CacheKey;
import com.elasticcommerceengine.cache.domain.CacheMessage;

public final class InvalidateCacheService implements InvalidateCacheUseCase {

    private final LocalCachePort localCache;
    private final CachePropagationPort propagationPort;

    public InvalidateCacheService(LocalCachePort localCache, CachePropagationPort propagationPort) {
        this.localCache = localCache;
        this.propagationPort = propagationPort;
    }

    @Override
    public void execute(CacheKey key) {
        localCache.invalidate(key);
        propagationPort.propagate(new CacheMessage(key));
    }
}
