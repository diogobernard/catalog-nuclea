package com.nuclea.catalog.exception;

import java.util.List;

public class IntegrationOutsideProductException extends RuntimeException {
    private final transient List<String> components;

    public IntegrationOutsideProductException(String product, List<String> components) {
        super("Componentes fora do sistema do produto " + product + ": " + String.join(", ", components)
            + ". Inclua-os no sistema antes de criar a integração.");
        this.components = List.copyOf(components);
    }

    public List<String> components() {
        return components;
    }
}
