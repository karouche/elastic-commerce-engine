package com.elasticcommerceengine.queryrule.adapters.in.web;

import com.elasticcommerceengine.queryrule.domain.BoostProduct;
import com.elasticcommerceengine.queryrule.domain.HideProduct;
import com.elasticcommerceengine.queryrule.domain.InvalidQueryRuleException;
import com.elasticcommerceengine.queryrule.domain.PinProduct;
import com.elasticcommerceengine.queryrule.domain.QueryRule;
import com.elasticcommerceengine.queryrule.domain.QueryRuleId;
import com.elasticcommerceengine.queryrule.domain.RuleAction;
import com.elasticcommerceengine.search.domain.ProductId;
import io.swagger.v3.oas.annotations.media.Schema;

public record QueryRuleRequest(
        @Schema(description = "Search query matched by this rule", example = "running shoes",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String query,
        @Schema(description = "Action to apply: boost, pin or hide", allowableValues = {"boost", "pin", "hide"},
                example = "boost", requiredMode = Schema.RequiredMode.REQUIRED)
        String type,
        @Schema(description = "ID of the product affected by the rule", example = "product-123",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String productId,
        @Schema(description = "Boost value; required only when type is boost", example = "5")
        Integer boost
) {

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
