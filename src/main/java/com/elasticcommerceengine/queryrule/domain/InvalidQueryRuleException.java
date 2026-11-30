package com.elasticcommerceengine.queryrule.domain;

import com.elasticcommerceengine.common.domain.DomainException;

public final class InvalidQueryRuleException extends DomainException {

    public InvalidQueryRuleException(String messageKey, Object... arguments) {
        super(messageKey, arguments);
    }
}
