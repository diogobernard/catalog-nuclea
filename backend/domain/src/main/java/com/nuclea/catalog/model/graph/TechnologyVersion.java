package com.nuclea.catalog.model.graph;

import com.nuclea.catalog.model.Texts;
import java.util.Objects;

public record TechnologyVersion(String name, String version, VersionSource source) {
    public TechnologyVersion {
        Texts.requireText(name, "O nome da tecnologia");
        Objects.requireNonNull(source, "A origem da versão é obrigatória");
    }
}
