package com.elasticcommerceengine.autocomplete.application.port.out;

import java.time.Duration;

public interface AutocompleteMetricsPort {

    void recordRequest(Duration latency, boolean empty);

}
