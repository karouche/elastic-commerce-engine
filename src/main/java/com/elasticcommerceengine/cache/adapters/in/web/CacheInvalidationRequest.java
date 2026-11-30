package com.elasticcommerceengine.cache.adapters.in.web;

import com.elasticcommerceengine.cache.domain.CacheKey;

public record CacheInvalidationRequest(String key) {

    CacheKey toDomain() {
        return new CacheKey(key);
    }
}
