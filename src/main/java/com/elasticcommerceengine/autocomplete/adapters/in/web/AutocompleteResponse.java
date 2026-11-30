package com.elasticcommerceengine.autocomplete.adapters.in.web;

import com.elasticcommerceengine.autocomplete.domain.AutocompleteResult;
import com.elasticcommerceengine.autocomplete.domain.AutocompleteSuggestion;
import java.util.List;

public record AutocompleteResponse(List<SuggestionResponse> suggestions) {

    static AutocompleteResponse from(AutocompleteResult result) {
        List<SuggestionResponse> suggestions = result.suggestions().stream()
                .map(SuggestionResponse::from)
                .toList();
        return new AutocompleteResponse(suggestions);
    }

    public record SuggestionResponse(String value, long popularity) {

        static SuggestionResponse from(AutocompleteSuggestion suggestion) {
            return new SuggestionResponse(suggestion.value(), suggestion.popularity());
        }
    }
}
