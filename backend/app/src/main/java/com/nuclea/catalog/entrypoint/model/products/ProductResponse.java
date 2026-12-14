package com.nuclea.catalog.entrypoint.model.products;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nuclea.catalog.model.product.Product;

public record ProductResponse(
        String name,
        String label,
        String segmentation,
        @JsonProperty("sub_segmentation") String subSegmentation,
        boolean active) {

    public static ProductResponse fromDomain(Product product) {
        return new ProductResponse(
            product.name(),
            product.label(),
            product.segmentation(),
            product.subSegmentation(),
            product.active());
    }
}
