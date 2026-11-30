package com.elasticcommerceengine.synonym.application.port.in;

import com.elasticcommerceengine.synonym.domain.SynonymRule;

public interface UpdateSynonymRuleUseCase {

    SynonymRule execute(SynonymRule rule);

}
