package com.nuclea.catalog.entrypoint.model.products;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nuclea.catalog.model.product.Product;
import jakarta.validation.constraints.NotBlank;

public record ProductRequest(
        @NotBlank String name,
        @NotBlank String label,
        @NotBlank String segmentation,
        @NotBlank @JsonProperty("sub_segmentation") String subSegmentation,
        Boolean active) {

    public Product toDomain() {
        boolean isActive = active == null || active;
        return new Product(name, label, segmentation, subSegmentation, isActive);
    }
}
