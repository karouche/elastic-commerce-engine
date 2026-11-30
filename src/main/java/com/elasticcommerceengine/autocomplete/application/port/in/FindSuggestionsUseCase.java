package com.elasticcommerceengine.autocomplete.application.port.in;

import com.elasticcommerceengine.autocomplete.domain.AutocompleteResult;

public interface FindSuggestionsUseCase {

    AutocompleteResult execute(String query);

}
