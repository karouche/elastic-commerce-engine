package com.elasticcommerceengine.configuration;

import com.elasticcommerceengine.search.adapters.out.cache.TtlSearchResultCacheAdapter;
import com.elasticcommerceengine.search.adapters.out.elasticsearch.ElasticsearchProductSearchAdapter;
import com.elasticcommerceengine.search.adapters.out.metrics.MicrometerSearchMetricsAdapter;
import com.elasticcommerceengine.search.application.port.in.SearchProductsUseCase;
import com.elasticcommerceengine.search.application.port.out.MerchandisingRulesPort;
import com.elasticcommerceengine.search.application.port.out.ProductSearchPort;
import com.elasticcommerceengine.search.application.port.out.SearchMetricsPort;
import com.elasticcommerceengine.search.application.port.out.SearchResultCachePort;
import com.elasticcommerceengine.search.application.usecase.SearchProductsService;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(SearchCacheProperties.class)
class SearchFeatureConfiguration {

    @Bean
    ProductSearchPort productSearchPort(ElasticsearchClient client, ElasticsearchProperties properties) {
        return new ElasticsearchProductSearchAdapter(client, properties.indexName());
    }

    @Bean
    SearchResultCachePort searchResultCachePort(SearchCacheProperties properties) {
        return new TtlSearchResultCacheAdapter(properties.ttl(), properties.maxEntries());
    }

    @Bean
    SearchMetricsPort searchMetricsPort(MeterRegistry registry) {
        return new MicrometerSearchMetricsAdapter(registry);
    }

    @Bean
    SearchProductsUseCase searchProductsUseCase(ProductSearchPort productSearchPort,
                                                MerchandisingRulesPort merchandisingRulesPort,
                                                SearchResultCachePort searchResultCachePort,
                                                SearchMetricsPort searchMetricsPort) {
        return new SearchProductsService(productSearchPort, merchandisingRulesPort,
                searchResultCachePort, searchMetricsPort);
    }
}
