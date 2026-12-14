package com.nuclea.catalog.entrypoint.model.components;

import com.nuclea.catalog.model.component.Language;

public record LanguageResponse(String name, String version) {
    public static LanguageResponse fromDomain(Language language) {
        return new LanguageResponse(language.name(), language.version());
    }
}
