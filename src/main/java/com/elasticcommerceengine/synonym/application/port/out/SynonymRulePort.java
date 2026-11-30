package com.elasticcommerceengine.synonym.application.port.out;

import com.elasticcommerceengine.synonym.domain.SynonymRule;
import com.elasticcommerceengine.synonym.domain.SynonymRuleId;
import java.util.List;
import java.util.Optional;

public interface SynonymRulePort {

    SynonymRule save(SynonymRule rule);

    Optional<SynonymRule> findById(SynonymRuleId id);

    List<SynonymRule> findAll();

    void delete(SynonymRuleId id);

}
