package com.elasticcommerceengine.queryrule.application.port.in;

import com.elasticcommerceengine.queryrule.domain.QueryRuleId;

public interface DeleteQueryRuleUseCase {

    void execute(QueryRuleId id);

}
