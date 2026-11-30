package com.elasticcommerceengine.autocomplete.domain;

public record AutocompleteSuggestion(
        String value,
        long popularity
) {
}
