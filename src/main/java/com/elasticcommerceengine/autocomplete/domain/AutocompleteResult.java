package com.elasticcommerceengine.autocomplete.domain;

import java.util.List;

public record AutocompleteResult(
        List<AutocompleteSuggestion> suggestions
) {

    public AutocompleteResult {
        suggestions = List.copyOf(suggestions);
    }

    public boolean isEmpty() {
        return suggestions.isEmpty();
    }
}
