package com.nuclea.catalog.model.component;

import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.Resolution;
import java.util.List;
import java.util.Objects;

public record ExternalInfo(ComponentKind kind) implements ComponentInfo {
    public ExternalInfo {
        Objects.requireNonNull(kind, "O subtipo (kind) é obrigatório");
        if (kind.type() != ComponentType.EXTERNAL) {
            throw new IllegalArgumentException("O subtipo " + kind.value() + " não é válido para elemento externo");
        }
    }

    @Override
    public ComponentType type() {
        return ComponentType.EXTERNAL;
    }

    @Override
    public List<ControlledValue> controlledValues() {
        return List.of();
    }

    @Override
    public ExternalInfo withResolvedValues(Resolution resolution) {
        return this;
    }
}
