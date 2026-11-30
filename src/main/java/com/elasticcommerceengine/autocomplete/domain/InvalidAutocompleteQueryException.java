package com.elasticcommerceengine.autocomplete.domain;

import com.elasticcommerceengine.common.domain.DomainException;

public final class InvalidAutocompleteQueryException extends DomainException {

    public InvalidAutocompleteQueryException(String messageKey, Object... arguments) {
        super(messageKey, arguments);
    }
}
