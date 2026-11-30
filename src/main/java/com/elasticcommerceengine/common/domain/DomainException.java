package com.elasticcommerceengine.common.domain;

/**
 * Base type for violations of business rules detected inside the domain or application layers.
 * The message is a key resolved to localized text by the web layer, with {@link #arguments()} as its
 * placeholder values.
 */
public abstract class DomainException extends RuntimeException {

    private final String messageKey;
    private final transient Object[] arguments;

    protected DomainException(String messageKey, Object... arguments) {
        super(messageKey);
        this.messageKey = messageKey;
        this.arguments = arguments == null ? new Object[0] : arguments.clone();
    }

    public String messageKey() {
        return messageKey;
    }

    public Object[] arguments() {
        return arguments.clone();
    }
}
