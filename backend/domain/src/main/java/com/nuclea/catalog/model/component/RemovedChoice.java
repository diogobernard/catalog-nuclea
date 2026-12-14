package com.nuclea.catalog.model.component;

import java.util.List;

public record RemovedChoice(String technology, String version, List<String> products) {
    public RemovedChoice {
        products = List.copyOf(products);
    }

    public boolean isChosen() {
        return !products.isEmpty();
    }
}
