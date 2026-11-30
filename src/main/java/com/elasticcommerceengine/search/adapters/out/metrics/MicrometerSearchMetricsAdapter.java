package com.elasticcommerceengine.search.adapters.out.metrics;

import com.elasticcommerceengine.search.application.port.out.SearchMetricsPort;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;

public final class MicrometerSearchMetricsAdapter implements SearchMetricsPort {

    private static final String REQUESTS = "search_requests_total";
    private static final String ZERO_RESULTS = "search_zero_results_total";
    private static final String LATENCY = "search_latency";
    private static final String CACHE_HITS = "search_cache_hits_total";
    private static final String CACHE_MISSES = "search_cache_misses_total";
    private static final String OUTCOME = "outcome";

    private final MeterRegistry registry;

    public MicrometerSearchMetricsAdapter(MeterRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void recordSuccess(Duration latency, boolean zeroResults) {
        registry.counter(REQUESTS, OUTCOME, "success").increment();
        registry.timer(LATENCY, OUTCOME, "success").record(latency);
        if (zeroResults) {
            registry.counter(ZERO_RESULTS).increment();
        }
    }

    @Override
    public void recordFailure(Duration latency) {
        registry.counter(REQUESTS, OUTCOME, "failure").increment();
        registry.timer(LATENCY, OUTCOME, "failure").record(latency);
    }

    @Override
    public void recordCacheHit() {
        registry.counter(CACHE_HITS).increment();
    }

    @Override
    public void recordCacheMiss() {
        registry.counter(CACHE_MISSES).increment();
    }
}
