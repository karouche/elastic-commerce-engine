package com.elasticcommerceengine.search.adapters.out.elasticsearch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.elasticcommerceengine.search.domain.InvalidSearchQueryException;
import com.elasticcommerceengine.search.domain.MerchandisingRules;
import com.elasticcommerceengine.search.domain.ProductId;
import com.elasticcommerceengine.search.domain.SearchQuery;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ElasticsearchProductSearchAdapterTest {

    private final ElasticsearchProductSearchAdapter adapter = new ElasticsearchProductSearchAdapter(null, "products");

    @Test
    void buildsPagedRequestWithFacetFiltersAndAggregations() {
        SearchQuery query = new SearchQuery("runner", 2, 10, Map.of("brand", List.of("Acme", "Zenith")));

        var request = adapter.buildRequest(query, MerchandisingRules.NONE);

        assertThat(request.index()).containsExactly("products");
        assertThat(request.from()).isEqualTo(10);
        assertThat(request.size()).isEqualTo(10);
        assertThat(request.aggregations()).containsKeys("brand", "category", "price", "availability");
        assertThat(request.query().bool().filter()).hasSize(1);
    }

    @Test
    void pinsAndHidesProductsWhenMerchandisingRulesApply() {
        SearchQuery query = new SearchQuery("runner", 1, 20, Map.of());
        MerchandisingRules rules = new MerchandisingRules(
                List.of(new ProductId("p-9")), Map.of(), Set.of(new ProductId("p-4")));

        var request = adapter.buildRequest(query, rules);

        assertThat(request.query().pinned()).isNotNull();
        assertThat(request.query().pinned().ids()).containsExactly("p-9");
        assertThat(request.query().pinned().organic().bool().mustNot()).hasSize(1);
    }

    @Test
    void rejectsFacetFilterOnUnsupportedField() {
        SearchQuery query = new SearchQuery("runner", 1, 20, Map.of("price", List.of("10")));

        assertThatThrownBy(() -> adapter.buildRequest(query, MerchandisingRules.NONE))
                .isInstanceOf(InvalidSearchQueryException.class);
    }
}
