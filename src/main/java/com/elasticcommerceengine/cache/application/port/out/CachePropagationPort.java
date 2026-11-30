package com.elasticcommerceengine.cache.application.port.out;

import com.elasticcommerceengine.cache.domain.CacheMessage;

public interface CachePropagationPort {

    void propagate(CacheMessage message);

}
