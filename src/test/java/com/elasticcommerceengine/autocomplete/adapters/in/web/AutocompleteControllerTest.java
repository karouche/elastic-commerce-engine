package com.elasticcommerceengine.autocomplete.adapters.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.elasticcommerceengine.autocomplete.application.port.in.FindSuggestionsUseCase;
import com.elasticcommerceengine.common.adapters.in.web.LocalizedProblemFactory;
import com.elasticcommerceengine.autocomplete.domain.AutocompleteResult;
import com.elasticcommerceengine.autocomplete.domain.AutocompleteSuggestion;
import com.elasticcommerceengine.autocomplete.domain.InvalidAutocompleteQueryException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AutocompleteController.class)
@Import(LocalizedProblemFactory.class)
class AutocompleteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FindSuggestionsUseCase findSuggestions;

    @Test
    void returnsSuggestionsAsJson() throws Exception {
        when(findSuggestions.execute(any())).thenReturn(new AutocompleteResult(
                List.of(new AutocompleteSuggestion("Trail Runner", 4))));

        mockMvc.perform(get("/autocomplete").param("q", "tra"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions[0].value").value("Trail Runner"))
                .andExpect(jsonPath("$.suggestions[0].popularity").value(4));
    }

    @Test
    void returnsBadRequestWhenQueryIsBlank() throws Exception {
        when(findSuggestions.execute(any()))
                .thenThrow(new InvalidAutocompleteQueryException("Autocomplete query must not be blank"));

        mockMvc.perform(get("/autocomplete").param("q", " "))
                .andExpect(status().isBadRequest());
    }
}
