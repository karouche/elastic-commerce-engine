package com.elasticcommerceengine.autocomplete.adapters.out.metrics;

import com.elasticcommerceengine.autocomplete.application.port.out.AutocompleteMetricsPort;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;

public final class MicrometerAutocompleteMetricsAdapter implements AutocompleteMetricsPort {

    private static final String REQUESTS = "autocomplete_requests_total";
    private static final String OUTCOME = "outcome";

    private final MeterRegistry registry;

    public MicrometerAutocompleteMetricsAdapter(MeterRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void recordRequest(Duration latency, boolean empty) {
        registry.counter(REQUESTS, OUTCOME, empty ? "empty" : "suggestions").increment();
    }
}
