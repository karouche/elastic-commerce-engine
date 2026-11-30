package com.elasticcommerceengine.synonym.domain;

import com.elasticcommerceengine.common.domain.Language;
import java.util.List;

/**
 * An equivalence group of search terms in one language. Terms and synonyms are written as comma-separated
 * values in the language's synonym file, so they must not contain commas, line breaks or explicit-mapping
 * arrows, and the term must not start with '#'.
 */
public record SynonymRule(SynonymRuleId id, String term, List<String> synonyms, Language language) {

    public SynonymRule(SynonymRuleId id, String term, List<String> synonyms) {
        this(id, term, synonyms, Language.EN);
    }

    public SynonymRule {
        if (id == null) {
            throw new InvalidSynonymRuleException("synonym.id.missing");
        }
        if (term == null || term.isBlank()) {
            throw new InvalidSynonymRuleException("synonym.term.blank");
        }
        if (synonyms == null || synonyms.isEmpty() || synonyms.stream().anyMatch(s -> s == null || s.isBlank())) {
            throw new InvalidSynonymRuleException("synonym.synonyms.missing");
        }
        term = term.strip();
        synonyms = synonyms.stream().map(String::strip).toList();
        language = language == null ? Language.EN : language;
        validateValue(term);
        synonyms.forEach(SynonymRule::validateValue);
        if (term.startsWith("#")) {
            throw new InvalidSynonymRuleException("synonym.term.hash");
        }
    }

    private static void validateValue(String value) {
        if (value.contains(",") || value.contains("\n") || value.contains("\r") || value.contains("=>")) {
            throw new InvalidSynonymRuleException("synonym.value.invalidCharacters", value);
        }
    }
}
