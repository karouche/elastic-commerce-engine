package com.elasticcommerceengine.search.application.port.out;

import com.elasticcommerceengine.search.domain.MerchandisingRules;

public interface MerchandisingRulesPort {

    MerchandisingRules rulesFor(String term);
}
