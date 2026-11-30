package com.elasticcommerceengine.queryrule.application.usecase;

import com.elasticcommerceengine.common.domain.ResourceNotFoundException;
import com.elasticcommerceengine.queryrule.application.port.in.UpdateQueryRuleUseCase;
import com.elasticcommerceengine.queryrule.application.port.out.QueryRuleMetricsPort;
import com.elasticcommerceengine.queryrule.application.port.out.QueryRulePort;
import com.elasticcommerceengine.queryrule.domain.QueryRule;

public final class UpdateQueryRuleService implements UpdateQueryRuleUseCase {

    private final QueryRulePort rulePort;
    private final QueryRuleMetricsPort metricsPort;

    public UpdateQueryRuleService(QueryRulePort rulePort, QueryRuleMetricsPort metricsPort) {
        this.rulePort = rulePort;
        this.metricsPort = metricsPort;
    }

    @Override
    public QueryRule execute(QueryRule rule) {
        if (rulePort.findById(rule.id()).isEmpty()) {
            throw new ResourceNotFoundException("queryRule.notFound", rule.id().value());
        }
        QueryRule saved = rulePort.save(rule);
        metricsPort.recordUpdate("update");
        return saved;
    }
}
