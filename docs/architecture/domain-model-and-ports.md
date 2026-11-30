PACKAGE ROOT

com.elasticcommerceengine

========================================================
SEARCH DOMAIN
========================================================

package com.elasticcommerceengine.search.domain;

public record ProductId(String value) {
}

public record Brand(String name) {
}

public record Category(String name) {
}

public record Money(
        BigDecimal amount,
        Currency currency
) {
}

public record ProductAttribute(
        String name,
        String value
) {
}

public record Product(
        ProductId id,
        String sku,
        String title,
        String description,
        Brand brand,
        Category category,
        Money price,
        boolean available,
        List<ProductAttribute> attributes
) {
}

public record Filter(
        String name,
        String value
) {
}

public enum Sorting {

    RELEVANCE,
    PRICE_ASC,
    PRICE_DESC,
    NEWEST

}

public record SearchQuery(
        String term,
        int page,
        int pageSize,
        List<Filter> filters,
        Sorting sorting
) {
}

public record FacetValue(
        String value,
        long count
) {
}

public record Facet(
        String name,
        List<FacetValue> values
) {
}

public record SearchResult(
        List<Product> products,
        long totalHits,
        List<Facet> facets
) {
}

========================================================
SEARCH PORTS
========================================================

package com.elasticcommerceengine.search.application.port.in;

public interface SearchProductsUseCase {

    SearchResult execute(
            SearchQuery query
    );

}

package com.elasticcommerceengine.search.application.port.out;

public interface ProductSearchPort {

    SearchResult search(
            SearchQuery query
    );

}

========================================================
AUTOCOMPLETE DOMAIN
========================================================

package com.elasticcommerceengine.autocomplete.domain;

public record AutocompleteSuggestion(
        String value,
        long popularity
) {
}

public record AutocompleteResult(
        List<AutocompleteSuggestion> suggestions
) {
}

========================================================
AUTOCOMPLETE PORTS
========================================================

package com.elasticcommerceengine.autocomplete.application.port.in;

public interface FindSuggestionsUseCase {

    AutocompleteResult execute(
            String query
    );

}

package com.elasticcommerceengine.autocomplete.application.port.out;

public interface AutocompletePort {

    AutocompleteResult suggest(
            String partialQuery
    );

}

========================================================
SYNONYM DOMAIN
========================================================

package com.elasticcommerceengine.synonym.domain;

public record SynonymRuleId(
        String value
) {
}

public record SynonymRule(
        SynonymRuleId id,
        String term,
        List<String> synonyms
) {
}

========================================================
SYNONYM PORTS
========================================================

package com.elasticcommerceengine.synonym.application.port.in;

public interface CreateSynonymRuleUseCase {

    SynonymRule execute(
            SynonymRule rule
    );

}

public interface UpdateSynonymRuleUseCase {

    SynonymRule execute(
            SynonymRule rule
    );

}

public interface DeleteSynonymRuleUseCase {

    void execute(
            SynonymRuleId id
    );

}

public interface GetSynonymRulesUseCase {

    List<SynonymRule> execute();

}

package com.elasticcommerceengine.synonym.application.port.out;

public interface SynonymRulePort {

    SynonymRule save(
            SynonymRule rule
    );

    Optional<SynonymRule> findById(
            SynonymRuleId id
    );

    List<SynonymRule> findAll();

    void delete(
            SynonymRuleId id
    );

}

========================================================
QUERY RULE DOMAIN
========================================================

package com.elasticcommerceengine.queryrule.domain;

public record QueryRuleId(
        String value
) {
}

public sealed interface RuleAction
        permits BoostProduct,
                PinProduct,
                HideProduct {
}

public record BoostProduct(
        ProductId productId,
        int boost
) implements RuleAction {
}

public record PinProduct(
        ProductId productId
) implements RuleAction {
}

public record HideProduct(
        ProductId productId
) implements RuleAction {
}

public record QueryRule(
        QueryRuleId id,
        String query,
        RuleAction action
) {
}

========================================================
QUERY RULE PORTS
========================================================

package com.elasticcommerceengine.queryrule.application.port.in;

public interface CreateQueryRuleUseCase {

    QueryRule execute(
            QueryRule rule
    );

}

public interface UpdateQueryRuleUseCase {

    QueryRule execute(
            QueryRule rule
    );

}

public interface DeleteQueryRuleUseCase {

    void execute(
            QueryRuleId id
    );

}

public interface GetQueryRulesUseCase {

    List<QueryRule> execute();

}

package com.elasticcommerceengine.queryrule.application.port.out;

public interface QueryRulePort {

    QueryRule save(
            QueryRule rule
    );

    Optional<QueryRule> findById(
            QueryRuleId id
    );

    List<QueryRule> findAll();

    void delete(
            QueryRuleId id
    );

}

========================================================
CACHE DOMAIN
========================================================

package com.elasticcommerceengine.cache.domain;

public record CacheKey(
        String value
) {
}

public record CacheMessage(
        CacheKey key
) {
}

========================================================
CACHE PORTS
========================================================

package com.elasticcommerceengine.cache.application.port.in;

public interface InvalidateCacheUseCase {

    void execute(
            CacheKey key
    );

}

public interface RefreshCacheUseCase {

    void execute(
            CacheKey key
    );

}

package com.elasticcommerceengine.cache.application.port.out;

public interface CachePropagationPort {

    void propagate(
            CacheMessage message
    );

}

public interface LocalCachePort {

    void invalidate(
            CacheKey key
    );

}

========================================================
OBSERVABILITY PORTS
========================================================

package com.elasticcommerceengine.observability.application.port;

public interface SearchMetricsPort {

    void recordSearch();

    void recordZeroResult();

    void recordLatency(
            Duration duration
    );

}

========================================================
CLUSTER DISCOVERY
========================================================

package com.elasticcommerceengine.cluster.domain;

public record ClusterNode(
        String id,
        URI uri
) {
}

package com.elasticcommerceengine.cluster.application.port.out;

public interface ClusterNodePort {

    List<ClusterNode> getNodes();

}

========================================================
FUTURE VECTOR SEARCH
========================================================

package com.elasticcommerceengine.vector.domain;

public record EmbeddingVector(
        List<Float> values
) {
}

public record SemanticSearchQuery(
        String query
) {
}

========================================================
FUTURE RECOMMENDATION
========================================================

package com.elasticcommerceengine.recommendation.domain;

public record Recommendation(
        ProductId productId,
        double score
) {
}

public interface RecommendationPort {

    List<Recommendation> recommend(
            ProductId productId
    );

}