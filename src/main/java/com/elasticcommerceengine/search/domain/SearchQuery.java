package com.elasticcommerceengine.search.domain;

import com.elasticcommerceengine.common.domain.Language;
import java.util.List;
import java.util.Map;

/**
 * A customer's search request expressed in business terms.
 *
 * @param term          free text typed by the customer, never blank
 * @param page          1-based page number
 * @param pageSize      number of products per page, between 1 and {@link #MAX_PAGE_SIZE}
 * @param facetFilters  selected facet values keyed by facet name (for example {@code brand})
 * @param priceRange    optional price filter, {@code null} when no price filter is applied
 * @param availableOnly whether only products in stock are returned
 * @param language      language of the term, selecting the synonym analyzer; defaults to {@link Language#EN}
 */
public record SearchQuery(
        String term,
        int page,
        int pageSize,
        Map<String, List<String>> facetFilters,
        PriceRange priceRange,
        boolean availableOnly,
        Language language
) {

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    public SearchQuery(String term, int page, int pageSize, Map<String, List<String>> facetFilters) {
        this(term, page, pageSize, facetFilters, null, false, Language.EN);
    }

    public SearchQuery(String term, int page, int pageSize, Map<String, List<String>> facetFilters,
                       PriceRange priceRange, boolean availableOnly) {
        this(term, page, pageSize, facetFilters, priceRange, availableOnly, Language.EN);
    }

    public SearchQuery {
        if (term == null || term.isBlank()) {
            throw new InvalidSearchQueryException("search.term.blank");
        }
        if (page < 1) {
            throw new InvalidSearchQueryException("search.page.invalid");
        }
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new InvalidSearchQueryException("search.pageSize.invalid", MAX_PAGE_SIZE);
        }
        term = term.trim();
        facetFilters = facetFilters == null ? Map.of() : Map.copyOf(facetFilters);
        language = language == null ? Language.EN : language;
    }

    public int offset() {
        return (page - 1) * pageSize;
    }
}
