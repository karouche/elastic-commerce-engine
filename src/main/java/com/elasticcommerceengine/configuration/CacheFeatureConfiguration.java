package com.elasticcommerceengine.configuration;

import com.elasticcommerceengine.cache.adapters.out.local.LocalCacheAdapter;
import com.elasticcommerceengine.cache.adapters.out.peer.PeerNodeAdapter;
import com.elasticcommerceengine.cache.application.port.in.InvalidateCacheUseCase;
import com.elasticcommerceengine.cache.application.port.in.RefreshCacheUseCase;
import com.elasticcommerceengine.cache.application.port.out.CachePropagationPort;
import com.elasticcommerceengine.cache.application.port.out.LocalCachePort;
import com.elasticcommerceengine.cache.application.usecase.InvalidateCacheService;
import com.elasticcommerceengine.cache.application.usecase.RefreshCacheService;
import com.elasticcommerceengine.cluster.adapters.out.configuration.ConfiguredClusterNodeAdapter;
import com.elasticcommerceengine.cluster.application.port.out.ClusterNodePort;
import org.springframework.cache.CacheManager;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ClusterProperties.class)
class CacheFeatureConfiguration {

    @Bean
    CacheManager cacheManager() {
        return new ConcurrentMapCacheManager();
    }

    @Bean
    RestClient peerRestClient() {
        return RestClient.create();
    }

    @Bean
    ClusterNodePort clusterNodePort(ClusterProperties properties) {
        return new ConfiguredClusterNodeAdapter(properties);
    }

    @Bean
    LocalCachePort localCachePort(CacheManager cacheManager) {
        return new LocalCacheAdapter(cacheManager);
    }

    @Bean(destroyMethod = "close")
    CachePropagationPort cachePropagationPort(ClusterNodePort clusterNodePort, RestClient peerRestClient) {
        return new PeerNodeAdapter(clusterNodePort, peerRestClient);
    }

    @Bean
    InvalidateCacheUseCase invalidateCacheUseCase(LocalCachePort localCachePort,
                                                  CachePropagationPort cachePropagationPort) {
        return new InvalidateCacheService(localCachePort, cachePropagationPort);
    }

    @Bean
    RefreshCacheUseCase refreshCacheUseCase(LocalCachePort localCachePort) {
        return new RefreshCacheService(localCachePort);
    }
}
