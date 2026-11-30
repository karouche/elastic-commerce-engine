package com.elasticcommerceengine.configuration;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.elasticcommerceengine.synonym.adapters.out.elasticsearch.ElasticsearchSynonymAnalyzerAdapter;
import com.elasticcommerceengine.synonym.adapters.out.file.FileSynonymRuleAdapter;
import com.elasticcommerceengine.synonym.adapters.out.metrics.MicrometerSynonymMetricsAdapter;
import com.elasticcommerceengine.synonym.application.port.in.UpdateSynonymRuleUseCase;
import com.elasticcommerceengine.synonym.application.port.out.SynonymAnalyzerPort;
import com.elasticcommerceengine.synonym.application.port.out.SynonymMetricsPort;
import com.elasticcommerceengine.synonym.application.port.out.SynonymRulePort;
import com.elasticcommerceengine.synonym.application.usecase.SynonymRuleService;
import com.elasticcommerceengine.synonym.application.usecase.UpdateSynonymRuleService;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(SynonymProperties.class)
class SynonymFeatureConfiguration {

    @Bean
    SynonymRulePort synonymRulePort(SynonymProperties properties) {
        return new FileSynonymRuleAdapter(properties.directory());
    }

    @Bean
    SynonymAnalyzerPort synonymAnalyzerPort(ElasticsearchClient client, ElasticsearchProperties properties) {
        return new ElasticsearchSynonymAnalyzerAdapter(client, properties.indexName());
    }

    @Bean
    SynonymMetricsPort synonymMetricsPort(MeterRegistry registry) {
        return new MicrometerSynonymMetricsAdapter(registry);
    }

    @Bean
    SynonymRuleService synonymRuleService(SynonymRulePort rulePort, SynonymMetricsPort metricsPort,
            SynonymAnalyzerPort analyzerPort) {
        return new SynonymRuleService(rulePort, metricsPort, analyzerPort);
    }

    @Bean
    UpdateSynonymRuleUseCase updateSynonymRuleUseCase(SynonymRulePort rulePort, SynonymMetricsPort metricsPort,
            SynonymAnalyzerPort analyzerPort) {
        return new UpdateSynonymRuleService(rulePort, metricsPort, analyzerPort);
    }
}
