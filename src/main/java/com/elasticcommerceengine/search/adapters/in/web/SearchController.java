package com.elasticcommerceengine.search.adapters.in.web;

import com.elasticcommerceengine.common.domain.Language;
import com.elasticcommerceengine.search.application.port.in.SearchProductsUseCase;
import com.elasticcommerceengine.search.domain.PriceRange;
import com.elasticcommerceengine.search.domain.SearchQuery;
import com.elasticcommerceengine.search.domain.SearchResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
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
            @Parameter(description = "Text to search for", example = "running shoes")
            @RequestParam(name = "q", required = false) String term,
            @Parameter(description = "One-based page number", example = "1")
            @RequestParam(name = "page", defaultValue = "1") int page,
            @Parameter(description = "Maximum number of products to return", example = "20")
            @RequestParam(name = "size", defaultValue = "20") int size,
            @Parameter(description = "Filter by one or more brands", example = "Acme")
            @RequestParam(name = "brand", required = false) List<String> brands,
            @Parameter(description = "Filter by one or more categories", example = "footwear")
            @RequestParam(name = "category", required = false) List<String> categories,
            @Parameter(description = "Minimum product price, inclusive", example = "20.00")
            @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
            @Parameter(description = "Maximum product price, inclusive", example = "100.00")
            @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
            @Parameter(description = "When true, only return available products", example = "true")
            @RequestParam(name = "available", defaultValue = "false") boolean available,
            @Parameter(name = "Accept-Language", in = ParameterIn.HEADER,
                    description = "Search language; French is selected for fr, all other values use English",
                    example = "en")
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
