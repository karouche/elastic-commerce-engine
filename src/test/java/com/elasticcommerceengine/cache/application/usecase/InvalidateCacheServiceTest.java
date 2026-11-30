package com.elasticcommerceengine.cache.application.usecase;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

import com.elasticcommerceengine.cache.application.port.out.CachePropagationPort;
import com.elasticcommerceengine.cache.application.port.out.LocalCachePort;
import com.elasticcommerceengine.cache.domain.CacheKey;
import com.elasticcommerceengine.cache.domain.CacheMessage;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

class InvalidateCacheServiceTest {

    @Test
    void invalidatesLocallyBeforePropagatingToPeers() {
        var localCache = mock(LocalCachePort.class);
        var propagation = mock(CachePropagationPort.class);
        var key = new CacheKey("search:shoes");

        new InvalidateCacheService(localCache, propagation).execute(key);

        InOrder order = inOrder(localCache, propagation);
        order.verify(localCache).invalidate(key);
        order.verify(propagation).propagate(new CacheMessage(key));
    }
}
