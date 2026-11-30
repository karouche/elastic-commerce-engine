package com.elasticcommerceengine.search.adapters.out.elasticsearch;

import static org.assertj.core.api.Assertions.assertThat;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.elasticsearch._types.mapping.Property;
import co.elastic.clients.transport.rest5_client.Rest5ClientTransport;
import co.elastic.clients.transport.rest5_client.low_level.Rest5Client;
import com.elasticcommerceengine.autocomplete.adapters.out.elasticsearch.ElasticsearchAutocompleteAdapter;
import com.elasticcommerceengine.queryrule.adapters.out.elasticsearch.ElasticsearchQueryRuleAdapter;
import com.elasticcommerceengine.queryrule.domain.BoostProduct;
import com.elasticcommerceengine.queryrule.domain.HideProduct;
import com.elasticcommerceengine.queryrule.domain.PinProduct;
import com.elasticcommerceengine.queryrule.domain.QueryRule;
import com.elasticcommerceengine.queryrule.domain.QueryRuleId;
import com.elasticcommerceengine.search.domain.Facet;
import com.elasticcommerceengine.search.domain.MerchandisingRules;
import com.elasticcommerceengine.search.domain.Product;
import com.elasticcommerceengine.search.domain.ProductId;
import com.elasticcommerceengine.search.domain.SearchQuery;
import com.elasticcommerceengine.search.domain.SearchResult;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.elasticsearch.ElasticsearchContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
class ElasticsearchProductSearchAdapterIT {

    private static final String INDEX = "products";

    @Container
    static final ElasticsearchContainer ELASTICSEARCH =
            new ElasticsearchContainer("docker.elastic.co/elasticsearch/elasticsearch:9.1.0")
                    .withEnv("xpack.security.enabled", "false")
                    .withEnv("ES_JAVA_OPTS", "-Xms512m -Xmx512m")
                    .withStartupTimeout(Duration.ofMinutes(3));

    private static Rest5Client restClient;
    private static ElasticsearchClient client;
    private static ElasticsearchProductSearchAdapter adapter;

    @BeforeAll
    static void setUp() throws Exception {
        restClient = Rest5Client.builder(java.net.URI.create("http://" + ELASTICSEARCH.getHttpHostAddress())).build();
        client = new ElasticsearchClient(new Rest5ClientTransport(restClient, new JacksonJsonpMapper()));
        client.indices().create(c -> c.index(INDEX)
                .settings(s -> s.analysis(a -> a.analyzer("search_synonym_analyzer_en",
                        analyzer -> analyzer.custom(custom -> custom.tokenizer("standard").filter("lowercase")))))
                .mappings(m -> m
                .properties("title", Property.of(p -> p.text(t -> t
                        .fields("keyword", f -> f.keyword(k -> k)))))
                .properties("brand", Property.of(p -> p.keyword(k -> k)))
                .properties("category", Property.of(p -> p.keyword(k -> k)))
                .properties("price", Property.of(p -> p.scaledFloat(s -> s.scalingFactor(100d))))
                .properties("available", Property.of(p -> p.boolean_(b -> b)))));
        index("p-1", "Trail Runner shoe", "Acme", "Shoes", "89.90");
        index("p-2", "Road Runner jacket", "Zenith", "Apparel", "120.00");
        index("p-3", "Runner socks", "Acme", "Apparel", "9.50");
        client.indices().refresh(r -> r.index(INDEX));
        adapter = new ElasticsearchProductSearchAdapter(client, INDEX);
    }

    @AfterAll
    static void tearDown() throws Exception {
        if (client != null) {
            client.close();
        }
    }

    @Test
    void returnsMatchingProductsWithFacetCounts() {
        SearchResult result = adapter.search(new SearchQuery("runner", 1, 10, Map.of()), MerchandisingRules.NONE);

        assertThat(result.totalCount()).isEqualTo(3);
        assertThat(result.products()).extracting(Product::title)
                .containsExactlyInAnyOrder("Trail Runner shoe", "Road Runner jacket", "Runner socks");
        Facet brand = result.facets().stream().filter(f -> f.name().equals("brand")).findFirst().orElseThrow();
        assertThat(brand.values()).anySatisfy(v -> {
            assertThat(v.value()).isEqualTo("Acme");
            assertThat(v.productCount()).isEqualTo(2);
        });
    }

    @Test
    void appliesBrandFacetFilter() {
        SearchResult result = adapter.search(
                new SearchQuery("runner", 1, 10, Map.of("brand", List.of("Zenith"))), MerchandisingRules.NONE);

        assertThat(result.totalCount()).isEqualTo(1);
        assertThat(result.products().getFirst().brand()).isEqualTo("Zenith");
    }

    @Test
    void returnsEmptyResultWhenNothingMatches() {
        SearchResult result = adapter.search(new SearchQuery("unobtainium", 1, 10, Map.of()), MerchandisingRules.NONE);

        assertThat(result.hasNoResults()).isTrue();
    }

    @Test
    void autocompleteFindsMatchingTitlesIgnoringCase() {
        var autocomplete = new ElasticsearchAutocompleteAdapter(client, INDEX);
        assertThat(autocomplete.suggest("trail").suggestions())
                .anySatisfy(suggestion -> {
                    assertThat(suggestion.value()).isEqualTo("Trail Runner shoe");
                    assertThat(suggestion.popularity()).isEqualTo(1);
                });
        assertThat(autocomplete.suggest("unobtainium").suggestions()).isEmpty();
    }

    @Test
    void queryRulesRoundTripAllActionsAndSupportQueryLookup() throws Exception {
        String rulesIndex = "query-rules";
        client.indices().create(c -> c.index(rulesIndex).mappings(m -> m
                .properties("query", p -> p.keyword(k -> k))
                .properties("type", p -> p.keyword(k -> k))
                .properties("productId", p -> p.keyword(k -> k))
                .properties("boost", p -> p.integer(i -> i))));
        var rules = new ElasticsearchQueryRuleAdapter(client, rulesIndex);
        var boost = new QueryRule(new QueryRuleId("r1"), " Shoes ", new BoostProduct(new ProductId("p-1"), 2));
        var pin = new QueryRule(new QueryRuleId("r2"), "shoes", new PinProduct(new ProductId("p-2")));
        var hide = new QueryRule(new QueryRuleId("r3"), "jackets", new HideProduct(new ProductId("p-3")));
        rules.save(boost);
        rules.save(pin);
        rules.save(hide);
        client.indices().refresh(r -> r.index(rulesIndex));

        assertThat(rules.findById(boost.id())).contains(boost);
        assertThat(rules.findById(new QueryRuleId("missing"))).isEmpty();
        assertThat(rules.findAll()).containsExactlyInAnyOrder(boost, pin, hide);
        assertThat(rules.findByQuery(" SHOES ")).containsExactlyInAnyOrder(boost, pin);

        rules.delete(boost.id());
        assertThat(rules.findById(boost.id())).isEmpty();
    }

    private static void index(String id, String title, String brand, String category, String price) throws Exception {
        client.index(i -> i.index(INDEX).id(id).document(Map.of(
                "id", id,
                "title", title,
                "brand", brand,
                "category", category,
                "price", new BigDecimal(price),
                "available", true)));
    }
}
