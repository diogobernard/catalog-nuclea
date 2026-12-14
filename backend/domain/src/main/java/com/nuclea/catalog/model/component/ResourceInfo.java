package com.nuclea.catalog.model.component;

import com.nuclea.catalog.model.Texts;
import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.Resolution;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record ResourceInfo(String technology, ComponentKind kind, String version) implements ComponentInfo {
    private static final String TECHNOLOGY_FIELD = "info.technology";

    public ResourceInfo {
        Texts.requireText(technology, "A tecnologia");
        Objects.requireNonNull(kind, "O subtipo (kind) é obrigatório");
        Texts.requireText(version, "A versão da tecnologia");
        if (kind.type() == ComponentType.EXTERNAL) {
            throw new IllegalArgumentException("O subtipo " + kind.value() + " não é válido para banco ou mensageria");
        }
    }

    @Override
    public ComponentType type() {
        return kind.type();
    }

    @Override
    public List<ControlledValue> controlledValues() {
        return List.of(technologyValue());
    }

    @Override
    public ResourceInfo withResolvedValues(Resolution resolution) {
        return new ResourceInfo(resolution.keyOf(technologyValue()), kind, version);
    }

    private ControlledValue technologyValue() {
        return new ControlledValue(TECHNOLOGY_FIELD, Set.of(DictionaryCategory.TECHNOLOGY), technology);
    }
}
