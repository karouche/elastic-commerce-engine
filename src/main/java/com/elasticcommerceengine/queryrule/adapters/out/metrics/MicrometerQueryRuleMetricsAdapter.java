package com.elasticcommerceengine.queryrule.adapters.out.metrics;

import com.elasticcommerceengine.queryrule.application.port.out.QueryRuleMetricsPort;
import io.micrometer.core.instrument.MeterRegistry;

public final class MicrometerQueryRuleMetricsAdapter implements QueryRuleMetricsPort {

    private final MeterRegistry registry;

    public MicrometerQueryRuleMetricsAdapter(MeterRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void recordUpdate(String operation) {
        registry.counter("query_rule_updates_total", "operation", operation).increment();
    }
}
