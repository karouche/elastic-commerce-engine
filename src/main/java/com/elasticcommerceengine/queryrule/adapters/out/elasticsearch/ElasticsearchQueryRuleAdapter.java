package com.elasticcommerceengine.queryrule.adapters.out.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.elasticcommerceengine.queryrule.application.port.out.QueryRulePort;
import com.elasticcommerceengine.queryrule.domain.BoostProduct;
import com.elasticcommerceengine.queryrule.domain.HideProduct;
import com.elasticcommerceengine.queryrule.domain.PinProduct;
import com.elasticcommerceengine.queryrule.domain.QueryRule;
import com.elasticcommerceengine.queryrule.domain.QueryRuleId;
import com.elasticcommerceengine.queryrule.domain.RuleAction;
import com.elasticcommerceengine.search.domain.ProductId;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public final class ElasticsearchQueryRuleAdapter implements QueryRulePort {

    private static final int MAX_RULES = 1000;
    private static final String BOOST = "boost";
    private static final String PIN = "pin";
    private static final String HIDE = "hide";

    private final ElasticsearchClient client;
    private final String indexName;

    public ElasticsearchQueryRuleAdapter(ElasticsearchClient client, String indexName) {
        this.client = client;
        this.indexName = indexName;
    }

    @Override
    public QueryRule save(QueryRule rule) {
        QueryRuleDocument document = toDocument(rule);
        try {
            client.index(i -> i.index(indexName).id(rule.id().value()).document(document));
        } catch (IOException e) {
            throw new IllegalStateException("Saving query rule to Elasticsearch failed", e);
        }
        return rule;
    }

    @Override
    public Optional<QueryRule> findById(QueryRuleId id) {
        try {
            var response = client.get(g -> g.index(indexName).id(id.value()), QueryRuleDocument.class);
            if (!response.found()) {
                return Optional.empty();
            }
            return Optional.of(toDomain(response.id(), response.source()));
        } catch (IOException e) {
            throw new IllegalStateException("Reading query rule from Elasticsearch failed", e);
        }
    }

    @Override
    public List<QueryRule> findAll() {
        try {
            var response = client.search(s -> s.index(indexName).size(MAX_RULES).query(q -> q.matchAll(m -> m)),
                    QueryRuleDocument.class);
            return response.hits().hits().stream()
                    .map(hit -> toDomain(hit.id(), hit.source()))
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Listing query rules from Elasticsearch failed", e);
        }
    }

    @Override
    public List<QueryRule> findByQuery(String query) {
        try {
            var response = client.search(s -> s.index(indexName).size(MAX_RULES)
                    .query(q -> q.term(t -> t.field("query").value(QueryRule.normalize(query)))),
                    QueryRuleDocument.class);
            return response.hits().hits().stream()
                    .map(hit -> toDomain(hit.id(), hit.source()))
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Looking up query rules from Elasticsearch failed", e);
        }
    }

    @Override
    public void delete(QueryRuleId id) {
        try {
            client.delete(d -> d.index(indexName).id(id.value()));
        } catch (IOException e) {
            throw new IllegalStateException("Deleting query rule from Elasticsearch failed", e);
        }
    }

    private static QueryRuleDocument toDocument(QueryRule rule) {
        return switch (rule.action()) {
            case BoostProduct(ProductId productId, int boost) -> new QueryRuleDocument(rule.query(), BOOST,
                    productId.value(), boost);
            case PinProduct(ProductId productId) -> new QueryRuleDocument(rule.query(), PIN, productId.value(), null);
            case HideProduct(ProductId productId) -> new QueryRuleDocument(rule.query(), HIDE, productId.value(), null);
        };
    }

    private static QueryRule toDomain(String id, QueryRuleDocument document) {
        ProductId productId = new ProductId(document.productId());
        RuleAction action = switch (document.type()) {
            case BOOST -> new BoostProduct(productId, document.boost());
            case PIN -> new PinProduct(productId);
            case HIDE -> new HideProduct(productId);
            default -> throw new IllegalStateException("Unknown query rule type: " + document.type());
        };
        return new QueryRule(new QueryRuleId(id), document.query(), action);
    }

    private record QueryRuleDocument(String query, String type, String productId, Integer boost) {
    }
}
