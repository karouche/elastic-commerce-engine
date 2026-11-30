package com.elasticcommerceengine.queryrule.adapters.in.web;

import com.elasticcommerceengine.queryrule.domain.BoostProduct;
import com.elasticcommerceengine.queryrule.domain.HideProduct;
import com.elasticcommerceengine.queryrule.domain.PinProduct;
import com.elasticcommerceengine.queryrule.domain.QueryRule;
import com.elasticcommerceengine.search.domain.ProductId;

public record QueryRuleResponse(String id, String query, String type, String productId, Integer boost) {

    static QueryRuleResponse from(QueryRule rule) {
        return switch (rule.action()) {
            case BoostProduct(ProductId productId, int boost) -> new QueryRuleResponse(rule.id().value(), rule.query(), "boost",
                    productId.value(), boost);
            case PinProduct(ProductId productId) -> new QueryRuleResponse(rule.id().value(), rule.query(), "pin",
                    productId.value(), null);
            case HideProduct(ProductId productId) -> new QueryRuleResponse(rule.id().value(), rule.query(), "hide",
                    productId.value(), null);
        };
    }
}
