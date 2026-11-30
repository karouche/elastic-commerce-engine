package com.elasticcommerceengine.search.adapters.out.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.AggregationRange;
import co.elastic.clients.elasticsearch._types.aggregations.LongTermsBucket;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.NumberRangeQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.elasticcommerceengine.search.application.port.out.ProductSearchPort;
import com.elasticcommerceengine.search.domain.Facet;
import com.elasticcommerceengine.search.domain.FacetValue;
import com.elasticcommerceengine.search.domain.InvalidSearchQueryException;
import com.elasticcommerceengine.search.domain.MerchandisingRules;
import com.elasticcommerceengine.search.domain.PriceRange;
import com.elasticcommerceengine.search.domain.Product;
import com.elasticcommerceengine.search.domain.ProductId;
import com.elasticcommerceengine.search.domain.SearchQuery;
import com.elasticcommerceengine.search.domain.SearchResult;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public final class ElasticsearchProductSearchAdapter implements ProductSearchPort {

    private static final int FACET_BUCKET_SIZE = 20;
    private static final Map<String, String> FILTERABLE_FIELDS = Map.of(
            "brand", "brand",
            "category", "category");
    private static final List<AggregationRange> PRICE_RANGES = List.of(
            AggregationRange.of(r -> r.key("under-25").to(25d)),
            AggregationRange.of(r -> r.key("25-50").from(25d).to(50d)),
            AggregationRange.of(r -> r.key("50-100").from(50d).to(100d)),
            AggregationRange.of(r -> r.key("100-and-over").from(100d)));

    private final ElasticsearchClient client;
    private final String indexName;

    public ElasticsearchProductSearchAdapter(ElasticsearchClient client, String indexName) {
        this.client = client;
        this.indexName = indexName;
    }

    @Override
    public SearchResult search(SearchQuery query, MerchandisingRules rules) {
        SearchRequest request = buildRequest(query, rules);
        try {
            SearchResponse<ProductDocument> response = client.search(request, ProductDocument.class);
            return toSearchResult(query, response);
        } catch (IOException e) {
            throw new IllegalStateException("Product search against Elasticsearch failed", e);
        }
    }

    SearchRequest buildRequest(SearchQuery query, MerchandisingRules rules) {
        Query organic = Query.of(q -> q.bool(buildBoolQuery(query, rules)));
        Query root = rules.pinned().isEmpty()
                ? organic
                : Query.of(q -> q.pinned(p -> p
                        .ids(rules.pinned().stream().map(ProductId::value).toList())
                        .organic(organic)));
        return SearchRequest.of(s -> s
                .index(indexName)
                .from(query.offset())
                .size(query.pageSize())
                .trackTotalHits(t -> t.enabled(true))
                .query(root)
                .aggregations("brand", a -> a.terms(t -> t.field("brand").size(FACET_BUCKET_SIZE)))
                .aggregations("category", a -> a.terms(t -> t.field("category").size(FACET_BUCKET_SIZE)))
                .aggregations("price", a -> a.range(r -> r.field("price").ranges(PRICE_RANGES)))
                .aggregations("availability", a -> a.terms(t -> t.field("available"))));
    }

    private BoolQuery buildBoolQuery(SearchQuery query, MerchandisingRules rules) {
        BoolQuery.Builder bool = new BoolQuery.Builder()
                .must(m -> m.multiMatch(mm -> mm
                        .query(query.term())
                        .fields("title^3", "brand^2", "category", "description", "attributes")
                        .fuzziness("AUTO")
                        .analyzer("search_synonym_analyzer_" + query.language().code())));
        query.facetFilters().forEach((facet, values) -> {
            String field = fieldFor(facet);
            bool.filter(f -> f.terms(t -> t.field(field)
                    .terms(tt -> tt.value(values.stream().map(FieldValue::of).toList()))));
        });
        PriceRange priceRange = query.priceRange();
        if (priceRange != null) {
            bool.filter(f -> f.range(r -> r.number(priceRangeQuery(priceRange))));
        }
        if (query.availableOnly()) {
            bool.filter(f -> f.term(t -> t.field("available").value(FieldValue.of(true))));
        }
        if (!rules.hidden().isEmpty()) {
            bool.mustNot(m -> m.ids(i -> i.values(productIds(rules.hidden()))));
        }
        rules.boosts().forEach((productId, boost) -> bool.should(s -> s.ids(i -> i
                .values(productId.value())
                .boost(boost.floatValue()))));
        return bool.build();
    }

    private static NumberRangeQuery priceRangeQuery(PriceRange priceRange) {
        NumberRangeQuery.Builder range = new NumberRangeQuery.Builder().field("price");
        if (priceRange.min() != null) {
            range.gte(priceRange.min().doubleValue());
        }
        if (priceRange.max() != null) {
            range.lte(priceRange.max().doubleValue());
        }
        return range.build();
    }

    private static List<String> productIds(Collection<ProductId> ids) {
        return ids.stream().map(ProductId::value).toList();
    }

    private static String fieldFor(String facet) {
        String field = FILTERABLE_FIELDS.get(facet);
        if (field == null) {
            throw new InvalidSearchQueryException("search.facet.unsupported", facet);
        }
        return field;
    }

    private static SearchResult toSearchResult(SearchQuery query, SearchResponse<ProductDocument> response) {
        List<Product> products = new ArrayList<>();
        for (Hit<ProductDocument> hit : response.hits().hits()) {
            if (hit.source() != null) {
                products.add(hit.source().toDomain());
            }
        }
        long total = response.hits().total() == null ? 0L : response.hits().total().value();
        Map<String, Aggregate> aggregations = response.aggregations();
        List<Facet> facets = List.of(
                toTermsFacet("brand", aggregations.get("brand")),
                toTermsFacet("category", aggregations.get("category")),
                toPriceFacet(aggregations.get("price")),
                toAvailabilityFacet(aggregations.get("availability")));
        return new SearchResult(products, total, query.page(), query.pageSize(), facets);
    }

    private static Facet toTermsFacet(String name, Aggregate aggregate) {
        List<FacetValue> values = aggregate.sterms().buckets().array().stream()
                .map(bucket -> new FacetValue(bucket.key().stringValue(), bucket.docCount()))
                .toList();
        return new Facet(name, values);
    }

    private static Facet toPriceFacet(Aggregate aggregate) {
        List<FacetValue> values = aggregate.range().buckets().array().stream()
                .map(bucket -> new FacetValue(bucket.key(), bucket.docCount()))
                .toList();
        return new Facet("price", values);
    }

    private static Facet toAvailabilityFacet(Aggregate aggregate) {
        List<FacetValue> values = aggregate.lterms().buckets().array().stream()
                .map(ElasticsearchProductSearchAdapter::toAvailabilityValue)
                .toList();
        return new Facet("availability", values);
    }

    private static FacetValue toAvailabilityValue(LongTermsBucket bucket) {
        String label = "true".equals(bucket.keyAsString()) ? "in-stock" : "out-of-stock";
        return new FacetValue(label, bucket.docCount());
    }

    record ProductDocument(String id, String title, String brand, String category,
                           BigDecimal price, boolean available) {

        Product toDomain() {
            return new Product(new ProductId(id), title, brand, category, price, available);
        }
    }
}
