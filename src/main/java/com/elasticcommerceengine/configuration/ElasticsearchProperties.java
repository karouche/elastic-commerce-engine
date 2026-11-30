package com.elasticcommerceengine.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "elastic-commerce.elasticsearch")
public record ElasticsearchProperties(
        String uri,
        String indexName,
        @DefaultValue("query-rules") String queryRuleIndexName) {
}
