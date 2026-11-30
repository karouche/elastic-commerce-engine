package com.elasticcommerceengine.synonym.domain;

import com.elasticcommerceengine.common.domain.DomainException;

public final class InvalidSynonymRuleException extends DomainException {

    public InvalidSynonymRuleException(String messageKey, Object... arguments) {
        super(messageKey, arguments);
    }
}
