package com.elasticcommerceengine.cache.adapters.out.local;

import static org.assertj.core.api.Assertions.assertThat;

import com.elasticcommerceengine.cache.application.usecase.RefreshCacheService;
import com.elasticcommerceengine.cache.domain.CacheKey;
import org.junit.jupiter.api.Test;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;

class LocalCacheAdapterTest {
    @Test
    void refreshEvictsOnlyTheRequestedKeyFromEveryCache() {
        var manager = new ConcurrentMapCacheManager("products", "rules");
        var products = manager.getCache("products");
        var rules = manager.getCache("rules");
        products.put("shoes", "product result");
        products.put("shirts", "other result");
        rules.put("shoes", "rule result");

        new RefreshCacheService(new LocalCacheAdapter(manager)).execute(new CacheKey("shoes"));

        assertThat(products.get("shoes")).isNull();
        assertThat(rules.get("shoes")).isNull();
        assertThat(products.get("shirts").get()).isEqualTo("other result");
    }
}
