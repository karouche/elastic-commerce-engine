package com.elasticcommerceengine.configuration;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.elasticcommerceengine.autocomplete.adapters.out.elasticsearch.ElasticsearchAutocompleteAdapter;
import com.elasticcommerceengine.autocomplete.adapters.out.metrics.MicrometerAutocompleteMetricsAdapter;
import com.elasticcommerceengine.autocomplete.application.port.in.FindSuggestionsUseCase;
import com.elasticcommerceengine.autocomplete.application.port.out.AutocompleteMetricsPort;
import com.elasticcommerceengine.autocomplete.application.port.out.AutocompletePort;
import com.elasticcommerceengine.autocomplete.application.usecase.AutocompleteService;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class AutocompleteFeatureConfiguration {

    @Bean
    AutocompletePort autocompletePort(ElasticsearchClient client, ElasticsearchProperties properties) {
        return new ElasticsearchAutocompleteAdapter(client, properties.indexName());
    }

    @Bean
    AutocompleteMetricsPort autocompleteMetricsPort(MeterRegistry registry) {
        return new MicrometerAutocompleteMetricsAdapter(registry);
    }

    @Bean
    FindSuggestionsUseCase findSuggestionsUseCase(AutocompletePort autocompletePort,
                                                  AutocompleteMetricsPort autocompleteMetricsPort) {
        return new AutocompleteService(autocompletePort, autocompleteMetricsPort);
    }
}
