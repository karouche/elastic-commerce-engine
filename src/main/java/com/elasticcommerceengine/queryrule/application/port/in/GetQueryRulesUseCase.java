package com.elasticcommerceengine.queryrule.application.port.in;

import com.elasticcommerceengine.queryrule.domain.QueryRule;
import java.util.List;

public interface GetQueryRulesUseCase {

    List<QueryRule> execute();

}
