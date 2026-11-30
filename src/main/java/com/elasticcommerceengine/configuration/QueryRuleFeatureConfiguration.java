package com.elasticcommerceengine.configuration;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.elasticcommerceengine.queryrule.adapters.out.elasticsearch.ElasticsearchQueryRuleAdapter;
import com.elasticcommerceengine.queryrule.adapters.out.merchandising.QueryRuleMerchandisingAdapter;
import com.elasticcommerceengine.queryrule.adapters.out.metrics.MicrometerQueryRuleMetricsAdapter;
import com.elasticcommerceengine.queryrule.application.port.in.UpdateQueryRuleUseCase;
import com.elasticcommerceengine.queryrule.application.port.out.QueryRuleMetricsPort;
import com.elasticcommerceengine.queryrule.application.port.out.QueryRulePort;
import com.elasticcommerceengine.queryrule.application.usecase.QueryRuleService;
import com.elasticcommerceengine.queryrule.application.usecase.UpdateQueryRuleService;
import com.elasticcommerceengine.search.application.port.out.MerchandisingRulesPort;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class QueryRuleFeatureConfiguration {

    @Bean
    QueryRulePort queryRulePort(ElasticsearchClient client, ElasticsearchProperties properties) {
        return new ElasticsearchQueryRuleAdapter(client, properties.queryRuleIndexName());
    }

    @Bean
    QueryRuleMetricsPort queryRuleMetricsPort(MeterRegistry registry) {
        return new MicrometerQueryRuleMetricsAdapter(registry);
    }

    @Bean
    QueryRuleService queryRuleService(QueryRulePort rulePort, QueryRuleMetricsPort metricsPort) {
        return new QueryRuleService(rulePort, metricsPort);
    }

    @Bean
    UpdateQueryRuleUseCase updateQueryRuleUseCase(QueryRulePort rulePort, QueryRuleMetricsPort metricsPort) {
        return new UpdateQueryRuleService(rulePort, metricsPort);
    }

    @Bean
    MerchandisingRulesPort merchandisingRulesPort(QueryRulePort rulePort) {
        return new QueryRuleMerchandisingAdapter(rulePort);
    }
}
