package com.elasticcommerceengine.autocomplete.application.usecase;

import com.elasticcommerceengine.autocomplete.application.port.in.FindSuggestionsUseCase;
import com.elasticcommerceengine.autocomplete.application.port.out.AutocompleteMetricsPort;
import com.elasticcommerceengine.autocomplete.application.port.out.AutocompletePort;
import com.elasticcommerceengine.autocomplete.domain.AutocompleteResult;
import com.elasticcommerceengine.autocomplete.domain.InvalidAutocompleteQueryException;
import java.time.Duration;

public final class AutocompleteService implements FindSuggestionsUseCase {

    private final AutocompletePort autocompletePort;
    private final AutocompleteMetricsPort metricsPort;

    public AutocompleteService(AutocompletePort autocompletePort, AutocompleteMetricsPort metricsPort) {
        this.autocompletePort = autocompletePort;
        this.metricsPort = metricsPort;
    }

    @Override
    public AutocompleteResult execute(String query) {
        if (query == null || query.isBlank()) {
            throw new InvalidAutocompleteQueryException("autocomplete.query.blank");
        }
        long start = System.nanoTime();
        AutocompleteResult result = autocompletePort.suggest(query.strip());
        metricsPort.recordRequest(Duration.ofNanos(System.nanoTime() - start), result.isEmpty());
        return result;
    }
}
