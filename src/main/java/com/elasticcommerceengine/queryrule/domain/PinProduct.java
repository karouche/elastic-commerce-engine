package com.elasticcommerceengine.queryrule.domain;

import com.elasticcommerceengine.search.domain.ProductId;

public record PinProduct(ProductId productId) implements RuleAction {

    public PinProduct {
        if (productId == null) {
            throw new InvalidQueryRuleException("queryRule.productId.missing");
        }
    }
}
