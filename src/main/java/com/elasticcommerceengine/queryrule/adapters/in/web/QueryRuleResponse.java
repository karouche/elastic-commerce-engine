package com.elasticcommerceengine.queryrule.adapters.in.web;

import com.elasticcommerceengine.queryrule.domain.BoostProduct;
import com.elasticcommerceengine.queryrule.domain.HideProduct;
import com.elasticcommerceengine.queryrule.domain.PinProduct;
import com.elasticcommerceengine.queryrule.domain.QueryRule;

public record QueryRuleResponse(String id, String query, String type, String productId, Integer boost) {

    static QueryRuleResponse from(QueryRule rule) {
        return switch (rule.action()) {
            case BoostProduct boost -> new QueryRuleResponse(rule.id().value(), rule.query(), "boost",
                    boost.productId().value(), boost.boost());
            case PinProduct pin -> new QueryRuleResponse(rule.id().value(), rule.query(), "pin",
                    pin.productId().value(), null);
            case HideProduct hide -> new QueryRuleResponse(rule.id().value(), rule.query(), "hide",
                    hide.productId().value(), null);
        };
    }
}
