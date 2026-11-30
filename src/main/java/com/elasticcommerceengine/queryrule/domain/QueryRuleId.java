package com.elasticcommerceengine.queryrule.domain;

public record QueryRuleId(String value) {

    public QueryRuleId {
        if (value == null || value.isBlank()) {
            throw new InvalidQueryRuleException("queryRule.id.blank");
        }
    }
}
