package com.nuclea.catalog.entrypoint.model.dictionary;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.usecase.dictionary.NewTerm;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TermRequest(@NotBlank String category, String key, @NotBlank @Size(max = 100) String label) {
    public NewTerm toDomain() {
        return new NewTerm(DictionaryCategory.fromValue(category), key, label);
    }
}
