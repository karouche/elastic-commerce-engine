package com.elasticcommerceengine.cache.adapters.out.peer;

import com.elasticcommerceengine.cache.application.port.out.CachePropagationPort;
import com.elasticcommerceengine.cache.domain.CacheMessage;
import com.elasticcommerceengine.cluster.application.port.out.ClusterNodePort;
import com.elasticcommerceengine.cluster.domain.ClusterNode;
import java.net.URI;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClient;

public final class PeerNodeAdapter implements CachePropagationPort, AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(PeerNodeAdapter.class);
    private static final String INTERNAL_INVALIDATE_PATH = "/internal/cache/invalidate";

    private final ClusterNodePort clusterNodePort;
    private final RestClient restClient;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    public PeerNodeAdapter(ClusterNodePort clusterNodePort, RestClient restClient) {
        this.clusterNodePort = clusterNodePort;
        this.restClient = restClient;
    }

    @Override
    public void propagate(CacheMessage message) {
        var request = new PeerInvalidationRequest(message.key().value());
        for (ClusterNode node : clusterNodePort.getNodes()) {
            executor.submit(() -> send(node, request));
        }
    }

    private void send(ClusterNode node, PeerInvalidationRequest request) {
        try {
            restClient.post()
                    .uri(endpoint(node.uri()))
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RuntimeException e) {
            LOG.warn("Cache invalidation propagation to node {} failed", node.id(), e);
        }
    }

    private static URI endpoint(URI baseUri) {
        return URI.create(baseUri.toString().replaceAll("/+$", "") + INTERNAL_INVALIDATE_PATH);
    }

    @Override
    public void close() {
        executor.close();
    }

    private record PeerInvalidationRequest(String key) {
    }
}
