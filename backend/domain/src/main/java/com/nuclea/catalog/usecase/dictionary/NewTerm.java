package com.nuclea.catalog.usecase.dictionary;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryKey;
import com.nuclea.catalog.model.Texts;
import java.util.Objects;

public record NewTerm(DictionaryCategory category, String key, String label) {
    public NewTerm {
        Objects.requireNonNull(category, "A categoria é obrigatória");
        Texts.requireText(label, "O rótulo");
        key = key == null || key.isBlank() ? DictionaryKey.fromLabel(label) : DictionaryKey.requireValid(key);
    }
}
