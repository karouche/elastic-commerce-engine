package com.elasticcommerceengine.synonym.adapters.in.web;

import com.elasticcommerceengine.common.domain.Language;
import com.elasticcommerceengine.synonym.domain.SynonymRule;
import com.elasticcommerceengine.synonym.domain.SynonymRuleId;
import java.util.List;

/**
 * {@code language} is optional and defaults to {@code en}; it accepts {@code en} or {@code fr}.
 */
public record SynonymRuleRequest(String term, List<String> synonyms, String language) {

    SynonymRule toDomain(SynonymRuleId id) {
        return new SynonymRule(id, term, synonyms, Language.fromCode(language));
    }
}
