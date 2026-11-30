package com.elasticcommerceengine.queryrule.domain;

import java.util.Locale;

public record QueryRule(QueryRuleId id, String query, RuleAction action) {

    public QueryRule {
        if (id == null) {
            throw new             InvalidQueryRuleException("queryRule.id.missing");
        }
        if (query == null || query.isBlank()) {
                        throw new InvalidQueryRuleException("queryRule.query.blank");
        }
        if (action == null) {
                        throw new InvalidQueryRuleException("queryRule.action.missing");
        }
        query = normalize(query);
    }

    public static String normalize(String rawQuery) {
        return rawQuery.strip().toLowerCase(Locale.ROOT);
    }
}
