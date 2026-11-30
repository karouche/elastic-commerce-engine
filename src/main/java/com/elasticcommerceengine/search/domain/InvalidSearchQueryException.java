package com.elasticcommerceengine.search.domain;

import com.elasticcommerceengine.common.domain.DomainException;

public final class InvalidSearchQueryException extends DomainException {

    public InvalidSearchQueryException(String messageKey, Object... arguments) {
        super(messageKey, arguments);
    }
}
