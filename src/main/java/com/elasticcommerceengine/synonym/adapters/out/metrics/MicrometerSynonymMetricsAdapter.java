package com.elasticcommerceengine.synonym.adapters.out.metrics;

import com.elasticcommerceengine.synonym.application.port.out.SynonymMetricsPort;
import io.micrometer.core.instrument.MeterRegistry;

public final class MicrometerSynonymMetricsAdapter implements SynonymMetricsPort {

    private final MeterRegistry registry;

    public MicrometerSynonymMetricsAdapter(MeterRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void recordUpdate(String operation) {
        registry.counter("synonym_updates_total", "operation", operation).increment();
    }
}
