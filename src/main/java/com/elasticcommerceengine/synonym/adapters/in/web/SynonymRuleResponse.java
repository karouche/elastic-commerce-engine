package com.elasticcommerceengine.synonym.adapters.in.web;

import com.elasticcommerceengine.synonym.domain.SynonymRule;
import java.util.List;

public record SynonymRuleResponse(String id, String term, List<String> synonyms, String language) {

    static SynonymRuleResponse from(SynonymRule rule) {
        return new SynonymRuleResponse(rule.id().value(), rule.term(), rule.synonyms(), rule.language().code());
    }
}
