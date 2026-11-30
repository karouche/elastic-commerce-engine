package com.elasticcommerceengine.synonym.adapters.out.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.elasticcommerceengine.synonym.application.port.out.SynonymAnalyzerPort;
import java.io.IOException;

public final class ElasticsearchSynonymAnalyzerAdapter implements SynonymAnalyzerPort {

    private final ElasticsearchClient client;
    private final String indexName;

    public ElasticsearchSynonymAnalyzerAdapter(ElasticsearchClient client, String indexName) {
        this.client = client;
        this.indexName = indexName;
    }

    @Override
    public void reload() {
        try {
            client.indices().reloadSearchAnalyzers(r -> r.index(indexName));
        } catch (IOException e) {
            throw new IllegalStateException("Reloading search analyzers failed for index " + indexName, e);
        }
    }
}
