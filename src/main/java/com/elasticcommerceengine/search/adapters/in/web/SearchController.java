package com.elasticcommerceengine.search.adapters.in.web;

import com.elasticcommerceengine.common.domain.Language;
import com.elasticcommerceengine.search.application.port.in.SearchProductsUseCase;
import com.elasticcommerceengine.search.domain.PriceRange;
import com.elasticcommerceengine.search.domain.SearchQuery;
import com.elasticcommerceengine.search.domain.SearchResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/products")
@Tag(name = "Search", description = "Product search and faceted navigation")
class SearchController {

    private final SearchProductsUseCase searchProducts;

    SearchController(SearchProductsUseCase searchProducts) {
        this.searchProducts = searchProducts;
    }

    @GetMapping("/search")
    @Operation(summary = "Search products by text with optional facet, price and availability filters, and pagination")
    ProductSearchResponse search(
            @RequestParam(name = "q", required = false) String term,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestParam(name = "brand", required = false) List<String> brands,
            @RequestParam(name = "category", required = false) List<String> categories,
            @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(name = "available", defaultValue = "false") boolean available,
            Locale locale
    ) {
        final Map<String, List<String>> facetFilters = facetFilters(brands, categories);
        final PriceRange priceRange = (minPrice == null && maxPrice == null)
                ? null
                : new PriceRange(minPrice, maxPrice);
        SearchQuery query = new SearchQuery(term, page, size, facetFilters, priceRange, available,
                Language.fromLocale(locale));
        SearchResult result = searchProducts.searchProducts(query);
        return ProductSearchResponse.from(result);
    }

    private static Map<String, List<String>> facetFilters(List<String> brands, List<String> categories) {
        Map<String, List<String>> filters = new HashMap<>();
        if (brands != null && !brands.isEmpty()) {
            filters.put("brand", brands);
        }
        if (categories != null && !categories.isEmpty()) {
            filters.put("category", categories);
        }
        return filters;
    }
}
