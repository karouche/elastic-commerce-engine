package com.elasticcommerceengine.synonym.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class SynonymRuleTest {

    @Test
    void rejectsValuesThatWouldBreakTheSynonymFileFormat() {
        assertInvalid("1", "tv", List.of("tele,vision"));
        assertInvalid("2", "tv", List.of("a => b"));
        assertInvalid("3", "#tv", List.of("television"));
    }

    private static void assertInvalid(String id, String term, List<String> synonyms) {
        var synonymRuleId = new SynonymRuleId(id);

        assertThatThrownBy(() -> new SynonymRule(
                synonymRuleId,
                term,
                synonyms))
                .isInstanceOf(InvalidSynonymRuleException.class);
    }
}
