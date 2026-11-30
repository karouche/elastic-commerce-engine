package com.elasticcommerceengine.queryrule.adapters.in.web;

import com.elasticcommerceengine.queryrule.domain.BoostProduct;
import com.elasticcommerceengine.queryrule.domain.HideProduct;
import com.elasticcommerceengine.queryrule.domain.InvalidQueryRuleException;
import com.elasticcommerceengine.queryrule.domain.PinProduct;
import com.elasticcommerceengine.queryrule.domain.QueryRule;
import com.elasticcommerceengine.queryrule.domain.QueryRuleId;
import com.elasticcommerceengine.queryrule.domain.RuleAction;
import com.elasticcommerceengine.search.domain.ProductId;

public record QueryRuleRequest(String query, String type, String productId, Integer boost) {

    QueryRule toDomain(QueryRuleId id) {
        return new QueryRule(id, query, toAction());
    }

    private RuleAction toAction() {
        if (productId == null) {
            throw new InvalidQueryRuleException("queryRule.productId.missing");
        }
        var product = new ProductId(productId);
        if (type == null) {
            throw new InvalidQueryRuleException("queryRule.type.missing");
        }
        return switch (type.strip().toLowerCase()) {
            case "boost" -> {
                if (boost == null) {
                    throw new InvalidQueryRuleException("queryRule.boost.missing");
                }
                yield new BoostProduct(product, boost);
            }
            case "pin" -> new PinProduct(product);
            case "hide" -> new HideProduct(product);
            default -> throw new InvalidQueryRuleException("queryRule.type.unsupported", type);
        };
    }
}
