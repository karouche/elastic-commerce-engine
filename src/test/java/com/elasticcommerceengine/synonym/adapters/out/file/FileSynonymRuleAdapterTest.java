package com.elasticcommerceengine.synonym.adapters.out.file;

import static org.assertj.core.api.Assertions.assertThat;

import com.elasticcommerceengine.common.domain.Language;
import com.elasticcommerceengine.synonym.domain.SynonymRule;
import com.elasticcommerceengine.synonym.domain.SynonymRuleId;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileSynonymRuleAdapterTest {

    @TempDir
    Path directory;

    @Test
    void keepsRuleIdentityAcrossRewritesAndDeletes() {
        FileSynonymRuleAdapter adapter = new FileSynonymRuleAdapter(directory);
        SynonymRule tv = adapter.save(new SynonymRule(new SynonymRuleId("tv-1"), "tv",
                List.of("television", "telly")));
        SynonymRule sofa = adapter.save(new SynonymRule(new SynonymRuleId("sofa-1"), "sofa", List.of("couch")));

        adapter.save(new SynonymRule(tv.id(), "tv", List.of("television")));
        adapter.delete(sofa.id());

        assertThat(adapter.findAll())
                .containsExactly(new SynonymRule(new SynonymRuleId("tv-1"), "tv", List.of("television")));
        assertThat(adapter.findById(new SynonymRuleId("sofa-1"))).isEmpty();
    }

    @Test
    void movingARuleToAnotherLanguageRemovesItFromTheOldFile() throws Exception {
        FileSynonymRuleAdapter adapter = new FileSynonymRuleAdapter(directory);
        adapter.save(new SynonymRule(new SynonymRuleId("sofa-1"), "sofa", List.of("couch"), Language.EN));

        adapter.save(new SynonymRule(new SynonymRuleId("sofa-1"), "canapé", List.of("sofa"), Language.FR));

        assertThat(Files.readString(directory.resolve("synonyms-en.txt"))).doesNotContain("sofa-1");
        assertThat(adapter.findAll())
                .containsExactly(new SynonymRule(new SynonymRuleId("sofa-1"), "canapé", List.of("sofa"), Language.FR));
    }

    @Test
    void givesHandWrittenLinesAStableIdAndReadsThemAsRules() throws Exception {
        Files.writeString(directory.resolve("synonyms-en.txt"), "# comment\nlaptop, notebook\n");
        FileSynonymRuleAdapter adapter = new FileSynonymRuleAdapter(directory);

        SynonymRule first = adapter.findAll().getFirst();
        SynonymRule second = adapter.findAll().getFirst();

        assertThat(first.term()).isEqualTo("laptop");
        assertThat(first.synonyms()).containsExactly("notebook");
        assertThat(first.id()).isEqualTo(second.id());
    }
}
