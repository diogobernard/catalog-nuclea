package com.nuclea.catalog.gateway.mongo;

import com.nuclea.catalog.model.system.SystemComponent;
import java.util.List;
import java.util.Objects;

record SystemItemDocument(String component, String version, List<ChosenVersionDocument> stack) {
    static SystemItemDocument fromDomain(SystemComponent item) {
        List<ChosenVersionDocument> choices = item.stack().stream().map(ChosenVersionDocument::fromDomain).toList();
        return new SystemItemDocument(item.component(), item.version(), choices.isEmpty() ? null : choices);
    }

    SystemComponent toDomain() {
        List<ChosenVersionDocument> choices = Objects.requireNonNullElse(stack, List.of());
        return new SystemComponent(component, version, choices.stream().map(ChosenVersionDocument::toDomain).toList());
    }
}
