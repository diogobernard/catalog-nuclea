package com.nuclea.catalog.model;

public final class Texts {
    private Texts() {
    }

    public static String requireText(String value, String description) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(description + " é obrigatório(a) e não pode ficar em branco");
        }
        return value;
    }

    public static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value;
    }
}
