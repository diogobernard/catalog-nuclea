package com.nuclea.catalog.model.component;

import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.Resolution;
import java.util.List;

public sealed interface ComponentInfo permits ApplicationInfo, ResourceInfo, ExternalInfo {
    ComponentType type();

    List<ControlledValue> controlledValues();

    ComponentInfo withResolvedValues(Resolution resolution);

    default List<StackItem> stack() {
        return List.of();
    }
}
