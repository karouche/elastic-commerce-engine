package com.elasticcommerceengine.queryrule.application.port.in;

import com.elasticcommerceengine.queryrule.domain.QueryRule;

public interface CreateQueryRuleUseCase {

    QueryRule execute(QueryRule rule);

}
