package com.elasticcommerceengine.autocomplete.application.port.out;

import com.elasticcommerceengine.autocomplete.domain.AutocompleteResult;

public interface AutocompletePort {

    AutocompleteResult suggest(String partialQuery);

}
