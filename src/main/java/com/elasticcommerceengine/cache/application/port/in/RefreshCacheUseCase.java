package com.elasticcommerceengine.cache.application.port.in;

import com.elasticcommerceengine.cache.domain.CacheKey;

public interface RefreshCacheUseCase {

    void execute(CacheKey key);

}
