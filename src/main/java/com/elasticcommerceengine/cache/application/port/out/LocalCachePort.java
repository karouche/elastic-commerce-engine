package com.elasticcommerceengine.cache.application.port.out;

import com.elasticcommerceengine.cache.domain.CacheKey;

public interface LocalCachePort {

    void invalidate(CacheKey key);

}
