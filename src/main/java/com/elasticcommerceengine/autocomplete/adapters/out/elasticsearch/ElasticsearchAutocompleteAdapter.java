package com.elasticcommerceengine.autocomplete.adapters.out.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.elasticcommerceengine.autocomplete.application.port.out.AutocompletePort;
import com.elasticcommerceengine.autocomplete.domain.AutocompleteResult;
import com.elasticcommerceengine.autocomplete.domain.AutocompleteSuggestion;
import java.io.IOException;
import java.util.List;

public final class ElasticsearchAutocompleteAdapter implements AutocompletePort {

    private static final String FIELD = "title.keyword";
    private static final String AGGREGATION = "suggestions";
    private static final int SUGGESTION_LIMIT = 10;

    private final ElasticsearchClient client;
    private final String indexName;

    public ElasticsearchAutocompleteAdapter(ElasticsearchClient client, String indexName) {
        this.client = client;
        this.indexName = indexName;
    }

    @Override
    public AutocompleteResult suggest(String partialQuery) {
        try {
            SearchResponse<Void> response = client.search(s -> s
                    .index(indexName)
                    .size(0)
                    .query(q -> q.prefix(p -> p.field(FIELD).value(partialQuery).caseInsensitive(true)))
                    .aggregations(AGGREGATION, a -> a.terms(t -> t.field(FIELD).size(SUGGESTION_LIMIT))), Void.class);
            return toResult(response);
        } catch (IOException e) {
            throw new IllegalStateException("Autocomplete lookup against Elasticsearch failed", e);
        }
    }

    private static AutocompleteResult toResult(SearchResponse<Void> response) {
        Aggregate aggregate = response.aggregations().get(AGGREGATION);
        if (aggregate == null) {
            return new AutocompleteResult(List.of());
        }
        List<AutocompleteSuggestion> suggestions = aggregate.sterms().buckets().array().stream()
                .map(ElasticsearchAutocompleteAdapter::toSuggestion)
                .toList();
        return new AutocompleteResult(suggestions);
    }

    private static AutocompleteSuggestion toSuggestion(StringTermsBucket bucket) {
        return new AutocompleteSuggestion(bucket.key().stringValue(), bucket.docCount());
    }
}
