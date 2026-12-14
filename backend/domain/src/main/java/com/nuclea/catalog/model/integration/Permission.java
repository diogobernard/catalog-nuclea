package com.nuclea.catalog.model.integration;

import java.util.Arrays;

public enum Permission {
    READ("read"),
    WRITE("write");

    private final String value;

    Permission(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static Permission fromValue(String value) {
        return Arrays.stream(values())
            .filter(permission -> permission.value.equals(value))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Permissão inválida: " + value));
    }
}
