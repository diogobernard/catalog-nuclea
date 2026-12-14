package com.nuclea.catalog.model.dictionary;

import java.util.Arrays;
import java.util.Set;

public enum DictionaryCategory {
    LANGUAGE("language"),
    FRAMEWORK("framework"),
    TECHNOLOGY("technology"),
    SEGMENTATION("segmentation"),
    SUB_SEGMENTATION("sub-segmentation"),
    PROTOCOL("protocol");

    private final String value;

    DictionaryCategory(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public Set<DictionaryCategory> keySpace() {
        if (this == FRAMEWORK || this == TECHNOLOGY) {
            return Set.of(FRAMEWORK, TECHNOLOGY);
        }
        return Set.of(this);
    }

    public static DictionaryCategory fromValue(String value) {
        return Arrays.stream(values())
            .filter(category -> category.value.equals(value))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Categoria do dicionário inválida: " + value));
    }
}
