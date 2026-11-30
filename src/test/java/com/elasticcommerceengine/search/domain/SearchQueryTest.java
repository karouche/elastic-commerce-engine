package com.elasticcommerceengine.search.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SearchQueryTest {

    @Test
    void trimsTheSearchTermAndComputesOffset() {
        SearchQuery query = new SearchQuery("  running shoes ", 3, 20, null);

        assertThat(query.term()).isEqualTo("running shoes");
        assertThat(query.offset()).isEqualTo(40);
        assertThat(query.facetFilters()).isEmpty();
    }

    @Test
    void rejectsBlankSearchTerm() {
        assertThatThrownBy(() -> new SearchQuery("   ", 1, 20, Map.of()))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void rejectsPageBelowOne() {
        assertThatThrownBy(() -> new SearchQuery("shoes", 0, 20, Map.of()))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void rejectsPageSizeOutsideAllowedRange() {
        assertThatThrownBy(() -> new SearchQuery("shoes", 1, 0, Map.of()))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> new SearchQuery("shoes", 1, SearchQuery.MAX_PAGE_SIZE + 1, Map.of()))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void copiesFacetFiltersDefensively() {
        Map<String, List<String>> mutable = new java.util.HashMap<>();
        mutable.put("brand", List.of("Acme"));

        SearchQuery query = new SearchQuery("shoes", 1, 20, mutable);
        mutable.put("category", List.of("Shoes"));

        assertThat(query.facetFilters()).containsOnlyKeys("brand");
    }

    @Test
    void priceRangeAcceptsOpenAndEqualBoundsButRejectsInvalidRanges() {
        assertThat(new PriceRange(BigDecimal.ZERO, null).min()).isEqualTo(BigDecimal.ZERO);
        assertThat(new PriceRange(null, BigDecimal.TEN).max()).isEqualTo(BigDecimal.TEN);
        assertThat(new PriceRange(BigDecimal.TEN, BigDecimal.TEN).max()).isEqualTo(BigDecimal.TEN);
        assertThatThrownBy(() -> new PriceRange(null, null))
                .isInstanceOf(InvalidSearchQueryException.class).hasMessage("search.price.missing");
        assertThatThrownBy(() -> new PriceRange(BigDecimal.valueOf(-1), null))
                .isInstanceOf(InvalidSearchQueryException.class).hasMessage("search.price.negative");
        assertThatThrownBy(() -> new PriceRange(BigDecimal.TEN, BigDecimal.ZERO))
                .isInstanceOf(InvalidSearchQueryException.class).hasMessage("search.price.order");
    }
}
