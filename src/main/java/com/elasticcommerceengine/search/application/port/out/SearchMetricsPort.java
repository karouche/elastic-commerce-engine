package com.elasticcommerceengine.search.application.port.out;

import java.time.Duration;

public interface SearchMetricsPort {

    void recordSuccess(Duration latency, boolean zeroResults);

    void recordFailure(Duration latency);

    void recordCacheHit();

    void recordCacheMiss();
}
