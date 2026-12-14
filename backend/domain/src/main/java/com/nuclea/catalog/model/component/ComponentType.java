package com.nuclea.catalog.model.component;

import java.util.Arrays;

public enum ComponentType {
    APPLICATION("application"),
    DATABASE("database"),
    MESSAGING("messaging"),
    EXTERNAL("external");

    private final String value;

    ComponentType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static ComponentType fromValue(String value) {
        return Arrays.stream(values())
            .filter(type -> type.value.equals(value))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Tipo de componente inválido: " + value));
    }
}
