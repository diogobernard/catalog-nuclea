package com.nuclea.catalog.entrypoint.model.graph;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nuclea.catalog.model.product.Product;

public record GraphProductResponse(
        String name,
        String label,
        String segmentation,
        @JsonProperty("sub_segmentation") String subSegmentation,
        boolean active) {

    public static GraphProductResponse fromDomain(Product product) {
        return new GraphProductResponse(
            product.name(), product.label(), product.segmentation(), product.subSegmentation(), product.active());
    }
}
