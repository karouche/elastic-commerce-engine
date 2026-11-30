package com.elasticcommerceengine.search.domain;

import java.math.BigDecimal;

/**
 * An inclusive price filter. At least one bound must be provided; a {@code null} bound is open-ended.
 */
public record PriceRange(BigDecimal min, BigDecimal max) {

    public PriceRange {
        if (min == null && max == null) {
            throw new             InvalidSearchQueryException("search.price.missing");
        }
        if ((min != null && min.signum() < 0) || (max != null && max.signum() < 0)) {
                        throw new InvalidSearchQueryException("search.price.negative");
        }
        if (min != null && max != null && min.compareTo(max) > 0) {
                        throw new InvalidSearchQueryException("search.price.order");
        }
    }
}
