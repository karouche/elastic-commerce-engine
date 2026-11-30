package com.elasticcommerceengine.search.domain;

import java.math.BigDecimal;

public record Product(
        ProductId id,
        String title,
        String brand,
        String category,
        BigDecimal price,
        boolean available
) {
}
