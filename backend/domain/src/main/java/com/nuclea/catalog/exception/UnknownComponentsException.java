package com.nuclea.catalog.exception;

import java.util.List;

public class UnknownComponentsException extends RuntimeException {
    private final transient List<String> components;

    public UnknownComponentsException(List<String> components) {
        super("Componentes inexistentes: " + String.join(", ", components) + ". Cadastre-os antes de incluí-los no sistema.");
        this.components = List.copyOf(components);
    }

    public List<String> components() {
        return components;
    }
}
