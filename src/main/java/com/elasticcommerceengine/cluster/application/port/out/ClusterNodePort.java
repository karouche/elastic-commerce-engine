package com.elasticcommerceengine.cluster.application.port.out;

import com.elasticcommerceengine.cluster.domain.ClusterNode;
import java.util.List;

public interface ClusterNodePort {

    List<ClusterNode> getNodes();

}
