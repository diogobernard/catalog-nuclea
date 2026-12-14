package com.nuclea.catalog.model.system;

import com.nuclea.catalog.model.Texts;

public record ChosenVersion(String name, String version) {
    public ChosenVersion {
        Texts.requireText(name, "O nome da tecnologia");
        Texts.requireText(version, "A versão escolhida de " + name);
    }
}
