package com.elasticcommerceengine.synonym.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class SynonymRuleTest {

    @Test
    void rejectsValuesThatWouldBreakTheSynonymFileFormat() {
        assertThatThrownBy(() -> new SynonymRule(new SynonymRuleId("1"), "tv", List.of("tele,vision")))
                .isInstanceOf(InvalidSynonymRuleException.class);
        assertThatThrownBy(() -> new SynonymRule(new SynonymRuleId("2"), "tv", List.of("a => b")))
                .isInstanceOf(InvalidSynonymRuleException.class);
        assertThatThrownBy(() -> new SynonymRule(new SynonymRuleId("3"), "#tv", List.of("television")))
                .isInstanceOf(InvalidSynonymRuleException.class);
    }
}
