package com.elasticcommerceengine.configuration;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * {@code directory} is where the application writes one synonym file per language. {@code elasticsearchDirectory}
 * is the directory Elasticsearch reads them from, relative to its config directory; both must hold the same files.
 */
@ConfigurationProperties(prefix = "elastic-commerce.synonyms")
public record SynonymProperties(
        @DefaultValue("./data/synonyms") Path directory,
        @DefaultValue("analysis") String elasticsearchDirectory) {
}
