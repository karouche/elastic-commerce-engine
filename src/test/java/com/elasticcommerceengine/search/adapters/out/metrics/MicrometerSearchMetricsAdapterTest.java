package com.elasticcommerceengine.search.adapters.out.metrics;

import static org.assertj.core.api.Assertions.assertThat;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class MicrometerSearchMetricsAdapterTest {

    private final SimpleMeterRegistry registry = new SimpleMeterRegistry();
    private final MicrometerSearchMetricsAdapter adapter = new MicrometerSearchMetricsAdapter(registry);

    @Test
    void countsZeroResultSearchesSeparatelyFromSuccessfulRequests() {
        adapter.recordSuccess(Duration.ofMillis(12), true);
        adapter.recordSuccess(Duration.ofMillis(8), false);

        assertThat(registry.get("search_requests_total").tag("outcome", "success").counter().count()).isEqualTo(2.0);
        assertThat(registry.get("search_zero_results_total").counter().count()).isEqualTo(1.0);
    }

    @Test
    void recordsFailuresWithFailureOutcome() {
        adapter.recordFailure(Duration.ofMillis(30));

        assertThat(registry.get("search_requests_total").tag("outcome", "failure").counter().count()).isEqualTo(1.0);
        assertThat(registry.get("search_latency").tag("outcome", "failure").timer().count()).isEqualTo(1L);
    }
}
