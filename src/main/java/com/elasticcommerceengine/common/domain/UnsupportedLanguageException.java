package com.elasticcommerceengine.common.domain;

public final class UnsupportedLanguageException extends DomainException {

    public UnsupportedLanguageException(String language) {
        super("language.unsupported", language);
    }
}
