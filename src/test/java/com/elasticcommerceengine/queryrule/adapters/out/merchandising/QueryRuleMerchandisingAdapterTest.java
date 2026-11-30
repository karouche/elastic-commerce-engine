package com.elasticcommerceengine.queryrule.adapters.out.merchandising;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.elasticcommerceengine.queryrule.application.port.out.QueryRulePort;
import com.elasticcommerceengine.queryrule.domain.BoostProduct;
import com.elasticcommerceengine.queryrule.domain.PinProduct;
import com.elasticcommerceengine.queryrule.domain.QueryRule;
import com.elasticcommerceengine.queryrule.domain.QueryRuleId;
import com.elasticcommerceengine.search.domain.MerchandisingRules;
import com.elasticcommerceengine.search.domain.ProductId;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class QueryRuleMerchandisingAdapterTest {

    private final QueryRulePort queryRules = mock(QueryRulePort.class);
    private final QueryRuleMerchandisingAdapter adapter = new QueryRuleMerchandisingAdapter(queryRules);

    @Test
    void returnsNoRulesForBlankTermWithoutQuerying() {
        assertThat(adapter.rulesFor("  ")).isEqualTo(MerchandisingRules.NONE);
        verify(queryRules, never()).findByQuery(anyString());
    }

    @Test
    void keepsTheHighestBoostWhenSeveralRulesTargetTheSameProduct() {
        ProductId shoe = new ProductId("shoe-1");
        when(queryRules.findByQuery("running")).thenReturn(List.of(
                new QueryRule(new QueryRuleId("r1"), "running", new BoostProduct(shoe, 2)),
                new QueryRule(new QueryRuleId("r2"), "running", new BoostProduct(shoe, 5)),
                new QueryRule(new QueryRuleId("r3"), "running", new PinProduct(new ProductId("shoe-2")))));

        MerchandisingRules rules = adapter.rulesFor("running");

        assertThat(rules.boosts()).containsExactly(Map.entry(shoe, 5));
        assertThat(rules.pinned()).containsExactly(new ProductId("shoe-2"));
    }
}
