package com.elasticcommerceengine.synonym.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.elasticcommerceengine.common.domain.ResourceNotFoundException;
import com.elasticcommerceengine.synonym.application.port.out.SynonymAnalyzerPort;
import com.elasticcommerceengine.synonym.application.port.out.SynonymMetricsPort;
import com.elasticcommerceengine.synonym.application.port.out.SynonymRulePort;
import com.elasticcommerceengine.synonym.domain.SynonymRule;
import com.elasticcommerceengine.synonym.domain.SynonymRuleId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

class SynonymRuleServiceTest {
    private final SynonymRulePort rules = mock(SynonymRulePort.class);
    private final SynonymMetricsPort metrics = mock(SynonymMetricsPort.class);
    private final SynonymAnalyzerPort analyzer = mock(SynonymAnalyzerPort.class);
    private final SynonymRuleService service = new SynonymRuleService(rules, metrics, analyzer);
    private final UpdateSynonymRuleService update = new UpdateSynonymRuleService(rules, metrics, analyzer);
    private final SynonymRule rule = new SynonymRule(new SynonymRuleId("s1"), "sofa", List.of("couch"));

    @Test
    void createsListsUpdatesAndDeletesExistingRule() {
        when(rules.save(rule)).thenReturn(rule);
        when(rules.findById(rule.id())).thenReturn(Optional.of(rule));
        when(rules.findAll()).thenReturn(List.of(rule));

        assertThat(service.execute(rule)).isEqualTo(rule);
        assertThat(service.execute()).containsExactly(rule);
        assertThat(update.execute(rule)).isEqualTo(rule);
        service.execute(rule.id());

        InOrder order = inOrder(rules, analyzer, metrics);
        order.verify(rules).save(rule);
        order.verify(analyzer).reload();
        order.verify(metrics).recordUpdate("create");
        order.verify(rules).findById(rule.id());
        order.verify(rules).save(rule);
        order.verify(analyzer).reload();
        order.verify(metrics).recordUpdate("update");
        order.verify(rules).findById(rule.id());
        order.verify(rules).delete(rule.id());
        order.verify(analyzer).reload();
        order.verify(metrics).recordUpdate("delete");
    }

    @Test
    void missingRuleDoesNotTriggerWriteOrReload() {
        assertThatThrownBy(() -> update.execute(rule))
                .isInstanceOf(ResourceNotFoundException.class).hasMessage("synonym.notFound");
        assertThatThrownBy(() -> service.execute(rule.id()))
                .isInstanceOf(ResourceNotFoundException.class).hasMessage("synonym.notFound");
        verify(rules, never()).save(any());
        verify(rules, never()).delete(any());
        verifyNoInteractions(analyzer, metrics);
    }

    @Test
    void reloadFailureIsPropagatedAndNotRecordedAsSuccess() {
        when(rules.save(rule)).thenReturn(rule);
        doThrow(new IllegalStateException("reload failed")).when(analyzer).reload();
        assertThatThrownBy(() -> service.execute(rule)).hasMessage("reload failed");
        verifyNoInteractions(metrics);
    }
}
