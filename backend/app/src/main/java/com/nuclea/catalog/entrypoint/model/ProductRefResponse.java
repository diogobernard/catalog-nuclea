package com.nuclea.catalog.entrypoint.model;

import com.nuclea.catalog.model.component.ProductRef;

public record ProductRefResponse(String name, String label, boolean active) {
    public static ProductRefResponse fromDomain(ProductRef product) {
        return new ProductRefResponse(product.name(), product.label(), product.active());
    }
}
