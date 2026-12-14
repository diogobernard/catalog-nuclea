package com.nuclea.catalog.model.dictionary;

import com.nuclea.catalog.model.Texts;

public record Synonym(String value) {
    public Synonym {
        Texts.requireText(value, "A variação");
    }
}
