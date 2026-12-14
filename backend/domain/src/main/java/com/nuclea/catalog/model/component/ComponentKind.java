package com.nuclea.catalog.model.component;

import java.util.Arrays;

public enum ComponentKind {
    RELATIONAL("relational", ComponentType.DATABASE),
    NON_RELATIONAL("non-relational", ComponentType.DATABASE),
    QUEUE("queue", ComponentType.MESSAGING),
    TOPIC("topic", ComponentType.MESSAGING),
    PERSON("person", ComponentType.EXTERNAL),
    SYSTEM("system", ComponentType.EXTERNAL);

    private final String value;
    private final ComponentType type;

    ComponentKind(String value, ComponentType type) {
        this.value = value;
        this.type = type;
    }

    public String value() {
        return value;
    }

    public ComponentType type() {
        return type;
    }

    public static ComponentKind fromValue(String value) {
        return Arrays.stream(values())
            .filter(kind -> kind.value.equals(value))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Subtipo de componente inválido: " + value));
    }
}
