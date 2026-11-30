package com.elasticcommerceengine.queryrule.adapters.out.merchandising;

import com.elasticcommerceengine.queryrule.application.port.out.QueryRulePort;
import com.elasticcommerceengine.queryrule.domain.BoostProduct;
import com.elasticcommerceengine.queryrule.domain.HideProduct;
import com.elasticcommerceengine.queryrule.domain.PinProduct;
import com.elasticcommerceengine.queryrule.domain.QueryRule;
import com.elasticcommerceengine.search.application.port.out.MerchandisingRulesPort;
import com.elasticcommerceengine.search.domain.MerchandisingRules;
import com.elasticcommerceengine.search.domain.ProductId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class QueryRuleMerchandisingAdapter implements MerchandisingRulesPort {

    private final QueryRulePort queryRulePort;

    public QueryRuleMerchandisingAdapter(QueryRulePort queryRulePort) {
        this.queryRulePort = queryRulePort;
    }

    @Override
    public MerchandisingRules rulesFor(String term) {
        if (term == null || term.isBlank()) {
            return MerchandisingRules.NONE;
        }
        List<QueryRule> rules = queryRulePort.findByQuery(term);
        if (rules.isEmpty()) {
            return MerchandisingRules.NONE;
        }
        List<ProductId> pinned = new ArrayList<>();
        Map<ProductId, Integer> boosts = new HashMap<>();
        Set<ProductId> hidden = new HashSet<>();
        for (QueryRule rule : rules) {
            switch (rule.action()) {
                case BoostProduct boost -> boosts.merge(boost.productId(), boost.boost(), Math::max);
                case PinProduct pin -> pinned.add(pin.productId());
                case HideProduct hide -> hidden.add(hide.productId());
            }
        }
        return new MerchandisingRules(pinned, boosts, hidden);
    }
}
