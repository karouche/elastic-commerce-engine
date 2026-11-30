package com.elasticcommerceengine.configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ElasticsearchIndicesClient;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import co.elastic.clients.transport.endpoints.BooleanResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

class ElasticsearchIndexInitializerTest {
    @TempDir Path directory;

    @Test
    void createsMissingIndicesAndLanguageSpecificFilesWithoutOverwritingExistingRules() throws Exception {
        ElasticsearchClient client = mock(ElasticsearchClient.class);
        ElasticsearchIndicesClient indices = mock(ElasticsearchIndicesClient.class, CALLS_REAL_METHODS);
        when(client.indices()).thenReturn(indices);
        doReturn(new BooleanResponse(false)).when(indices).exists(any(ExistsRequest.class));
        doReturn(null).when(indices).create(any(CreateIndexRequest.class));
        Files.writeString(directory.resolve("synonyms-en.txt"), "sofa, couch\n");

        var initializer = new ElasticsearchIndexInitializer(client,
                new ElasticsearchProperties("http://localhost:9200", "products", "query-rules"),
                new SynonymProperties(directory, "analysis"));
        initializer.run(null);

        assertThat(Files.readString(directory.resolve("synonyms-en.txt"))).isEqualTo("sofa, couch\n");
        assertThat(directory.resolve("synonyms-fr.txt")).exists();
        ArgumentCaptor<CreateIndexRequest> requests = ArgumentCaptor.forClass(CreateIndexRequest.class);
        verify(indices, times(2)).create(requests.capture());
        var products = requests.getAllValues().getFirst();
        assertThat(products.index()).isEqualTo("products");
        assertThat(products.mappings().properties()).containsKeys("title", "brand", "category", "price", "available");
        assertThat(products.settings().analysis().analyzer())
                .containsKeys("search_synonym_analyzer_en", "search_synonym_analyzer_fr");
        assertThat(products.settings().analysis().filter()).containsKeys("search_synonyms_en", "search_synonyms_fr");
        assertThat(requests.getAllValues().get(1).index()).isEqualTo("query-rules");
    }

    @Test
    void existingIndicesAreNotRecreated() throws Exception {
        ElasticsearchClient client = mock(ElasticsearchClient.class);
        ElasticsearchIndicesClient indices = mock(ElasticsearchIndicesClient.class, CALLS_REAL_METHODS);
        when(client.indices()).thenReturn(indices);
        doReturn(new BooleanResponse(true)).when(indices).exists(any(ExistsRequest.class));
        var initializer = new ElasticsearchIndexInitializer(client,
                new ElasticsearchProperties("http://localhost:9200", "products", "query-rules"),
                new SynonymProperties(directory, "analysis"));

        initializer.run(null);

        verify(indices, never()).create(any(CreateIndexRequest.class));
        assertThat(directory.resolve("synonyms-en.txt")).exists();
        assertThat(directory.resolve("synonyms-fr.txt")).exists();
    }

    @Test
    void reportsIndexLookupFailure() throws Exception {
        ElasticsearchClient client = mock(ElasticsearchClient.class);
        ElasticsearchIndicesClient indices = mock(ElasticsearchIndicesClient.class, CALLS_REAL_METHODS);
        when(client.indices()).thenReturn(indices);
        doThrow(new IOException("unavailable")).when(indices).exists(any(ExistsRequest.class));
        var initializer = new ElasticsearchIndexInitializer(client,
                new ElasticsearchProperties("http://localhost:9200", "products", "query-rules"),
                new SynonymProperties(directory, "analysis"));
        assertThatThrownBy(() -> initializer.run(null)).isInstanceOf(IOException.class).hasMessage("unavailable");
    }
}
