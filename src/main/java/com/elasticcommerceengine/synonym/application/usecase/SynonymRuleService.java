package com.elasticcommerceengine.synonym.application.usecase;

import com.elasticcommerceengine.common.domain.ResourceNotFoundException;
import com.elasticcommerceengine.synonym.application.port.in.CreateSynonymRuleUseCase;
import com.elasticcommerceengine.synonym.application.port.in.DeleteSynonymRuleUseCase;
import com.elasticcommerceengine.synonym.application.port.in.GetSynonymRulesUseCase;
import com.elasticcommerceengine.synonym.application.port.out.SynonymAnalyzerPort;
import com.elasticcommerceengine.synonym.application.port.out.SynonymMetricsPort;
import com.elasticcommerceengine.synonym.application.port.out.SynonymRulePort;
import com.elasticcommerceengine.synonym.domain.SynonymRule;
import com.elasticcommerceengine.synonym.domain.SynonymRuleId;
import java.util.List;

public final class SynonymRuleService
        implements CreateSynonymRuleUseCase, DeleteSynonymRuleUseCase, GetSynonymRulesUseCase {

    private final SynonymRulePort rulePort;
    private final SynonymMetricsPort metricsPort;
    private final SynonymAnalyzerPort analyzerPort;

    public SynonymRuleService(SynonymRulePort rulePort, SynonymMetricsPort metricsPort,
            SynonymAnalyzerPort analyzerPort) {
        this.rulePort = rulePort;
        this.metricsPort = metricsPort;
        this.analyzerPort = analyzerPort;
    }

    @Override
    public SynonymRule execute(SynonymRule rule) {
        SynonymRule saved = rulePort.save(rule);
        analyzerPort.reload();
        metricsPort.recordUpdate("create");
        return saved;
    }

    @Override
    public void execute(SynonymRuleId id) {
        if (rulePort.findById(id).isEmpty()) {
            throw new ResourceNotFoundException("synonym.notFound", id.value());
        }
        rulePort.delete(id);
        analyzerPort.reload();
        metricsPort.recordUpdate("delete");
    }

    @Override
    public List<SynonymRule> execute() {
        return rulePort.findAll();
    }
}
