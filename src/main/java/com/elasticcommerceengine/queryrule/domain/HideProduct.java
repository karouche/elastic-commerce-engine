package com.elasticcommerceengine.queryrule.domain;

import com.elasticcommerceengine.search.domain.ProductId;

public record HideProduct(ProductId productId) implements RuleAction {

    public HideProduct {
        if (productId == null) {
            throw new InvalidQueryRuleException("queryRule.productId.missing");
        }
    }
}
