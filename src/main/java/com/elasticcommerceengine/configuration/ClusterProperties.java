package com.elasticcommerceengine.configuration;

import java.net.URI;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "elastic-commerce.cluster")
public record ClusterProperties(String nodeId, List<Peer> peers) {

    public ClusterProperties {
        peers = peers == null ? List.of() : List.copyOf(peers);
    }

    public record Peer(String id, URI uri) {
    }
}
