package com.nuclea.catalog.entrypoint.model.components;

import com.nuclea.catalog.model.component.Language;
import jakarta.validation.constraints.NotBlank;

public record LanguageRequest(@NotBlank String name, @NotBlank String version) {
    public Language toDomain() {
        return new Language(name, version);
    }
}
