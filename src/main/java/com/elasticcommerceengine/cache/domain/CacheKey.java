package com.elasticcommerceengine.cache.domain;

public record CacheKey(String value) {

    public CacheKey {
        if (value == null || value.isBlank()) {
            throw new InvalidCacheKeyException("cache.key.blank");
        }
        value = value.strip();
    }
}
