package com.elasticcommerceengine.configuration;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.analysis.Analyzer;
import co.elastic.clients.elasticsearch._types.analysis.TokenFilter;
import co.elastic.clients.elasticsearch._types.mapping.Property;
import co.elastic.clients.elasticsearch.indices.IndexSettings;
import co.elastic.clients.elasticsearch.indices.IndexSettingsAnalysis;
import com.elasticcommerceengine.common.domain.Language;
import com.elasticcommerceengine.synonym.adapters.out.file.FileSynonymRuleAdapter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Prepares the synonym files and the Elasticsearch indices before the application serves traffic.
 * Failing here stops startup, so a missing synonym file or index never reaches a request.
 */
@Component
class ElasticsearchIndexInitializer implements ApplicationRunner {

    private static final String SYNONYM_FILTER_PREFIX = "search_synonyms_";
    private static final String SYNONYM_ANALYZER_PREFIX = "search_synonym_analyzer_";

    private final ElasticsearchClient client;
    private final ElasticsearchProperties elasticsearchProperties;
    private final SynonymProperties synonymProperties;

    ElasticsearchIndexInitializer(ElasticsearchClient client,
                                  ElasticsearchProperties elasticsearchProperties,
                                  SynonymProperties synonymProperties) {
        this.client = client;
        this.elasticsearchProperties = elasticsearchProperties;
        this.synonymProperties = synonymProperties;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        for (Language language : Language.values()) {
            ensureSynonymFileExists(synonymProperties.directory().resolve(FileSynonymRuleAdapter.fileName(language)));
        }
        createProductsIndexIfMissing(elasticsearchProperties.indexName());
        createQueryRuleIndexIfMissing(elasticsearchProperties.queryRuleIndexName());
    }

    private static void ensureSynonymFileExists(Path file) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        if (!Files.exists(file)) {
            Files.createFile(file);
        }
    }

    private void createProductsIndexIfMissing(String indexName) throws IOException {
        if (client.indices().exists(e -> e.index(indexName)).value()) {
            return;
        }
        IndexSettings settings = IndexSettings.of(s -> s.analysis(synonymAnalysis()));
        client.indices().create(c -> c
                .index(indexName)
                .settings(settings)
                .mappings(m -> m
                        .properties("id", Property.of(p -> p.keyword(k -> k)))
                        .properties("title", textProperty())
                        .properties("description", textProperty())
                        .properties("attributes", textProperty())
                        .properties("brand", Property.of(p -> p.keyword(k -> k)))
                        .properties("category", Property.of(p -> p.keyword(k -> k)))
                        .properties("price", Property.of(p -> p.double_(d -> d)))
                        .properties("available", Property.of(p -> p.boolean_(b -> b)))));
    }

    /**
     * One updateable synonym filter and analyzer per language. Each reads its own file, so a language's rules
     * never leak into another language's analysis chain.
     */
    private IndexSettingsAnalysis synonymAnalysis() {
        IndexSettingsAnalysis.Builder analysis = new IndexSettingsAnalysis.Builder();
        for (Language language : Language.values()) {
            String elasticsearchPath = Path.of(
                    synonymProperties.elasticsearchDirectory(),
                    FileSynonymRuleAdapter.fileName(language)
            ).toString();
            TokenFilter synonymFilter = TokenFilter.of(f -> f.definition(d -> d.synonymGraph(sg -> sg
                    .synonymsPath(elasticsearchPath)
                    .updateable(true))));
            Analyzer synonymAnalyzer = Analyzer.of(an -> an.custom(cu -> cu
                    .tokenizer("standard")
                    .filter(List.of("lowercase", SYNONYM_FILTER_PREFIX + language.code()))));
            analysis.filter(SYNONYM_FILTER_PREFIX + language.code(), synonymFilter);
            analysis.analyzer(SYNONYM_ANALYZER_PREFIX + language.code(), synonymAnalyzer);
        }
        return analysis.build();
    }

    private void createQueryRuleIndexIfMissing(String indexName) throws IOException {
        if (client.indices().exists(e -> e.index(indexName)).value()) {
            return;
        }
        client.indices().create(c -> c
                .index(indexName)
                .mappings(m -> m
                        .properties("query", Property.of(p -> p.keyword(k -> k)))
                        .properties("type", Property.of(p -> p.keyword(k -> k)))
                        .properties("productId", Property.of(p -> p.keyword(k -> k)))
                        .properties("boost", Property.of(p -> p.integer(i -> i)))));
    }

    private static Property textProperty() {
        return Property.of(p -> p.text(t -> t));
    }
}
