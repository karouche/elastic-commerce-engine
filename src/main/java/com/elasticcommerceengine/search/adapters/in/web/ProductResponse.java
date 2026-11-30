package com.elasticcommerceengine.search.adapters.in.web;

import com.elasticcommerceengine.search.domain.Product;

import java.math.BigDecimal;

record ProductResponse(
        String id,
        String title,
        String brand,
        String category,
        BigDecimal price,
        boolean available
) {

    static ProductResponse from(Product product) {
        return new ProductResponse(
                product.id().value(),
                product.title(),
                product.brand(),
                product.category(),
                product.price(),
                product.available()
        );
    }
}
