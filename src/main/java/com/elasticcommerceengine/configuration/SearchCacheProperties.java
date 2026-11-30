package com.elasticcommerceengine.configuration;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "elastic-commerce.search-cache")
public record SearchCacheProperties(
        @DefaultValue("30s") Duration ttl,
        @DefaultValue("1000") int maxEntries) {

    public SearchCacheProperties {
        if (ttl == null || ttl.isNegative() || ttl.isZero()) {
            throw new IllegalArgumentException("elastic-commerce.search-cache.ttl must be positive");
        }
        if (maxEntries <= 0) {
            throw new IllegalArgumentException("elastic-commerce.search-cache.max-entries must be positive");
        }
    }
}
