package com.elasticcommerceengine.cluster.adapters.out.configuration;

import com.elasticcommerceengine.cluster.application.port.out.ClusterNodePort;
import com.elasticcommerceengine.cluster.domain.ClusterNode;
import com.elasticcommerceengine.configuration.ClusterProperties;
import java.util.List;

public final class ConfiguredClusterNodeAdapter implements ClusterNodePort {

    private final List<ClusterNode> peers;

    public ConfiguredClusterNodeAdapter(ClusterProperties properties) {
        String localNodeId = properties.nodeId();
        this.peers = properties.peers().stream()
                .filter(peer -> !peer.id().equals(localNodeId))
                .map(peer -> new ClusterNode(peer.id(), peer.uri()))
                .toList();
    }

    @Override
    public List<ClusterNode> getNodes() {
        return peers;
    }
}
