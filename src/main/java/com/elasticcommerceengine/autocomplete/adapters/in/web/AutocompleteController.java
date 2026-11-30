package com.elasticcommerceengine.autocomplete.adapters.in.web;

import com.elasticcommerceengine.autocomplete.application.port.in.FindSuggestionsUseCase;
import com.elasticcommerceengine.autocomplete.domain.AutocompleteResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Autocomplete", description = "Query suggestions while typing")
class AutocompleteController {

    private final FindSuggestionsUseCase findSuggestions;

    AutocompleteController(FindSuggestionsUseCase findSuggestions) {
        this.findSuggestions = findSuggestions;
    }

    @GetMapping("/autocomplete")
    @Operation(summary = "Suggest product titles that start with the given text")
    AutocompleteResponse suggest(@RequestParam(name = "q", required = false) String query) {
        AutocompleteResult result = findSuggestions.execute(query);
        return AutocompleteResponse.from(result);
    }
}
