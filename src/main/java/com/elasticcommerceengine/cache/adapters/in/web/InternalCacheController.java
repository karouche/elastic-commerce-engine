package com.elasticcommerceengine.cache.adapters.in.web;

import com.elasticcommerceengine.cache.application.port.in.RefreshCacheUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/cache")
@Tag(name = "Internal cache", description = "Peer-to-peer cache invalidation, not for public use")
class InternalCacheController {

    private final RefreshCacheUseCase refreshCache;

    InternalCacheController(RefreshCacheUseCase refreshCache) {
        this.refreshCache = refreshCache;
    }

    @PostMapping("/invalidate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Invalidate a cache key on this node only")
    void invalidate(@RequestBody CacheInvalidationRequest request) {
        refreshCache.execute(request.toDomain());
    }
}
