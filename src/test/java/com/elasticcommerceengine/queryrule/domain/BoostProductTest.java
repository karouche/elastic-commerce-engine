package com.elasticcommerceengine.queryrule.domain;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.elasticcommerceengine.search.domain.ProductId;
import org.junit.jupiter.api.Test;

class BoostProductTest {

    @Test
    void rejectsNonPositiveBoost() {
        var product = new ProductId("sku-1");

        assertThrows(InvalidQueryRuleException.class, () -> new BoostProduct(product, 0));
        assertThrows(InvalidQueryRuleException.class, () -> new BoostProduct(product, -3));
    }
}
