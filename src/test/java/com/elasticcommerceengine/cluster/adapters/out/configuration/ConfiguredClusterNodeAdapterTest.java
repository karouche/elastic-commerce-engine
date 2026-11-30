package com.elasticcommerceengine.cluster.adapters.out.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.elasticcommerceengine.cluster.domain.ClusterNode;
import com.elasticcommerceengine.configuration.ClusterProperties;
import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConfiguredClusterNodeAdapterTest {

    @Test
    void excludesTheLocalNodeFromPeers() {
        var properties = new ClusterProperties("node-a", List.of(
                new ClusterProperties.Peer("node-a", URI.create("http://node-a:8080")),
                new ClusterProperties.Peer("node-b", URI.create("http://node-b:8080"))));

        var adapter = new ConfiguredClusterNodeAdapter(properties);

        assertEquals(List.of(new ClusterNode("node-b", URI.create("http://node-b:8080"))), adapter.getNodes());
    }
}
