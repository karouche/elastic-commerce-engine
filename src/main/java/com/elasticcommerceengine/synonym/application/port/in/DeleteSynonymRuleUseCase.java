package com.elasticcommerceengine.synonym.application.port.in;

import com.elasticcommerceengine.synonym.domain.SynonymRuleId;

public interface DeleteSynonymRuleUseCase {

    void execute(SynonymRuleId id);

}
