package com.nuclea.catalog.model.integration;

import java.util.Arrays;

public enum IntegrationMode {
    SYNC("sync"),
    ASYNC("async");

    private final String value;

    IntegrationMode(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static IntegrationMode fromValue(String value) {
        return Arrays.stream(values())
            .filter(mode -> mode.value.equals(value))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Modo de integração inválido: " + value));
    }
}
