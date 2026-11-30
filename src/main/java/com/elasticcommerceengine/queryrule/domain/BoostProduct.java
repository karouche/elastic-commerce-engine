package com.elasticcommerceengine.queryrule.domain;

import com.elasticcommerceengine.search.domain.ProductId;

public record BoostProduct(ProductId productId, int boost) implements RuleAction {

    public BoostProduct {
        if (productId == null) {
            throw new             InvalidQueryRuleException("queryRule.productId.missing");
        }
        if (boost <= 0) {
                        throw new InvalidQueryRuleException("queryRule.boost.invalid");
        }
    }
}
