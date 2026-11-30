package com.elasticcommerceengine.cache.domain;

public record CacheMessage(CacheKey key) {

    public CacheMessage {
        if (key == null) {
            throw new InvalidCacheKeyException("cache.message.keyMissing");
        }
    }
}
