package com.elasticcommerceengine.queryrule.application.port.in;

import com.elasticcommerceengine.queryrule.domain.QueryRule;

public interface UpdateQueryRuleUseCase {

    QueryRule execute(QueryRule rule);

}
