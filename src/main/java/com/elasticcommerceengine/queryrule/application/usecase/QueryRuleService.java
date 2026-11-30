package com.elasticcommerceengine.queryrule.application.usecase;

import com.elasticcommerceengine.common.domain.ResourceNotFoundException;
import com.elasticcommerceengine.queryrule.application.port.in.CreateQueryRuleUseCase;
import com.elasticcommerceengine.queryrule.application.port.in.DeleteQueryRuleUseCase;
import com.elasticcommerceengine.queryrule.application.port.in.GetQueryRulesUseCase;
import com.elasticcommerceengine.queryrule.application.port.out.QueryRuleMetricsPort;
import com.elasticcommerceengine.queryrule.application.port.out.QueryRulePort;
import com.elasticcommerceengine.queryrule.domain.QueryRule;
import com.elasticcommerceengine.queryrule.domain.QueryRuleId;
import java.util.List;

public final class QueryRuleService
        implements CreateQueryRuleUseCase, DeleteQueryRuleUseCase, GetQueryRulesUseCase {

    private final QueryRulePort rulePort;
    private final QueryRuleMetricsPort metricsPort;

    public QueryRuleService(QueryRulePort rulePort, QueryRuleMetricsPort metricsPort) {
        this.rulePort = rulePort;
        this.metricsPort = metricsPort;
    }

    @Override
    public QueryRule execute(QueryRule rule) {
        QueryRule saved = rulePort.save(rule);
        metricsPort.recordUpdate("create");
        return saved;
    }

    @Override
    public void execute(QueryRuleId id) {
        if (rulePort.findById(id).isEmpty()) {
            throw new ResourceNotFoundException("queryRule.notFound", id.value());
        }
        rulePort.delete(id);
        metricsPort.recordUpdate("delete");
    }

    @Override
    public List<QueryRule> execute() {
        return rulePort.findAll();
    }
}
