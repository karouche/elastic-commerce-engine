package com.elasticcommerceengine.queryrule.application.port.out;

import com.elasticcommerceengine.queryrule.domain.QueryRule;
import com.elasticcommerceengine.queryrule.domain.QueryRuleId;
import java.util.List;
import java.util.Optional;

public interface QueryRulePort {

    QueryRule save(QueryRule rule);

    Optional<QueryRule> findById(QueryRuleId id);

    List<QueryRule> findAll();

    List<QueryRule> findByQuery(String query);

    void delete(QueryRuleId id);

}
