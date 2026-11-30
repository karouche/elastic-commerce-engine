package com.elasticcommerceengine.search.adapters.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.elasticcommerceengine.common.adapters.in.web.LocalizedProblemFactory;
import com.elasticcommerceengine.search.application.port.in.SearchProductsUseCase;
import com.elasticcommerceengine.search.domain.Product;
import com.elasticcommerceengine.search.domain.ProductId;
import com.elasticcommerceengine.search.domain.SearchResult;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SearchController.class)
@Import(LocalizedProblemFactory.class)
class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SearchProductsUseCase searchProducts;

    @Test
    void returnsMatchingProductsAsJson() throws Exception {
        Product shoe = new Product(new ProductId("p-1"), "Trail Runner", "Acme", "Shoes",
                new BigDecimal("89.90"), true);
        when(searchProducts.searchProducts(any())).thenReturn(
                new SearchResult(List.of(shoe), 1, 1, 20, List.of()));

        mockMvc.perform(get("/products/search").param("q", "runner").param("brand", "Acme"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.products[0].title").value("Trail Runner"));
    }

    @Test
    void returnsEnglishProblemDetailWhenSearchTermIsBlank() throws Exception {
        mockMvc.perform(get("/products/search").param("q", "  ").header("Accept-Language", "en"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid search query"));
    }

    @Test
    void returnsFrenchProblemDetailWhenSearchTermIsBlank() throws Exception {
        mockMvc.perform(get("/products/search").param("q", "  ").header("Accept-Language", "fr"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requête de recherche invalide"));
    }
}
