package com.elasticcommerceengine.cache.adapters.in.web;

import com.elasticcommerceengine.cache.domain.CacheKey;
import io.swagger.v3.oas.annotations.media.Schema;

public record CacheInvalidationRequest(
        @Schema(description = "Cache key to invalidate", example = "search:running shoes",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String key
) {

    CacheKey toDomain() {
        return new CacheKey(key);
    }
}
