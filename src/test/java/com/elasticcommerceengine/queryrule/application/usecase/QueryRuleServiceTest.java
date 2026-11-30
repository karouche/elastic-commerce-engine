package com.elasticcommerceengine.queryrule.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.elasticcommerceengine.common.domain.ResourceNotFoundException;
import com.elasticcommerceengine.queryrule.application.port.out.QueryRuleMetricsPort;
import com.elasticcommerceengine.queryrule.application.port.out.QueryRulePort;
import com.elasticcommerceengine.queryrule.domain.PinProduct;
import com.elasticcommerceengine.queryrule.domain.QueryRule;
import com.elasticcommerceengine.queryrule.domain.QueryRuleId;
import com.elasticcommerceengine.search.domain.ProductId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class QueryRuleServiceTest {
    private final QueryRulePort rules = mock(QueryRulePort.class);
    private final QueryRuleMetricsPort metrics = mock(QueryRuleMetricsPort.class);
    private final QueryRuleService service = new QueryRuleService(rules, metrics);
    private final UpdateQueryRuleService update = new UpdateQueryRuleService(rules, metrics);
    private final QueryRule rule = new QueryRule(new QueryRuleId("r1"), " Shoes ",
            new PinProduct(new ProductId("p1")));

    @Test
    void createsListsUpdatesAndDeletesExistingRule() {
        when(rules.save(rule)).thenReturn(rule);
        when(rules.findById(rule.id())).thenReturn(Optional.of(rule));
        when(rules.findAll()).thenReturn(List.of(rule));

        assertThat(service.execute(rule)).isEqualTo(rule);
        assertThat(service.execute()).containsExactly(rule);
        assertThat(update.execute(rule)).isEqualTo(rule);
        service.execute(rule.id());

        verify(rules).delete(rule.id());
        verify(metrics).recordUpdate("create");
        verify(metrics).recordUpdate("update");
        verify(metrics).recordUpdate("delete");
    }

    @Test
    void missingRuleCannotBeUpdatedOrDeleted() {
        assertThatThrownBy(() -> update.execute(rule))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("queryRule.notFound");
        assertThatThrownBy(() -> service.execute(rule.id()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("queryRule.notFound");

        verify(rules, never()).save(any());
        verify(rules, never()).delete(any());
        verifyNoInteractions(metrics);
    }

    @Test
    void failedSaveDoesNotRecordSuccess() {
        when(rules.save(rule)).thenThrow(new IllegalStateException("storage unavailable"));
        assertThatThrownBy(() -> service.execute(rule)).hasMessage("storage unavailable");
        verifyNoInteractions(metrics);
    }
}
