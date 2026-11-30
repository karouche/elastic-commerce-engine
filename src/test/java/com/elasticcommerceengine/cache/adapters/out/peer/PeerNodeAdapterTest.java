package com.elasticcommerceengine.cache.adapters.out.peer;

import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import com.elasticcommerceengine.cache.domain.CacheKey;
import com.elasticcommerceengine.cache.domain.CacheMessage;
import com.elasticcommerceengine.cluster.domain.ClusterNode;
import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class PeerNodeAdapterTest {
    @Test
    void sendsInvalidationToPeerUsingItsBasePath() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(once(), requestTo("http://peer.test/base/internal/cache/invalidate"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"key\":\"shoes\"}"))
                .andRespond(withNoContent());
        var node = new ClusterNode("node-2", URI.create("http://peer.test/base/"));

        try (var adapter = new PeerNodeAdapter(() -> List.of(node), builder.build())) {
            adapter.propagate(new CacheMessage(new CacheKey("shoes")));
        }

        server.verify();
    }

    @Test
    void failedPeerResponseDoesNotPreventOtherPeersReceivingInvalidation() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).ignoreExpectOrder(true).build();
        server.expect(requestTo("http://failed.test/internal/cache/invalidate"))
                .andRespond(withServerError());
        server.expect(requestTo("http://healthy.test/internal/cache/invalidate"))
                .andRespond(withNoContent());
        var nodes = List.of(new ClusterNode("failed", URI.create("http://failed.test")),
                new ClusterNode("healthy", URI.create("http://healthy.test")));

        try (var adapter = new PeerNodeAdapter(() -> nodes, builder.build())) {
            adapter.propagate(new CacheMessage(new CacheKey("shoes")));
        }

        server.verify();
    }
}
