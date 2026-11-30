package com.elasticcommerceengine.autocomplete.domain;

import java.util.List;

public record AutocompleteSuggestion(
        String value,
        long popularity
) {
}
