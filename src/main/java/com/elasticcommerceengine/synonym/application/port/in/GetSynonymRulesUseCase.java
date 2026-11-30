package com.elasticcommerceengine.synonym.application.port.in;

import com.elasticcommerceengine.synonym.domain.SynonymRule;
import java.util.List;

public interface GetSynonymRulesUseCase {

    List<SynonymRule> execute();

}
