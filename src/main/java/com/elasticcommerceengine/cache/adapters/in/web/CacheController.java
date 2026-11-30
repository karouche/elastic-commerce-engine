package com.elasticcommerceengine.cache.adapters.in.web;

import com.elasticcommerceengine.cache.application.port.in.InvalidateCacheUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cache")
@Tag(name = "Cache", description = "Cache administration")
class CacheController {

    private final InvalidateCacheUseCase invalidateCache;

    CacheController(InvalidateCacheUseCase invalidateCache) {
        this.invalidateCache = invalidateCache;
    }

    @PostMapping("/invalidate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Invalidate a cache key on this node and propagate to peers")
    void invalidate(@RequestBody CacheInvalidationRequest request) {
        invalidateCache.execute(request.toDomain());
    }
}
