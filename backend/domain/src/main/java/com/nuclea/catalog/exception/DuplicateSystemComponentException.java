package com.nuclea.catalog.exception;

import java.util.List;

public class DuplicateSystemComponentException extends RuntimeException {
    private final transient List<String> components;

    public DuplicateSystemComponentException(List<String> components) {
        super("Componentes repetidos no sistema: " + String.join(", ", components) + ". Informe cada componente uma única vez.");
        this.components = List.copyOf(components);
    }

    public List<String> components() {
        return components;
    }
}
