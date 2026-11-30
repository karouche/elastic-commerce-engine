package com.elasticcommerceengine.synonym.application.usecase;

import com.elasticcommerceengine.common.domain.ResourceNotFoundException;
import com.elasticcommerceengine.synonym.application.port.in.UpdateSynonymRuleUseCase;
import com.elasticcommerceengine.synonym.application.port.out.SynonymAnalyzerPort;
import com.elasticcommerceengine.synonym.application.port.out.SynonymMetricsPort;
import com.elasticcommerceengine.synonym.application.port.out.SynonymRulePort;
import com.elasticcommerceengine.synonym.domain.SynonymRule;

public final class UpdateSynonymRuleService implements UpdateSynonymRuleUseCase {

    private final SynonymRulePort rulePort;
    private final SynonymMetricsPort metricsPort;
    private final SynonymAnalyzerPort analyzerPort;

    public UpdateSynonymRuleService(SynonymRulePort rulePort, SynonymMetricsPort metricsPort,
            SynonymAnalyzerPort analyzerPort) {
        this.rulePort = rulePort;
        this.metricsPort = metricsPort;
        this.analyzerPort = analyzerPort;
    }

    @Override
    public SynonymRule execute(SynonymRule rule) {
        if (rulePort.findById(rule.id()).isEmpty()) {
            throw new ResourceNotFoundException("synonym.notFound", rule.id().value());
        }
        SynonymRule saved = rulePort.save(rule);
        analyzerPort.reload();
        metricsPort.recordUpdate("update");
        return saved;
    }
}
