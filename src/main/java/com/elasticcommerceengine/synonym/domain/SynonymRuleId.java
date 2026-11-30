package com.elasticcommerceengine.synonym.domain;

public record SynonymRuleId(String value) {

    public SynonymRuleId {
        if (value == null || value.isBlank()) {
            throw new InvalidSynonymRuleException("synonym.id.blank");
        }
    }
}
