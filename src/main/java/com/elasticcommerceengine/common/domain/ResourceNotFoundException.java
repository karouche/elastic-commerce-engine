package com.elasticcommerceengine.common.domain;

public final class ResourceNotFoundException extends DomainException {

    public ResourceNotFoundException(String messageKey, Object... arguments) {
        super(messageKey, arguments);
    }
}
