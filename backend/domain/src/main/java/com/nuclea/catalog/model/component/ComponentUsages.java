package com.nuclea.catalog.model.component;

import java.util.List;

public record ComponentUsages(String component, List<ProductRef> products, List<IntegrationRef> integrations) {
    public ComponentUsages {
        products = List.copyOf(products);
        integrations = List.copyOf(integrations);
    }

    public boolean isUsed() {
        return !products.isEmpty() || !integrations.isEmpty();
    }
}
