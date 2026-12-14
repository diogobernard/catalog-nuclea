package com.nuclea.catalog.model.component;

import com.nuclea.catalog.model.Texts;

public record Language(String name, String version) {
    public Language {
        Texts.requireText(name, "O nome da linguagem");
        Texts.requireText(version, "A versão da linguagem");
    }
}
