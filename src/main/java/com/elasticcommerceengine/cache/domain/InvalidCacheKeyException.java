package com.elasticcommerceengine.cache.domain;

import com.elasticcommerceengine.common.domain.DomainException;

public final class InvalidCacheKeyException extends DomainException {

    public InvalidCacheKeyException(String messageKey, Object... arguments) {
        super(messageKey, arguments);
    }
}
